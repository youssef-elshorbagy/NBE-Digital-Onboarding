package com.mycompany.nbe;

import com.vonage.client.VonageClient;
import com.vonage.client.sms.MessageStatus;
import com.vonage.client.sms.SmsSubmissionResponse;
import com.vonage.client.sms.messages.TextMessage;
import java.util.Properties;
import java.util.Random;
import javax.mail.Authenticator;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class OTPUtil {

    // --- VONAGE CREDENTIALS (SMS) ---
    public static final boolean TEST_MODE = true; // Set to false when ready for real deployment
    public static final String VONAGE_API_KEY = EnvManager.get("VONAGE_API_KEY");
    public static final String VONAGE_API_SECRET = EnvManager.get("VONAGE_API_SECRET");
    public static final String SENDER_ID = "NBE App"; // The name that appears on the phone

    // --- GMAIL CREDENTIALS (EMAIL) ---
    public static final String SENDER_EMAIL = "youssefelshorbagy396@gmail.com";
    public static final String SENDER_APP_PASSWORD = "xiqbsivrtxvxhrut";

    // 1. Generate a 6-digit OTP
    public static String generateOTP() {
        if (TEST_MODE) {
            return "123456";
        }
        
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000); 
        return String.valueOf(otp);
    }

    // 2. Send SMS using Vonage
    public static boolean sendSMS(String toMobile, String otp) {
        if (TEST_MODE) {
            System.out.println("=== TEST MODE ===");
            System.out.println("Mock SMS sent to: " + toMobile);
            System.out.println("Mock OTP is: " + otp);
            System.out.println("=================");
            return true; // Instantly succeed
        }

        try {
            VonageClient client = VonageClient.builder()
                    .apiKey(VONAGE_API_KEY)
                    .apiSecret(VONAGE_API_SECRET)
                    .build();

            // Format the Egyptian mobile number for Vonage (e.g., 01013148884 becomes 201013148884)
            String formattedNumber = toMobile;
            if (toMobile.startsWith("01")) {
                formattedNumber = "2" + toMobile;
            }

            TextMessage message = new TextMessage(
                    SENDER_ID,
                    formattedNumber,
                    "Your NBE Account Opening OTP is: " + otp
            );

            SmsSubmissionResponse response = client.getSmsClient().submitMessage(message);

            if (response.getMessages().get(0).getStatus() == MessageStatus.OK) {
                System.out.println("Vonage SMS Sent Successfully to " + formattedNumber);
                return true;
            } else {
                System.err.println("Vonage SMS failed: " + response.getMessages().get(0).getErrorText());
                return false;
            }
        } catch (Exception e) {
            System.err.println("Exception sending Vonage SMS: " + e.getMessage());
            return false;
        }
    }

    // 3. Send Email using Gmail SMTP
    public static boolean sendEmail(String toEmail, String otp) {
        if (TEST_MODE) {
            System.out.println("=== TEST MODE ===");
            System.out.println("Mock Email sent to: " + toEmail);
            System.out.println("Mock OTP is: " + otp);
            System.out.println("=================");
            return true; // Instantly succeed
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_APP_PASSWORD);
            }
        });

        try {
            javax.mail.Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL));
            message.setRecipients(javax.mail.Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("NBE - Account Opening Verification");
            message.setText("Welcome to National Bank of Egypt!\n\nYour Email verification OTP is: " + otp);

            Transport.send(message);
            System.out.println("Email Sent Successfully.");
            return true;
        } catch (Exception e) {
            System.err.println("Failed to send Email: " + e.getMessage());
            return false;
        }
    }
}