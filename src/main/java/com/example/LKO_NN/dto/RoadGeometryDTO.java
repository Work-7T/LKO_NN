package com.example.LKO_NN.dto;
import com.fasterxml.jackson.annotation.JsonProperty;

public class RoadGeometryDTO {

    @JsonProperty("geomWKT")
    private String geomWKT;

    public String getGeomWKT() {
        return geomWKT;
    }

    public void setGeomWKT(String geomWKT) {
        this.geomWKT = geomWKT;
    }
}
