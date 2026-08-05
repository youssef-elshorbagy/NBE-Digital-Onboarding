# Become NBE Customer - Digital Onboarding

## Description
The "Become NBE Customer" application enables prospective clients to digitally submit requests to open new bank accounts through a secure online application form, eliminating the need for an initial branch visit. The solution streamlines the account opening process, enhances customer convenience, reduces branch congestion, and accelerates customer acquisition.

This project was developed for the National Bank of Egypt (NBE) as part of a digital transformation strategy, utilizing a Java application integrated with a Python-based Optical Character Recognition (OCR) microservice.

## Key Features
*   **Automated Data Extraction (OCR):** Integrates a Python FastAPI server running EasyOCR to process uploaded National ID images (front and back) and automatically populate the application form.
*   **Multi-Factor Authentication (MFA):** Requires successful validation of two separate One-Time Passwords (OTPs) sent via SMS (Vonage API) and Email (Gmail SMTP) before form access is granted.
*   **Comprehensive Data Validation:** Enforces strict regular expression rules for inputs, such as 14-digit National IDs, 11-digit mobile numbers, and age-gating for users under 21.
*   **Advanced Security Measures:** Utilizes input sanitization to prevent Cross-Site Scripting (XSS), hides sensitive system credentials in environment files, enforces UI input masking, and restricts file upload sizes to prevent DoS attacks.
*   **NoSQL Data Storage:** Leverages MongoDB to securely persist customer onboarding requests in a flexible, document-oriented schema.
*   **Bilingual User Interface:** Provides a smooth, wizard-style multi-step flow with a global Arabic/English language toggle.

## Tech Stack
*   **Frontend/GUI:** JavaFX
*   **Backend Application:** Java (Maven)
*   **Database:** MongoDB
*   **OCR Microservice:** Python, FastAPI, OpenCV, EasyOCR, Uvicorn
*   **External APIs:** Vonage (SMS)

## Project Phases
*   **Phase 1 (Week 1):** Suggested project structure and charter.
*   **Phase 2 (Week 2):** Main pages and interactive screens (Landing, Instructions, OTP, Form).
*   **Phase 3 (Week 3):** Basic validation rules and database schema design.
*   **Phase 4 (Week 4):** Implementation of security measures and the OCR extraction feature.

## Installation & Setup

### 1. Python OCR API Setup
1. Navigate to the directory containing `api.py`.
2. Install the required Python dependencies:
   `pip install fastapi uvicorn opencv-python easyocr numpy python-multipart`
3. Run the FastAPI server:
   `uvicorn api:app --host 0.0.0.0 --port 8000`

### 2. Java Application Setup
1. Ensure you have Java 17+ and Maven installed.
2. Create a `config.properties` file in the root directory and add your sensitive credentials:
   `VONAGE_API_KEY=your_key_here`
   `VONAGE_API_SECRET=your_secret_here`
3. Compile and build the project using Maven:
   `mvn clean install`
4. Run the JavaFX application:
   `mvn javafx:run`
