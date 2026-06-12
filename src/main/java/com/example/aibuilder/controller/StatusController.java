package com.example.aibuilder.controller;

import com.example.aibuilder.model.BuildStatus;
import com.example.aibuilder.service.BuildTracker;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class StatusController {

    private final BuildTracker tracker;

    public StatusController(
            BuildTracker tracker
    ) {
        this.tracker = tracker;
    }

    @GetMapping("/status")
    public BuildStatus getStatus() {
        return tracker.getStatus();
    }
}