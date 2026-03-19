package com.example.LKO_NN.dto;



import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class BoundaryRequest {

    @JsonProperty("zone_no")
    private String zoneNo;

    @JsonProperty("zone_name")
    private String zoneName;

    @JsonProperty("ward_no")
    private String wardNo;

    @JsonProperty("ward_name")
    private String wardName;

    // geometry: list of {lat, lng}
    private List<GeometryPoint> geometry;

    // ----- getters & setters -----

    public String getZoneNo() {
        return zoneNo;
    }

    public void setZoneNo(String zoneNo) {
        this.zoneNo = zoneNo;
    }

    public String getZoneName() {
        return zoneName;
    }

    public void setZoneName(String zoneName) {
        this.zoneName = zoneName;
    }

    public String getWardNo() {
        return wardNo;
    }

    public void setWardNo(String wardNo) {
        this.wardNo = wardNo;
    }

    public String getWardName() {
        return wardName;
    }

    public void setWardName(String wardName) {
        this.wardName = wardName;
    }

    public List<GeometryPoint> getGeometry() {
        return geometry;
    }

    public void setGeometry(List<GeometryPoint> geometry) {
        this.geometry = geometry;
    }

    // ===== inner class for geometry points =====
    public static class GeometryPoint {

        private double lat;
        private double lng;

        public double getLat() {
            return lat;
        }

        public void setLat(double lat) {
            this.lat = lat;
        }

        public double getLng() {
            return lng;
        }

        public void setLng(double lng) {
            this.lng = lng;
        }
    }
}
