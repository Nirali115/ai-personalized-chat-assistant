package org.example.utill;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.json.JSONArray;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;

public class MemoryService {
    private static final String FILE_NAME = "abc.json";
    private static final ObjectMapper mapper = new ObjectMapper();

    public static JSONArray loadMessages() {
        try {
            File file = new File(FILE_NAME);

            if (!file.exists()) {
                return new JSONArray();
            }

            String content = new String(Files.readAllBytes(file.toPath()));
            return new JSONArray(content);

        } catch (Exception e) {
            return new JSONArray();
        }
    }

    // Save to file
    public static void saveMessages(JSONArray messages) {
        try (FileWriter file = new FileWriter(FILE_NAME)) {
            file.write(messages.toString(2)); // pretty print
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
