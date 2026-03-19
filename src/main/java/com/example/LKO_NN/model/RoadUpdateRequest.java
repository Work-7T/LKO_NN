package com.example.LKO_NN.model;

import java.util.Map;

public class RoadUpdateRequest {
    private Double roadId;
    private Map<String, Object> originalData;
    private Map<String, Object> newData;

    private String reason;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }


    private String userId;  // 👈 Add this


    public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public Long getRoadId() {
        return roadId != null ? roadId.longValue() : null;
    }

	public void setRoadId(Double roadId) {
		this.roadId = roadId;
	}

	public Map<String, Object> getOriginalData() {
        return originalData;
    }

    public void setOriginalData(Map<String, Object> originalData) {
        this.originalData = originalData;
    }

    public Map<String, Object> getNewData() {
        return newData;
    }

    public void setNewData(Map<String, Object> newData) {
        this.newData = newData;
    }
}


