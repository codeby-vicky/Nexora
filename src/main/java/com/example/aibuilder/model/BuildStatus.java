package com.example.aibuilder.model;

public class BuildStatus {

    private String step;
    private int progress;

    public BuildStatus() {
    }

    public BuildStatus(
            String step,
            int progress
    ) {
        this.step = step;
        this.progress = progress;
    }

    public String getStep() {
        return step;
    }

    public void setStep(String step) {
        this.step = step;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }
}