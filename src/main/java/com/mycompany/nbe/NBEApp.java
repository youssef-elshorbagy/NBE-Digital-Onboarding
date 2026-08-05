package com.mycompany.nbe;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import java.io.File;

public class NBEApp extends Application {

    private Stage primaryStage;
    private FormView activeFormView;
    public boolean isArabic = false;

    // Keeps track of the background Python server
    private Process pythonServerProcess;

    @Override
    public void start(Stage primaryStage) {
        // Start the Python OCR server in the background
        startPythonServer();

        this.primaryStage = primaryStage;
        this.primaryStage.setTitle("National Bank of Egypt");
        showLandingPage();
        this.primaryStage.show();
    }

    private void startPythonServer() {
        System.out.println("Starting OCR Python Server in the background...");
        new Thread(() -> {
            try {
                ProcessBuilder pb = new ProcessBuilder(
                        "python", "-m", "uvicorn", "api:app", "--port", "8000"
                );

                pb.directory(new File(System.getProperty("user.dir")));
                pb.redirectErrorStream(true); // Merge errors and standard output
                pythonServerProcess = pb.start();

                // NEW: Read Python's console output and print it in IntelliJ
                java.io.BufferedReader reader = new java.io.BufferedReader(
                        new java.io.InputStreamReader(pythonServerProcess.getInputStream())
                );
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("[PYTHON] " + line);
                }

            } catch (Exception e) {
                System.err.println("Failed to start Python server: " + e.getMessage());
            }
        }).start();
    }

    @Override
    public void stop() {
        // This ensures the Python server dies when you close the Java app
        if (pythonServerProcess != null) {
            System.out.println("Shutting down OCR Python Server...");
            pythonServerProcess.destroy();
        }
    }

    public void toggleLanguage(String currentPage) {
        isArabic = !isArabic;
        switch (currentPage) {
            case "Landing": showLandingPage(); break;
            case "Instructions": showInstructionsPage(); break;
            case "Form":
                if (activeFormView != null) {
                    activeFormView.refreshLanguage();
                } else {
                    showFormPage();
                }
                break;
        }
    }

    public HBox createHeader(String currentPage) {
        HBox header = new HBox();
        header.setPadding(new Insets(10, 20, 10, 20));
        header.setAlignment(Pos.CENTER);

        ImageView logoView = new ImageView();
        try {
            Image logoImage = new Image(getClass().getResourceAsStream("/images/nbe-logo.png"));
            logoView.setImage(logoImage);
            logoView.setFitHeight(60);
            logoView.setPreserveRatio(true);
        } catch (Exception e) {
            System.out.println("Logo not found in resources. Check folder structure.");
        }

        Button logoBtn = new Button();
        logoBtn.setGraphic(logoView);
        logoBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        logoBtn.setOnAction(e -> showLandingPage());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button langBtn = new Button(isArabic ? "English" : "العربية");
        langBtn.setStyle("-fx-background-color: transparent; -fx-font-size: 16px; -fx-text-fill: #555555; -fx-cursor: hand;");
        langBtn.setOnAction(e -> toggleLanguage(currentPage));

        if (isArabic) {
            header.getChildren().addAll(langBtn, spacer, logoBtn);
        } else {
            header.getChildren().addAll(logoBtn, spacer, langBtn);
        }
        return header;
    }

    public void showLandingPage() {
        LandingView view = new LandingView(this);
        primaryStage.setScene(new Scene(view.getView(), 1000, 700));
    }

    public void showInstructionsPage() {
        InstructionsView view = new InstructionsView(this);
        primaryStage.setScene(new Scene(view.getView(), 1000, 700));
    }

    public void showFormPage() {
        activeFormView = new FormView(this);
        primaryStage.setScene(new Scene(activeFormView.getView(), 1000, 700));
    }

    public static void main(String[] args) {
        SecurityAndDBUtil.initializeDatabase();
        launch(args);
    }

    public Stage getPrimaryStage() {
        return this.primaryStage;
    }
}