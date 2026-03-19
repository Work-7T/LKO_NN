package com.example.LKO_NN.entity;





public class Patch {
    private String patchId;
    private String roadId;
    private String[] segments;  // Array to hold the segment IDs

    // Getters and Setters
    public String getPatchId() {
        return patchId;
    }

    public void setPatchId(String patchId) {
        this.patchId = patchId;
    }

    public String getRoadId() {
        return roadId;
    }

    public void setRoadId(String roadId) {
        this.roadId = roadId;
    }

    public String[] getSegments() {
        return segments;
    }

    public void setSegments(String[] segments) {
        this.segments = segments;
    }
}

