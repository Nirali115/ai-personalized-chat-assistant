package org.example.utill;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class VectorStore {

    public static void add(String text, List<Double> embedding) {

        List<VectorData> data = new ArrayList<>(readFromFile());

        data.add(new VectorData(embedding, text));

        writeToFile(data);
    }

    public static List<VectorData> readFromFile() {
        try {
            File file = new File("v.json");

            if (!file.exists() || file.length() == 0) {
                return new ArrayList<>();
            }

            ObjectMapper mapper = new ObjectMapper();
            return Arrays.asList(mapper.readValue(file, VectorData[].class));

        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static void writeToFile(List<VectorData> data) {
        try {
            ObjectMapper mapper = new ObjectMapper();

            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(new File("v.json"), data);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String searchRelevant(String query,List<Double> queryEmbedding) {

        List<VectorData> data = readFromFile();

        if (data.isEmpty()) return "";

        if (queryEmbedding.isEmpty()) {
            return ""; // 🔥 avoid crash
        }

        double maxSimilarity = -1;
        String bestMatch = "";

        for (VectorData item : data) {
            double similarity = cosineSimilarity(queryEmbedding, item.getEmbedding());

            if (similarity > maxSimilarity) {
                maxSimilarity = similarity;
                bestMatch = item.getText();
            }
        }

        // 🔥 threshold to avoid bad matches
        if (maxSimilarity < 0.75) {
            return "";
        }

        return bestMatch;
    }

    private static double cosineSimilarity(List<Double> v1, List<Double> v2) {
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        if (v1 == null || v2 == null || v1.isEmpty() || v2.isEmpty()) {
            throw new RuntimeException("Embedding vectors are empty!");
        }

        if (v1.size() != v2.size()) {
            throw new RuntimeException("Embedding sizes mismatch: " + v1.size() + " vs " + v2.size());
        }

        for (int i = 0; i < v1.size(); i++) {
            dotProduct += v1.get(i) * v2.get(i);
            normA += Math.pow(v1.get(i), 2);
            normB += Math.pow(v2.get(i), 2);
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}