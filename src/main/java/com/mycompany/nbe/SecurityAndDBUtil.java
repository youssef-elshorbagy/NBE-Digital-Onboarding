package com.mycompany.nbe;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import java.util.Date;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class SecurityAndDBUtil {

    private static final String MONGO_URI = EnvManager.get("MONGO_URI");
    
    private static final String DATABASE_NAME = "NBEDigitalOnboarding";
    private static final String COLLECTION_NAME = "customer_requests";
    
    public static boolean isValidNID(String nid) {
        return nid != null && nid.matches("\\d{14}");
    }

    public static boolean isValidMobile(String mobile) {
        return mobile != null && mobile.matches("01\\d{9}");
    }

    // SHA-256 Hashing Method for OTP
    public static String hashOTP(String otp) {
        if (otp == null || otp.isEmpty()) return "";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(otp.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing OTP", e);
        }
    }

    
    public static String sanitizeInput(String input) {
        if (input == null) return "";
        // Removes any characters that are not letters, numbers, spaces, or basic punctuation (Arabic & English)
        // This neutralizes HTML/XML tags (< >) and executable script brackets
        return input.replaceAll("[^a-zA-Z0-9\\s\\u0600-\\u06FF.,-]", "").trim();
    }
     
    
    public static void initializeDatabase() {
        try (MongoClient mongoClient = MongoClients.create(MONGO_URI)) {
            MongoDatabase database = mongoClient.getDatabase(DATABASE_NAME);
            System.out.println("Securely connected to MongoDB Atlas Cloud Database: " + database.getName());
        } catch (Exception e) {
            System.err.println("MongoDB Atlas Connection Error: " + e.getMessage());
        }
    }
    
    public static boolean isCustomerExists(String nid) {
        try (MongoClient mongoClient = MongoClients.create(MONGO_URI)) {
            MongoDatabase database = mongoClient.getDatabase(DATABASE_NAME);
            MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);

            Document found = collection.find(new Document("national_id", nid)).first();
            return found != null; 
        } catch (Exception e) {
            System.err.println("DB Customer Check Failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean saveFullCustomerApplication(
        String nid, String mobile, String email, String fullName,
        String dob, String gender, String governorate,
        String address, String correspondenceAddress, 
        String employer, String salary, 
        String accountType, String nameOnCard,
        String issueDate, String expiryDate,
        String frontImagePath, String backImagePath) {

        try (MongoClient mongoClient = MongoClients.create(MONGO_URI)) {
            MongoDatabase database = mongoClient.getDatabase(DATABASE_NAME);
            MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);

            Document application = new Document("national_id", nid)
                    .append("mobile_number", mobile)
                    .append("email_address", email)
                    .append("full_name", fullName)
                    .append("extracted_dob", dob)
                    .append("extracted_gender", gender)
                    .append("extracted_governorate", governorate)
                    .append("residence_address", address)
                    .append("correspondence_address", correspondenceAddress)
                    .append("employer_name", employer)
                    .append("monthly_salary", salary)
                    .append("account_type", accountType)
                    .append("name_on_card", nameOnCard)
                    .append("nid_issue_date", issueDate)
                    .append("nid_expiry_date", expiryDate)
                    .append("nid_front_path", frontImagePath)
                    .append("nid_back_path", backImagePath)
                    .append("submission_date", new Date())
                    .append("application_status", "PENDING_VERIFICATION");

            collection.insertOne(application);
            return true;
        } catch (Exception e) {
            System.err.println("Database Insert Failed: " + e.getMessage());
            return false;
        }
    }
}