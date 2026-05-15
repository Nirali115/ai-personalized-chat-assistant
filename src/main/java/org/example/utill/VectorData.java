package org.example.utill;

import org.json.JSONArray;

import java.util.List;

public class VectorData {
    private List<Double> embedding;
    private String text;

    public VectorData() {}

    public VectorData(List<Double> embedding, String text) {
        this.embedding = embedding;
        this.text = text;
    }

    public List<Double> getEmbedding() {
        return embedding;
    }

    public String getText() {
        return text;
    }
}

