package org.example.utill;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class VectorService {

    private static final String API_KEY = "YOUR_API_KEY";

    public static List<Double> getEmbedding(String text) {
        try {
            OkHttpClient client = new OkHttpClient();

            JSONObject json = new JSONObject();
            json.put("model", "text-embedding-3-small");
            json.put("input", text);

            RequestBody body = RequestBody.create(
                    json.toString(), MediaType.parse("application/json"));

            Request request = new Request.Builder()
                    .url("https://openrouter.ai/api/v1/embeddings")
                    .post(body)
                    .addHeader("Authorization", "Bearer " + API_KEY)
                    .addHeader("Content-Type", "application/json")
                    .build();

            Response response = client.newCall(request).execute();
            String responseBody = response.body().string();
           // System.out.println("EMBEDDING RESPONSE: " + responseBody);

            JSONObject res = new JSONObject(responseBody);
            if (!res.has("data")) {
                System.out.println("Embedding API error: " + res.toString());
                return new ArrayList<>(); // return empty list safely
            }

            JSONArray arr = res.getJSONArray("data")
                    .getJSONObject(0)
                    .getJSONArray("embedding");

            // ✅ Convert to List<Double>
            List<Double> embedding = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                embedding.add(arr.getDouble(i));
            }

            return embedding;

        } catch (Exception e) {
            System.out.println("Embedding failed: " + e.getMessage());
            return null;
        }
    }
}