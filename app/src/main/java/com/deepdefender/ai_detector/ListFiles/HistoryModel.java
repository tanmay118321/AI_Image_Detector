package com.deepdefender.ai_detector.ListFiles;

public class HistoryModel {

    private boolean isAiGenerated;
    private float aiProbability;
    private String description;
    private String time;
    private String imageUri; // REAL IMAGE URI

    public HistoryModel(boolean isAiGenerated,
                        float aiProbability,
                        String description,
                        String time,
                        String imageUri) {
        this.isAiGenerated = isAiGenerated;
        this.aiProbability = aiProbability;
        this.description = description;
        this.time = time;
        this.imageUri = String.valueOf(imageUri);
    }

    public boolean isAiGenerated() {
        return isAiGenerated;
    }

    public float getAiProbability() {
        return aiProbability;
    }

    public String getDescription() {
        return description;
    }

    public String getTime() {
        return time;
    }

    public String getImageUri() {
        return imageUri;
    }
}
