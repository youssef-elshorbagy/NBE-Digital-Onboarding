package com.mycompany.nbe;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class InstructionsView {
    private BorderPane view;
    private NBEApp app;

    public InstructionsView(NBEApp app) {
        this.app = app;
        buildUI();
    }

    private void buildUI() {
        view = new BorderPane();
        view.setStyle("-fx-background-color: #ffffff;");
        view.setTop(app.createHeader("Instructions"));

        VBox contentBox = new VBox(20);
        contentBox.setPadding(new Insets(20, 60, 20, 60));
        if (app.isArabic) contentBox.setAlignment(Pos.TOP_RIGHT);
        else contentBox.setAlignment(Pos.TOP_LEFT);

        Label title = new Label(app.isArabic ? "خطوات تسجيل طلب فتح حساب مصرفي:" : "Account Opening Steps:");
        title.setTextFill(javafx.scene.paint.Color.web("#FFA500"));
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        String engText = "• Enter your NID and mobile number.\n" +
                         "• Enter the OTP sent to the mobile number.(taking into consideration not to disclose it to anyone)\n" +
                         "• Enter your email twice.\n" +
                         "• Enter OTP sent to that email (please check the Junk Folder) taking into consideration not to disclose it to anyone.\n" +
                         "• Enter the required Information for account opening request.\n" +
                         "• For signature submission and required document completion, please choose one of these options:\n" +
                         "    - Visit nearest branches.\n" +
                         "    - Request a personal visit from a bank employee. (T&C applied)\n" +
                         "• Mark \"Check\" on Terms and Condition (Reading and Confirmation).\n" +
                         "• You will receive an email on the entered email address to confirm your request. (Please check the Junk Folder in case you don’t find it in the inbox.)";

        String arText = "• يتم إدخال الرقم القومي ورقم الهاتف المحمول الخاص بكم.\n" +
                        "• يتم إدخال OTP رمز الأمان المرسل على رقم الهاتف المحمول.(مع مراعاة عدم الإفصاح عنه)\n" +
                        "• يتم إدخال عنوان البريد الإلكتروني الخاص بكم المراد تسجيله طرف مصرفنا مرتين.\n" +
                        "• يتم إدخال OTP رمز الأمان المرسل على عنوان البريد الإلكتروني (مع مراعاة عدم الإفصاح عنه)، مع التحقق من استقبال البريد الإلكتروني في العناصر المهملة (Junk folder).\n" +
                        "• يتم إدخال البيانات المطلوبة لطلب فتح الحساب.\n" +
                        "• للتوقيع واستكمال المستندات المطلوبة يتم اختيار نوع الزيارة:\n" +
                        "    - زيارة أقرب فرع من إختياركم.\n" +
                        "    - طلب زيارة موظف البنك للمكان المحدد من جانب سيادتكم.(تطبق الشروط والأحكام)\n" +
                        "• التأشير بالاطلاع والموافقة على الشروط والأحكام.\n" +
                        "• يتم استقبال بريد الكتروني على بريدكم الذي تم تسجيله.";

        Label rules = new Label(app.isArabic ? arText : engText);
        rules.setWrapText(true);
        rules.setFont(Font.font("Arial", 14));
        if (app.isArabic) {
            rules.setAlignment(Pos.CENTER_RIGHT);
            rules.setStyle("-fx-text-alignment: right;");
        }

        Button proceedBtn = new Button(app.isArabic ? "التالي" : "Proceed to Application");
        proceedBtn.setStyle("-fx-background-color: #FFA500; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-height: 40px;");
        proceedBtn.setOnAction(e -> app.showFormPage());

        contentBox.getChildren().addAll(title, rules, proceedBtn);
        view.setCenter(contentBox);
    }

    public BorderPane getView() {
        return view;
    }
}