package com.mycompany.nbe;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.Map;

public class FormView {
    private final BorderPane view;
    private final NBEApp app;
    private final VBox contentBox;

    // --- State Storage across Steps ---
    private int currentStep = 1;
    private String storedNID = "";
    private String storedMobile = "";
    private String storedEmail = "";
    private String activeOTPHash = "";

    // Extracted NID Information
    private String extractedDOB = "";
    private String extractedGender = "";
    private String extractedGovernorate = "";

    // Image Upload References
    private File nidFrontFile = null;
    private File nidBackFile = null;

    // Translation Helper
    private String t(String ar, String en) {
        return app.isArabic ? ar : en;
    }

    public FormView(NBEApp app) {
        this.app = app;
        this.view = new BorderPane();
        this.contentBox = new VBox(15);

        view.setStyle("-fx-background-color: white;");
        view.setTop(app.createHeader("Form"));

        contentBox.setAlignment(Pos.TOP_CENTER);
        contentBox.setPadding(new Insets(25));

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");

        view.setCenter(scrollPane);

        renderCurrentStep();
    }

    private void renderCurrentStep() {
        contentBox.getChildren().clear();

        // Progress Header Bar
        String stepText = t("الخطوة " + currentStep + " من 5", "Step " + currentStep + " of 5");
        Label stepIndicator = new Label(stepText);
        stepIndicator.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        stepIndicator.setTextFill(Color.web("#FFA500"));
        contentBox.getChildren().add(stepIndicator);

        // Load the correct view
        switch (currentStep) {
            case 1 -> buildStep1_NIDAndMobile();
            case 2 -> buildStep2_MobileOTP();
            case 3 -> buildStep3_EmailInput();
            case 4 -> buildStep4_EmailOTP();
            case 5 -> buildStep5_CustomerDetailsAndUpload();
        }
    }

