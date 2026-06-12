package com.example.aibuilder.service;

import com.example.aibuilder.model.BuildStatus;
import org.springframework.stereotype.Service;

@Service
public class BuildTracker {

    private String currentStep = "Waiting";
    private int progress = 0;

    public synchronized void update(
            String step,
            int progress
    ) {
        this.currentStep = step;
        this.progress = progress;
    }

    public synchronized BuildStatus getStatus() {

        return new BuildStatus(
                currentStep,
                progress
        );
    }
}