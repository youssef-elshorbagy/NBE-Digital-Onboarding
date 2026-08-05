from fastapi import FastAPI, UploadFile, File, HTTPException
import cv2
import numpy as np
import easyocr
import uvicorn
import re

print("Initializing EasyOCR...")
reader = easyocr.Reader(['ar', 'en'], gpu=False)
ARABIC_TO_ENGLISH = str.maketrans('٠١٢٣٤٥٦٧٨٩', '0123456789')
ignore_keywords = ["جمهورية", "مصر", "العربية", "بطاقة", "تحقيق", "الشخصية"]

app = FastAPI()

@app.post("/api/v1/extract-id")
async def extract_id(front: UploadFile = File(...), back: UploadFile = File(...)):
    first_name, second_name, family_name, address = "", "", "", ""
    issue_date, expiry_date = "Not Found", "Not Found"

    # --- SECURITY MEASURE 1: Validate File Content Type ---
    allowed_types = ["image/jpeg", "image/png", "image/jpg"]
    if front.content_type not in allowed_types or back.content_type not in allowed_types:
        raise HTTPException(status_code=400, detail="Invalid file type. Only JPEG and PNG are allowed.")

    front_bytes = await front.read()
    back_bytes = await back.read()

    # --- SECURITY MEASURE 2: Enforce File Size Limits (5MB max per image) to prevent DoS ---
    MAX_SIZE = 5 * 1024 * 1024
    if len(front_bytes) > MAX_SIZE or len(back_bytes) > MAX_SIZE:
        raise HTTPException(status_code=413, detail="File too large. Maximum allowed size is 5MB per image.")

    np_front = np.frombuffer(front_bytes, np.uint8)
    img = cv2.imdecode(np_front, cv2.IMREAD_COLOR)

    np_back = np.frombuffer(back_bytes, np.uint8)
    img_back = cv2.imdecode(np_back, cv2.IMREAD_COLOR)

    if img is None or img_back is None:
        raise HTTPException(status_code=400, detail="Could not decode the provided files into images.")


    # =============================
    # PROCESS FRONT OF ID
    # =============================
    image_height = img.shape[0]
    raw_results = reader.readtext(img)

    raw_results.sort(key=lambda x: x[0][0][1])

    lines = []
    current_line = []
    last_y = None

    for item in raw_results:
        y_center = (item[0][0][1] + item[0][2][1]) / 2

        if y_center > (image_height * 0.70):
            continue

        if last_y is None:
            current_line.append(item)
            last_y = y_center
        elif abs(y_center - last_y) < 20:
            current_line.append(item)
            last_y = sum((b[0][0][1] + b[0][2][1]) / 2 for b in current_line) / len(current_line)
        else:
            lines.append(current_line)
            current_line = [item]
            last_y = y_center

    if current_line:
        lines.append(current_line)

    sorted_results = []
    for line in lines:
        line.sort(key=lambda item: item[0][1][0], reverse=True)
        sorted_results.extend(line)

    valid_lines = []
    for box, text, confidence in sorted_results:
        if confidence < 0.20:
            continue

        normalized = text.translate(ARABIC_TO_ENGLISH)
        clean = normalized.replace(" ", "")

        if any(word in text for word in ignore_keywords):
            continue

        if re.search(r"[A-Za-z]", text):
            continue

        valid_lines.append(text)

    if len(valid_lines) >= 2:
        full_name = " ".join(valid_lines[:2])
        name_parts = full_name.split()

        if len(name_parts) >= 3:
            first_name = name_parts[0]
            second_name = name_parts[1]
            family_name = name_parts[-1]
        elif len(name_parts) == 2:
            first_name = name_parts[0]
            second_name = name_parts[1]
        elif len(name_parts) == 1:
            first_name = name_parts[0]

    if len(valid_lines) >= 3:
        address_lines = valid_lines[2:]
        raw_address = " ".join(address_lines)
        raw_address = raw_address.replace("-", " - ")
        address = " ".join(raw_address.split())

    # =============================
    # PROCESS BACK OF ID
    # =============================
    img_back_large = cv2.resize(img_back, None, fx=2.5, fy=2.5, interpolation=cv2.INTER_CUBIC)
    gray_back = cv2.cvtColor(img_back_large, cv2.COLOR_BGR2GRAY)

    raw_results_back = reader.readtext(gray_back)

    for box, text, confidence in raw_results_back:
        if confidence < 0.10:
            continue

        english_text = text.translate(ARABIC_TO_ENGLISH)

        blocks = english_text.split()
        blocks.reverse()
        reconstructed_ltr = "".join(blocks)

        match_expiry = re.search(r"(20\d{2})[1/\\\-]*(\d{2})[1/\\\-]*(\d{2})", reconstructed_ltr)
        if match_expiry and len(reconstructed_ltr) >= 8:
            year, month, day = match_expiry.groups()
            if int(month) <= 12 and int(day) <= 31:
                expiry_date = f"{year}/{month}/{day}"
                continue

        match_issue = re.search(r"(20\d{2})[1/\\\-]*(\d{2})", reconstructed_ltr)
        if match_issue and len(reconstructed_ltr) <= 8:
            year, month = match_issue.groups()
            if int(month) <= 12:
                issue_date = f"{year}/{month}"

    return {
        "first_name": first_name,
        "second_name": second_name,
        "family_name": family_name,
        "address": address,
        "issue_date": issue_date,
        "expiry_date": expiry_date
    }

if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8000)