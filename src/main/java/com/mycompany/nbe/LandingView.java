package com.mycompany.nbe;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class LandingView {
    private BorderPane view;
    private NBEApp app;

    public LandingView(NBEApp app) {
        this.app = app;
        buildUI();
    }

    private void buildUI() {
        view = new BorderPane();
        view.setStyle("-fx-background-color: #ffffff;");

        // Top Header
        view.setTop(app.createHeader("Landing"));

        // Center Content
        VBox centerBox = new VBox(20);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(40));

        Label welcomeLabel = new Label(app.isArabic ? "مرحباً بك في الاهلي نت" : "Welcome to Al Ahly Net");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        Label subLabel = new Label(app.isArabic ? "من فضلك سجل الدخول باسم المستخدم" : "Please login using your user ID");

        TextField userIdField = new TextField();
        userIdField.setPromptText(app.isArabic ? "كود المستخدم" : "User ID");
        userIdField.setMaxWidth(300);
        userIdField.setStyle("-fx-pref-height: 40px;");
        if(app.isArabic) userIdField.setAlignment(Pos.CENTER_RIGHT);

        Button loginBtn = new Button(app.isArabic ? "تسجيل الدخول" : "Login");
        loginBtn.setStyle("-fx-background-color: #006400; -fx-text-fill: white; -fx-pref-width: 300px; -fx-pref-height: 40px; -fx-font-weight: bold;");

        Button becomeCustomerBtn = new Button(app.isArabic ? "انضم لعملاء البنك الاهلي المصري" : "Become an NBE customer");
        becomeCustomerBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #006400; -fx-underline: true; -fx-font-weight: bold;");
        becomeCustomerBtn.setOnAction(e -> app.showInstructionsPage());

        centerBox.getChildren().addAll(welcomeLabel, subLabel, userIdField, loginBtn, becomeCustomerBtn);
        view.setCenter(centerBox);
    }

    public BorderPane getView() {
        return view;
    }
}