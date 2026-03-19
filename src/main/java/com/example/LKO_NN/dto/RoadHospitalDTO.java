package com.example.LKO_NN.dto;

import java.util.List;

public class RoadHospitalDTO {
	  private Long roadId;
	    private String roadGeom;
	    private Double rowMeter;
	    private List<String> nearbyHospitals;
	    private Integer hospitalCount;
	    private String priority;
		public Long getRoadId() {
			return roadId;
		}
		public void setRoadId(Long roadId) {
			this.roadId = roadId;
		}
		public String getRoadGeom() {
			return roadGeom;
		}
		public void setRoadGeom(String roadGeom) {
			this.roadGeom = roadGeom;
		}
		public Double getRowMeter() {
			return rowMeter;
		}
		public void setRowMeter(Double rowMeter) {
			this.rowMeter = rowMeter;
		}
		public List<String> getNearbyHospitals() {
			return nearbyHospitals;
		}
		public void setNearbyHospitals(List<String> nearbyHospitals) {
			this.nearbyHospitals = nearbyHospitals;
		}
		public Integer getHospitalCount() {
			return hospitalCount;
		}
		public void setHospitalCount(Integer hospitalCount) {
			this.hospitalCount = hospitalCount;
		}
		public String getPriority() {
			return priority;
		}
		public void setPriority(String priority) {
			this.priority = priority;
		}
	    
	    
	    
}