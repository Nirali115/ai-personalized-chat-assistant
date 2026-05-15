package org.example.utill;

import org.json.JSONObject;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;

public class SmartMemoryService {

    private static final String FILE_NAME = "kkk.json";

    public static JSONObject loadMemory() {
        try {
            File file = new File(FILE_NAME);
            if (!file.exists()) return new JSONObject();

            String content = new String(Files.readAllBytes(file.toPath()));
            return new JSONObject(content);

        } catch (Exception e) {
            return new JSONObject();
        }
    }

    public static void saveMemory(JSONObject memory) {
        try (FileWriter file = new FileWriter(FILE_NAME)) {
            file.write(memory.toString(2));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}