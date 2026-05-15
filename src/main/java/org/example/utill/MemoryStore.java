package org.example.utill;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.util.Map;

public class MemoryStore {

    public static String getMemoryContext() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            File file = new File("kkk.json");

            if (!file.exists()) return "";

            Map<String, String> memory = mapper.readValue(file, Map.class);

            StringBuilder sb = new StringBuilder();

            for (Map.Entry<String, String> entry : memory.entrySet()) {
                sb.append(entry.getKey())
                        .append(" is ")
                        .append(entry.getValue())
                        .append(". ");
            }

            return sb.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
}