    // --- STEP 1: NID & Mobile Input ---
    private void buildStep1_NIDAndMobile() {
        Label title = createTitleLabel(t("طلب فتح حساب للعملاء الجدد", "New Account Opening Request"));

        TextField nidField = new TextField(storedNID);
        nidField.setPromptText(t("الرقم القومي (14 رقم)", "National ID (14 Digits)"));

        TextField mobileField = new TextField(storedMobile);
        mobileField.setPromptText(t("رقم الهاتف المحمول (مثال: 01012345678)", "Mobile Number (e.g. 01012345678)"));

        Label status = new Label();
        Button submitBtn = new Button(t("إرسال رمز التحقق (SMS)", "Send SMS OTP"));
        styleGoldButton(submitBtn);

        HBox buttonContainer = new HBox(submitBtn);
        buttonContainer.setAlignment(Pos.CENTER);

        HBox statusContainer = new HBox(status);
        statusContainer.setAlignment(Pos.CENTER);

        submitBtn.setOnAction(e -> {
            String nid = nidField.getText().trim();
            String mobile = mobileField.getText().trim();

            if (!SecurityAndDBUtil.isValidNID(nid)) {
                status.setText(t("الرقم القومي غير صحيح.", "Invalid National ID."));
                status.setTextFill(Color.RED);
                return;
            }

            if (NIDParser.calculateAge(nid) < 21) {
                status.setText(t("عفواً، يجب أن يكون العمر 21 عاماً أو أكثر.", "Sorry, you must be 21 years or older."));
                status.setTextFill(Color.RED);
                return;
            }

            if (SecurityAndDBUtil.isCustomerExists(nid)) {
                status.setText(t("هذه الخدمة متاحة للعملاء الجدد فقط", "This service is only available for new customers"));
                status.setTextFill(Color.RED);
                return;
            }

            if (!SecurityAndDBUtil.isValidMobile(mobile)) {
                status.setText(t("رقم الهاتف غير صحيح.", "Invalid mobile number."));
                status.setTextFill(Color.RED);
                return;
            }

            String internationalMobile = mobile.startsWith("01") ? "2" + mobile : mobile;

            storedNID = nid;
            storedMobile = mobile;

            extractedDOB = NIDParser.getBirthDate(nid);
            extractedGender = NIDParser.getGender(nid);
            extractedGovernorate = NIDParser.getGovernorate(nid);

            String plainOTP = OTPUtil.generateOTP();
            activeOTPHash = SecurityAndDBUtil.hashOTP(plainOTP); // HASH THE OTP
            status.setText(t("جاري إرسال الرمز...", "Sending OTP..."));
            status.setTextFill(Color.BLUE);

            if (OTPUtil.sendSMS(internationalMobile, plainOTP)) {
                currentStep = 2;
                renderCurrentStep();
            } else {
                status.setText(t("فشل إرسال الرمز.", "Failed to send SMS."));
                status.setTextFill(Color.RED);
            }
        });

        VBox form = new VBox(10,
                new Label(t("الرقم القومي:", "National ID:")), nidField,
                new Label(t("رقم الهاتف المحمول:", "Mobile Number:")), mobileField,
                buttonContainer, statusContainer
        );
        form.setMaxWidth(400);

        form.setAlignment(app.isArabic ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        contentBox.getChildren().addAll(title, form);
    }

    // --- STEP 2: Mobile OTP Verification ---
    private void buildStep2_MobileOTP() {
        Label title = createTitleLabel(t("رمز التحقق من الهاتف المحمول", "Mobile OTP Verification"));
        Label info = new Label(t("سيتم إرسال رمز التحقق على رقم الهاتف المحمول الذي قمت بإدخاله", "An OTP has been sent to the mobile number you entered."));
        info.setStyle("-fx-text-alignment: center;");

        PasswordField otpField = new PasswordField();
        otpField.setPromptText(t("برجاء إدخال رمز التحقق", "Please enter the OTP"));
        otpField.setMaxWidth(200);

        Label status = new Label();
        Button verifyBtn = new Button(t("تنفيذ", "Verify"));
        styleGoldButton(verifyBtn);

        HBox verifyBtnContainer = new HBox(verifyBtn);
        verifyBtnContainer.setAlignment(Pos.CENTER);

        HBox statusContainer = new HBox(status);
        statusContainer.setAlignment(Pos.CENTER);

        verifyBtn.setOnAction(e -> {
            String inputHash = SecurityAndDBUtil.hashOTP(otpField.getText().trim());
            if (inputHash.equals(activeOTPHash) && !activeOTPHash.isEmpty()) {
                currentStep = 3;
                renderCurrentStep();
            } else {
                status.setText(t("رمز التحقق غير صحيح.", "Invalid OTP."));
                status.setTextFill(Color.RED);
            }
        });

        Button resendBtn = new Button(t("إعادة إرسال رمز التحقق", "Resend OTP"));
        styleGoldButton(resendBtn);
        HBox resendContainer = new HBox(resendBtn);
        resendContainer.setAlignment(Pos.CENTER);

        resendBtn.setOnAction(e -> {
            String plainOTP = OTPUtil.generateOTP();
            activeOTPHash = SecurityAndDBUtil.hashOTP(plainOTP); // HASH THE NEW OTP
            OTPUtil.sendSMS(storedMobile, plainOTP);
            status.setText(t("تم إعادة إرسال الرمز.", "OTP Resent."));
            status.setTextFill(Color.GREEN);
        });

        VBox form = new VBox(12, info, otpField, verifyBtnContainer, resendContainer, statusContainer);
        form.setAlignment(Pos.CENTER);
        contentBox.getChildren().addAll(title, form);
    }

    // --- STEP 3: Email & Email Confirmation ---
    private void buildStep3_EmailInput() {
        Label title = createTitleLabel(t("تأكيد البريد الإلكتروني", "Email Confirmation"));

        TextField emailField = new TextField(storedEmail);
        emailField.setPromptText(t("البريد الإلكتروني", "Email Address"));

        TextField confirmEmailField = new TextField();
        confirmEmailField.setPromptText(t("تأكيد البريد الإلكتروني", "Confirm Email Address"));

        Label status = new Label();
        Button submitBtn = new Button(t("التحقق من البريد وإرسال الرمز", "Verify Email & Send OTP"));
        styleGoldButton(submitBtn);

        HBox verifyBtnContainer = new HBox(submitBtn);
        verifyBtnContainer.setAlignment(Pos.CENTER);

        HBox statusContainer = new HBox(status);
        statusContainer.setAlignment(Pos.CENTER);

        submitBtn.setOnAction(e -> {
            String email = emailField.getText().trim();
            String confirmEmail = confirmEmailField.getText().trim();

            if (!email.contains("@") || !email.equalsIgnoreCase(confirmEmail)) {
                status.setText(t("عفواً، البريد الإلكتروني غير مطابق أو غير صحيح.", "Sorry, emails do not match or are invalid."));
                status.setTextFill(Color.RED);
                return;
            }

            storedEmail = email;
            String plainOTP = OTPUtil.generateOTP();
            activeOTPHash = SecurityAndDBUtil.hashOTP(plainOTP); // HASH THE EMAIL OTP
            status.setText(t("جاري إرسال البريد...", "Sending Email..."));
            status.setTextFill(Color.BLUE);

            if (OTPUtil.sendEmail(email, plainOTP)) {
                currentStep = 4;
                renderCurrentStep();
            } else {
                status.setText(t("فشل إرسال البريد. تحقق من الاتصال.", "Failed to send email. Check connection."));
                status.setTextFill(Color.RED);
            }
        });

        VBox form = new VBox(10,
                new Label(t("البريد الإلكتروني:", "Email Address:")), emailField,
                new Label(t("تأكيد البريد الإلكتروني:", "Confirm Email Address:")), confirmEmailField,
                verifyBtnContainer, statusContainer
        );
        form.setMaxWidth(400);
        form.setAlignment(app.isArabic ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        contentBox.getChildren().addAll(title, form);
    }

    // --- STEP 4: Email OTP Verification ---
    private void buildStep4_EmailOTP() {
        Label title = createTitleLabel(t("رمز التحقق للبريد الإلكتروني", "Email OTP Verification"));

        PasswordField otpField = new PasswordField();
        otpField.setPromptText(t("إدخل رمز التحقق المرسل للبريد", "Enter the OTP sent to your email"));
        otpField.setMaxWidth(250);

        Label status = new Label();
        Button verifyBtn = new Button(t("تنفيذ", "Verify"));
        styleGoldButton(verifyBtn);

        HBox verifyBtnContainer = new HBox(verifyBtn);
        verifyBtnContainer.setAlignment(Pos.CENTER);

        HBox statusContainer = new HBox(status);
        statusContainer.setAlignment(Pos.CENTER);

        verifyBtn.setOnAction(e -> {
            String inputHash = SecurityAndDBUtil.hashOTP(otpField.getText().trim());
            if (inputHash.equals(activeOTPHash) && !activeOTPHash.isEmpty()) {
                currentStep = 5;
                renderCurrentStep();
            } else {
                status.setText(t("رمز التحقق غير صحيح.", "Invalid OTP."));
                status.setTextFill(Color.RED);
            }
        });

        VBox form = new VBox(12, otpField, verifyBtnContainer, statusContainer);
        form.setAlignment(Pos.CENTER);
        contentBox.getChildren().addAll(title, form);
    }


    // --- STEP 5: Final Comprehensive Form & ID Image Upload ---
    private void buildStep5_CustomerDetailsAndUpload() {
        Label title = createTitleLabel(t("استكمال بيانات طلب فتح الحساب", "Complete Account Opening Form"));

        // ==========================================
        // 1. OCR & Image Upload Section (MOVED TO TOP)
        // ==========================================
        Label imageNote = new Label(t("ملاحظة: برجاء التأكد من وضوح الصور وبدون انعكاس للضوء لضمان قراءتها واستخراج البيانات بشكل صحيح.",
                "Note: Please ensure the images are clear and without glare for proper scanning and data extraction."));
        imageNote.setStyle("-fx-text-fill: #d32f2f; -fx-font-weight: bold; -fx-wrap-text: true;");
        
        Label restrictionNote = new Label(t("الصيغ المسموحة: JPG, JPEG, PNG. الحد الأقصى لحجم الملف: 5 ميجابايت لكل صورة.",
                "Allowed formats: JPG, JPEG, PNG. Maximum file size: 5MB per image."));
        restrictionNote.setStyle("-fx-text-fill: #555555; -fx-font-size: 13px; -fx-font-style: italic; -fx-wrap-text: true;");

        Label frontLabel = new Label(t("صورة بطاقة الرقم القومي (الوجه الأمامي): لم يتم الاختيار", "National ID (Front): Not selected"));
        Button uploadFrontBtn = new Button(t("اختيار صورة الوجه الأمامي", "Select Front Image"));

        Label backLabel = new Label(t("صورة بطاقة الرقم القومي (الوجه الخلفي): لم يتم الاختيار", "National ID (Back): Not selected"));
        Button uploadBackBtn = new Button(t("اختيار صورة الوجه الخلفي", "Select Back Image"));

        Button autoFillBtn = new Button(t("استخراج البيانات تلقائياً (OCR)", "Autofill Data (OCR)"));
        autoFillBtn.setStyle("-fx-background-color: #006400; -fx-text-fill: white; -fx-font-weight: bold;");
        autoFillBtn.setDisable(true); // Disabled until both images are uploaded

        Label ocrStatusLabel = new Label();

        // ==========================================
        // 2. Read-only Extracted NID Banner
        // ==========================================
        VBox extractedBox = new VBox(5);
        extractedBox.setStyle("-fx-background-color: #eef7ee; -fx-padding: 10px; -fx-border-color: #2e7d32; -fx-border-radius: 5px;");
        extractedBox.getChildren().addAll(
                new Label(t("بيانات محددة تلقائياً من الرقم القومي:", "Automatically extracted from National ID:")),
                new Label(t("• تاريخ الميلاد: ", "• Date of Birth: ") + extractedDOB),
                new Label(t("• النوع: ", "• Gender: ") + extractedGender),
                new Label(t("• محل الميلاد (المحافظة): ", "• Place of Birth (Governorate): ") + extractedGovernorate)
        );

        // ==========================================
        // 3. User Form Inputs
        // ==========================================
        TextField firstName = new TextField(); firstName.setPromptText(t("الاسم الأول", "First Name"));
        TextField middleName = new TextField(); middleName.setPromptText(t("الاسم الأوسط", "Middle Name"));
        TextField lastName = new TextField(); lastName.setPromptText(t("الاسم الأخير", "Last Name"));

        TextField residenceAddress = new TextField(); residenceAddress.setPromptText(t("العنوان الحالي بالتفصيل", "Detailed Current Residence Address"));
        TextField correspondenceAddress = new TextField(); correspondenceAddress.setPromptText(t("عنوان المراسلات", "Correspondence Address"));
        
        TextField employerName = new TextField(); employerName.setPromptText(t("جهة العمل", "Employer Name"));
        TextField monthlySalary = new TextField(); monthlySalary.setPromptText(t("الراتب الشهري المتوقع", "Expected Monthly Salary"));

        TextField nameOnCard = new TextField(); nameOnCard.setPromptText(t("الاسم على البطاقة البنكية (باللغة الإنجليزية)", "Name on Card (English)"));

        // ID Date Fields
        TextField issueDate = new TextField(); issueDate.setPromptText(t("تاريخ إصدار البطاقة (YYYY/MM)", "ID Issue Date (YYYY/MM)"));
        TextField expiryDate = new TextField(); expiryDate.setPromptText(t("تاريخ انتهاء البطاقة (YYYY/MM/DD)", "ID Expiry Date (YYYY/MM/DD)"));

        ComboBox<String> accountType = new ComboBox<>();
        accountType.getItems().addAll("حساب توفير (Savings Account)", "حساب جاري (Current Account)");
        accountType.setValue("حساب توفير (Savings Account)");

        uploadFrontBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));
            File selected = fc.showOpenDialog(app.getPrimaryStage());
            if (selected != null) {
                nidFrontFile = selected;
                frontLabel.setText(t("تم اختيار: ", "Selected: ") + selected.getName());
                if (nidBackFile != null) autoFillBtn.setDisable(false);
            }
        });

        uploadBackBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));
            File selected = fc.showOpenDialog(app.getPrimaryStage());
            if (selected != null) {
                nidBackFile = selected;
                backLabel.setText(t("تم اختيار: ", "Selected: ") + selected.getName());
                if (nidFrontFile != null) autoFillBtn.setDisable(false);
            }
        });

        autoFillBtn.setOnAction(e -> {
            ocrStatusLabel.setText(t("جاري معالجة الصور... برجاء الانتظار", "Processing images... Please wait"));
            ocrStatusLabel.setTextFill(Color.BLUE);
            autoFillBtn.setDisable(true);

            new Thread(() -> {
                try {
                    Map<String, String> data = OCRUtil.extractData(nidFrontFile, nidBackFile);

                    Platform.runLater(() -> {
                        if (data.containsKey("first_name")) firstName.setText(data.get("first_name"));
                        if (data.containsKey("second_name")) middleName.setText(data.get("second_name"));
                        if (data.containsKey("family_name")) lastName.setText(data.get("family_name"));
                        if (data.containsKey("address")) residenceAddress.setText(data.get("address"));
                        
                        if (data.containsKey("issue_date") && !data.get("issue_date").equals("Not Found")) {
                            issueDate.setText(data.get("issue_date"));
                        }
                        if (data.containsKey("expiry_date") && !data.get("expiry_date").equals("Not Found")) {
                            expiryDate.setText(data.get("expiry_date"));
                        }

                        ocrStatusLabel.setText(t("تم استخراج البيانات بنجاح! يمكنك تعديلها إذا لزم الأمر.", "Data extracted successfully! You can edit them if needed."));
                        ocrStatusLabel.setTextFill(Color.GREEN);
                        autoFillBtn.setDisable(false);
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> {
                        ocrStatusLabel.setText(t("حدث خطأ أثناء الاتصال بالخادم.", "Error connecting to OCR server."));
                        ocrStatusLabel.setTextFill(Color.RED);
                        autoFillBtn.setDisable(false);
                        ex.printStackTrace();
                    });
                }
            }).start();
        });

        Label status = new Label();
        Button finalSubmitBtn = new Button(t("تقديم الطلب النهائي", "Submit Final Application"));
        styleGoldButton(finalSubmitBtn);

        HBox verifyBtnContainer = new HBox(finalSubmitBtn);
        verifyBtnContainer.setAlignment(Pos.CENTER);

        HBox statusContainer = new HBox(status);
        statusContainer.setAlignment(Pos.CENTER);

        finalSubmitBtn.setOnAction(e -> {
            if (firstName.getText().isEmpty() || lastName.getText().isEmpty() || residenceAddress.getText().isEmpty() || 
                issueDate.getText().isEmpty() || expiryDate.getText().isEmpty() || 
                correspondenceAddress.getText().isEmpty() || nameOnCard.getText().isEmpty()) {
                status.setText(t("برجاء استكمال جميع الحقول المطلوبة.", "Please complete all required fields."));
                status.setTextFill(Color.RED);
                return;
            }
            if (nidFrontFile == null || nidBackFile == null) {
                status.setText(t("يرجى رفع صور بطاقة الرقم القومي (الأمامية والخلفية).", "Please upload both front and back images of your National ID."));
                status.setTextFill(Color.RED);
                return;
            }

            // SANITIZE ALL TEXT INPUTS BEFORE SAVING
            String safeFullName = SecurityAndDBUtil.sanitizeInput(firstName.getText() + " " + middleName.getText() + " " + lastName.getText());
            String safeResidence = SecurityAndDBUtil.sanitizeInput(residenceAddress.getText());
            String safeCorrespondence = SecurityAndDBUtil.sanitizeInput(correspondenceAddress.getText());
            String safeEmployer = SecurityAndDBUtil.sanitizeInput(employerName.getText());
            String safeSalary = SecurityAndDBUtil.sanitizeInput(monthlySalary.getText());
            String safeNameOnCard = SecurityAndDBUtil.sanitizeInput(nameOnCard.getText());

            boolean saved = SecurityAndDBUtil.saveFullCustomerApplication(
                    storedNID, storedMobile, storedEmail,
                    safeFullName,
                    extractedDOB, extractedGender, extractedGovernorate,
                    safeResidence, safeCorrespondence, 
                    safeEmployer, safeSalary, 
                    accountType.getValue(), safeNameOnCard,
                    issueDate.getText(), expiryDate.getText(),
                    nidFrontFile.getAbsolutePath(), nidBackFile.getAbsolutePath()
            );

            if (saved) {
                status.setText(t("تم تقديم طلبك بنجاح! رقم المتابعة أُرسل إلى هاتفك.", "Application submitted successfully! Tracking number sent to your phone."));
                status.setTextFill(Color.GREEN);
                finalSubmitBtn.setDisable(true);
            } else {
                status.setText(t("حدث خطأ أثناء حفظ البيانات بقاعدة البيانات.", "Error saving data to the database."));
                status.setTextFill(Color.RED);
            }
        });

        VBox form = new VBox(10,
                new Label(t("مستندات تحقيق الشخصية:", "Identity Documents:")),
                imageNote,
                restrictionNote,
                uploadFrontBtn, frontLabel,
                uploadBackBtn, backLabel,
                autoFillBtn, ocrStatusLabel,
                new Separator(),
                extractedBox,
                new Separator(),
                new Label(t("بيانات البطاقة:", "ID Details:")), new HBox(5, issueDate, expiryDate),
                new Label(t("اسم العميل بالكامل:", "Full Customer Name:")), new HBox(5, firstName, middleName, lastName),
                new Label(t("عنوان الإقامة الحالي:", "Current Residence Address:")), residenceAddress,
                new Label(t("عنوان المراسلات:", "Correspondence Address:")), correspondenceAddress,
                new Label(t("بيانات العمل والأنشطة:", "Employment Details:")), employerName, monthlySalary,
                new Label(t("نوع الحساب:", "Account Type:")), accountType,
                new Label(t("الاسم على البطاقة البنكية:", "Name on Card:")), nameOnCard,
                new Separator(),
                verifyBtnContainer, statusContainer
        );
        form.setMaxWidth(500);
        form.setAlignment(app.isArabic ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        contentBox.getChildren().addAll(title, form);
    }
    
    
    // Helper UI Methods
    private Label createTitleLabel(String text) {
        Label title = new Label(text);
        title.setStyle("-fx-background-color: #FFA500; -fx-text-fill: white; -fx-padding: 10px; -fx-alignment: center;");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        title.setMaxWidth(500);
        return title;
    }

    private void styleGoldButton(Button btn) {
        btn.setStyle("-fx-background-color: #FFA500; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-height: 38px;");
        btn.setMaxWidth(250);
    }

    public BorderPane getView() {
        return view;
    }

    public void refreshLanguage() {
        view.setTop(app.createHeader("Form"));
        renderCurrentStep();
    }
}