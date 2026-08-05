package com.mycompany.nbe;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class OCRUtil {

    private static final String API_URL = "http://localhost:8000/api/v1/extract-id";

    public static Map<String, String> extractData(File frontFile, File backFile) throws Exception {
        String boundary = "---Boundary" + System.currentTimeMillis();

        byte[] body = buildMultipartBody(frontFile, backFile, boundary);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return parseSimpleJson(response.body());
        } else {
            throw new IOException("API returned error: " + response.statusCode());
        }
    }

    private static byte[] buildMultipartBody(File front, File back, String boundary) throws IOException {
        java.io.ByteArrayOutputStream byteStream = new java.io.ByteArrayOutputStream();

        // Add Front Image
        byteStream.write(("--" + boundary + "\r\n").getBytes());
        byteStream.write(("Content-Disposition: form-data; name=\"front\"; filename=\"" + front.getName() + "\"\r\n").getBytes());
        byteStream.write(("Content-Type: image/jpeg\r\n\r\n").getBytes());
        byteStream.write(Files.readAllBytes(front.toPath()));
        byteStream.write(("\r\n").getBytes());

        // Add Back Image
        byteStream.write(("--" + boundary + "\r\n").getBytes());
        byteStream.write(("Content-Disposition: form-data; name=\"back\"; filename=\"" + back.getName() + "\"\r\n").getBytes());
        byteStream.write(("Content-Type: image/jpeg\r\n\r\n").getBytes());
        byteStream.write(Files.readAllBytes(back.toPath()));
        byteStream.write(("\r\n--" + boundary + "--\r\n").getBytes());

        return byteStream.toByteArray();
    }

    private static Map<String, String> parseSimpleJson(String json) {
        Map<String, String> map = new HashMap<>();
        json = json.trim().replaceAll("^\\{|\\}$", "");
        String[] pairs = json.split("\",\"");

        for (String pair : pairs) {
            String[] keyValue = pair.split("\":\"", 2);
            if (keyValue.length == 2) {
                String key = keyValue[0].replaceAll("[\"]", "").trim();
                String value = keyValue[1].replaceAll("[\"]", "").trim();
                map.put(key, value);
            }
        }
        return map;
    }
}