package com.example.aibuilder.dto;

import java.util.List;

public class ProjectResponse {

    private String projectName;
    private List<FileItem> files;

    public static class FileItem {
        public String path;
        public String content;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public List<FileItem> getFiles() {
        return files;
    }

    public void setFiles(List<FileItem> files) {
        this.files = files;
    }
}