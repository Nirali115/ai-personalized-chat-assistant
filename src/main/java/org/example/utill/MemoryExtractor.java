package org.example.utill;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;

public class MemoryExtractor {


    private static final String API_KEY = "YOUR_API_KEY";

    public static void process(String userInput, OkHttpClient client) {
        try {
            if (userInput.trim().endsWith("?")) {
                return; // skip extraction for questions
            }
            JSONObject extracted = extractMemoryUsingAI(userInput, client);
            JSONObject memory = SmartMemoryService.loadMemory();
            for (String key : extracted.keySet()) {

                // ❌ skip unwanted fields
                if (key.equalsIgnoreCase("TargetInfo") ||
                        key.equalsIgnoreCase("UserIntent") ||
                        key.equalsIgnoreCase("query")) {
                    continue;
                }

                // ❌ skip nested JSON
                if (extracted.get(key) instanceof JSONObject) {
                    continue;
                }

                Object newValue = extracted.get(key);

                // 🔥 FILTER BAD VALUES
                if (newValue == null) continue;

                String value = newValue.toString().trim();

                if (value.isEmpty() ||
                        value.equalsIgnoreCase("unknown") ||
                        value.equalsIgnoreCase("not known") ||
                        value.equalsIgnoreCase("n/a") ||
                        value.equalsIgnoreCase("null")) {
                    continue; // ❌ skip storing
                }
                String normalizedKey = key.toLowerCase().trim();

                // ✅ check existing value
                if (memory.has(normalizedKey)) {
                    Object oldValue = memory.get(normalizedKey);

                    // if same value → skip
                    if (oldValue.toString().equalsIgnoreCase(newValue.toString())) {
                        continue;
                    }

                    // 🔥 update with new value
                    memory.put(normalizedKey, newValue);
                    System.out.println("Updated memory: " + normalizedKey + " = " + newValue);

                } else {
                    // 🆕 new field
                    memory.put(normalizedKey, newValue);
                    System.out.println("Added memory: " + normalizedKey + " = " + newValue);
                }
            }

            SmartMemoryService.saveMemory(memory);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private static JSONObject extractMemoryUsingAI(String userInput, OkHttpClient client) throws Exception {

        JSONObject json = new JSONObject();
        json.put("model", "openai/gpt-3.5-turbo");

        JSONArray messages = new JSONArray();

        JSONObject system = new JSONObject();
        system.put("role", "system");

        system.put("content",
                "You are a strict JSON generator.\n\n" +

                        "Extract ONLY personal user information.\n\n" +

                        "Rules:\n" +
                        "1. Output MUST be valid JSON\n" +
                        "2. Keys must be lowercase\n" +
                        "3. Use ONLY: name, age, city, father_name, brother_name\n" +
                        "4. NO unknown or guessed values\n" +
                        "5. If nothing found → return {}\n" +
                        "6. NO explanation text\n\n" +

                        "Examples:\n" +
                        "Input: My name is nmh\n" +
                        "Output: {\"name\":\"Nirali\"}\n\n" +

                        "Input: I live in hjyy\n" +
                        "Output: {\"city\":\"Pune\"}\n"
        );
        //system.put("content", "Extract user information as JSON. Only return JSON.");

        JSONObject user = new JSONObject();
        user.put("role", "user");
        user.put("content", "Text: " + userInput);

        messages.put(system);
        messages.put(user);

        json.put("messages", messages);

        RequestBody body = RequestBody.create(
                json.toString(), MediaType.parse("application/json"));

        Request request = new Request.Builder()
                .url("https://openrouter.ai/api/v1/chat/completions")
                .post(body)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .build();

        Response response = client.newCall(request).execute();
        String responseBody = response.body().string();

        JSONObject jsonObject = new JSONObject(responseBody);
        String content = jsonObject
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content");

        content = content.trim();

// 🔥 handle bad responses
        if (!content.startsWith("{")) {
            System.out.println("Invalid JSON from AI: " + content);
            return new JSONObject();
        }

        return new JSONObject(content);
    }
}
