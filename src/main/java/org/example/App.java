package org.example;

import okhttp3.*;
import org.example.utill.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class App {

    static final String API_KEY = "YOUR_API_KEY";

    public static void main(String[] args) throws IOException {

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .build();
        Scanner scanner = new Scanner(System.in);


        JSONArray messages = MemoryService.loadMessages();
        if (messages.length() == 0) {
            JSONObject systemMsg = new JSONObject();
            systemMsg.put("role", "system");
            systemMsg.put("content", "You are a helpful Java and AI mentor. Explain concepts simply with examples.");
            messages.put(systemMsg);
        }


        while (true) {
            System.out.print("You: ");
            String userInput = scanner.nextLine();

            if (userInput.equalsIgnoreCase("exit")) break;
            MemoryExtractor.process(userInput, client);
            List<Double> embedding = VectorService.getEmbedding(userInput);
            VectorStore.add(userInput,embedding);
            String context = VectorStore.searchRelevant(userInput,embedding);

            JSONObject json = new JSONObject();
            json.put("model", "openai/gpt-3.5-turbo");
            JSONObject msg = new JSONObject();
            msg.put("role", "user");
            msg.put("content", userInput);
            messages.put(msg);
            String memoryContext = MemoryStore.getMemoryContext(); // ✅ ADD HERE

            JSONObject systemMsg = new JSONObject();
            systemMsg.put("role", "system");

            systemMsg.put("content",
                    "You are a helpful assistant.\n\n" +

                            "You MUST follow these rules strictly:\n" +
                            "1. Answer personal questions ONLY from USER MEMORY.\n" +
                            "2. If the answer is not in memory → say 'I don't know'.\n" +
                            "3. DO NOT guess, assume, or hallucinate.\n" +
                            "4. Do NOT use general knowledge for personal questions.\n\n" +

                            "USER MEMORY:\n" + memoryContext + "\n\n" +
                            "RELEVANT CONTEXT:\n" + context
            );
            JSONArray cleanedMessages = new JSONArray();
            cleanedMessages.put(systemMsg);
            int start = Math.max(0, messages.length() - 6);

            for (int i = start; i < messages.length(); i++) {
                cleanedMessages.put(messages.getJSONObject(i));
            }
            json.put("messages", cleanedMessages);

            RequestBody body = RequestBody.create(
                    json.toString(), MediaType.parse("application/json"));

            Request request = new Request.Builder()
                    .url("https://openrouter.ai/api/v1/chat/completions")
                    .post(body)
                    .addHeader("Authorization", "Bearer " + API_KEY)
                    .addHeader("HTTP-Referer", "http://localhost")
                    .addHeader("X-Title", "chatbot-app")
                    .build();

            Response response = client.newCall(request).execute();
            String responseBody = response.body().string();

            System.out.println("FULL RESPONSE: " + responseBody);

            JSONObject jsonObject = new JSONObject(responseBody);

            String botResponse = jsonObject
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");

            System.out.println("Bot: " + botResponse);
            JSONObject botMsg = new JSONObject();
            botMsg.put("role", "assistant");
            botMsg.put("content", botResponse);

            messages.put(botMsg);
            MemoryService.saveMessages(messages);
        }
    }
}