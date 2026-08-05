package com.mycompany.nbe;

import java.time.LocalDate;
import java.time.Period;
import java.util.HashMap;
import java.util.Map;

public class NIDParser {

    private static final Map<String, String> GOVERNORATES = new HashMap<>();

    static {
        GOVERNORATES.put("01", "القاهرة (Cairo)");
        GOVERNORATES.put("02", "الإسكندرية (Alexandria)");
        GOVERNORATES.put("03", "بورسعيد (Port Said)");
        GOVERNORATES.put("04", "السويس (Suez)");
        GOVERNORATES.put("11", "دمياط (Damietta)");
        GOVERNORATES.put("12", "الدقهلية (Dakahlia)");
        GOVERNORATES.put("13", "الشرقية (Sharqia)");
        GOVERNORATES.put("14", "القليوبية (Qalyubia)");
        GOVERNORATES.put("15", "كفر الشيخ (Kafr El Sheikh)");
        GOVERNORATES.put("16", "الغربية (Gharbia)");
        GOVERNORATES.put("17", "المنوفية (Monufia)");
        GOVERNORATES.put("18", "البحيرة (Beheira)");
        GOVERNORATES.put("19", "الإسماعيلية (Ismailia)");
        GOVERNORATES.put("21", "الجيزة (Giza)");
        GOVERNORATES.put("22", "بني سويف (Beni Suef)");
        GOVERNORATES.put("23", "الفيوم (Fayoum)");
        GOVERNORATES.put("24", "المنيا (Minya)");
        GOVERNORATES.put("25", "أسيوط (Asyut)");
        GOVERNORATES.put("26", "سوهاج (Sohag)");
        GOVERNORATES.put("27", "قنا (Qena)");
        GOVERNORATES.put("28", "أسوان (Aswan)");
        GOVERNORATES.put("29", "الأقصر (Luxor)");
        GOVERNORATES.put("31", "البحر الأحمر (Red Sea)");
        GOVERNORATES.put("32", "الوادي الجديد (New Valley)");
        GOVERNORATES.put("33", "مطروح (Matrouh)");
        GOVERNORATES.put("34", "شمال سيناء (North Sinai)");
        GOVERNORATES.put("35", "جنوب سيناء (South Sinai)");
        GOVERNORATES.put("88", "خارج الجمهورية (Foreign Born)");
    }

    public static String getBirthDate(String nid) {
        if (nid == null || nid.length() != 14) return "";
        String century = nid.substring(0, 1).equals("2") ? "19" : "20";
        String year = nid.substring(1, 3);
        String month = nid.substring(3, 5);
        String day = nid.substring(5, 7);
        return century + year + "-" + month + "-" + day;
    }

    public static String getGender(String nid) {
        if (nid == null || nid.length() != 14) return "";
        int genderDigit = Character.getNumericValue(nid.charAt(12));
        return (genderDigit % 2 == 0) ? "أنثى (Female)" : "ذكر (Male)";
    }

    public static String getGovernorate(String nid) {
        if (nid == null || nid.length() != 14) return "";
        String code = nid.substring(7, 9);
        return GOVERNORATES.getOrDefault(code, "غير محدد (Unknown)");
    }

    public static int calculateAge(String nid) {
        String dobString = getBirthDate(nid);
        if (dobString == null || dobString.isEmpty()) {
            return 0;
        }
        
        try {
            LocalDate dob = LocalDate.parse(dobString);
            return Period.between(dob, LocalDate.now()).getYears();
        } catch (Exception e) {
            System.err.println("Error calculating age: " + e.getMessage());
            return 0;
        }
    }
}