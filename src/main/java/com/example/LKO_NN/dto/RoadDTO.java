package com.example.LKO_NN.dto;


import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;



public class RoadDTO {

    @JsonProperty("gid")
    private Long gId;
    
    @JsonProperty("road_id")
    private String roadId;

    @JsonProperty("zone_no")
    private String zoneNo;
    

    @JsonProperty("zone_name")
    private String zoneName;

    @JsonProperty("ward_no")
    private String wardNo;

    @JsonProperty("ward_name")
    private String wardName;

    private String ownership;

    private String category;

    @JsonProperty("road_name")
    private String roadName;

    @JsonProperty("row_meter")
    private Long rowMeter;

    @JsonProperty("carriage_w")
    private Double carriageW;

    @JsonProperty("material")
    private String carriageM;

    private String condition;

    @JsonProperty("yoc")
    private Integer  yearOfCo;

    private String cus;
    private String educationa;
    private String hospital;
    
    @JsonProperty("bank_atm")
    private String bankAtm;
    
    @JsonProperty("confirmed_at")
    private LocalDateTime confirmedAt;



    @JsonProperty("geom_wkt")
    private String geomWKT;

    // ✅ Constructor covering all fields
    public RoadDTO(Long gId, String roadId ,String zoneNo, String zoneName, String wardNo, String wardName,
                   String ownership, String category, String roadName,
                   Long rowMeter, Double carriageW, String carriageM, String condition,
                   Integer  yearOfCo, String cus, String educationa, String hospital, String bankAtm, LocalDateTime confirmedAt,
                   String geomWKT) {
        this.gId = gId;
        this.roadId = roadId;
        this.zoneNo = zoneNo;
        this.zoneName = zoneName;
        this.wardNo = wardNo;
        this.wardName = wardName;
        this.ownership = ownership;
      
        this.category = category;
        this.roadName = roadName;
        this.rowMeter = rowMeter;
        this.carriageW = carriageW;
        this.carriageM = carriageM;
        this.condition = condition;
        this.yearOfCo = yearOfCo;
        this.cus = cus;
        this.educationa = educationa;
        this.hospital = hospital;
        this.bankAtm = bankAtm;
        this.confirmedAt = confirmedAt;
        
        this.geomWKT = geomWKT;
    }

    // ✅ Add getters for all fields (generate with IDE or Lombok if needed)

    public Long getGisId() { return gId; }
    public String getRoadId() { return roadId; }
    public String getZoneNo() { return zoneNo; }
    public String getZoneName() { return zoneName; }
    public String getWardNo() { return wardNo; }
    public String getWardName() { return wardName; }
    public String getOwnership() { return ownership; }

    public String getCategory() { return category; }
    public String getRoadName() { return roadName; }
    public Long getRowMeter() { return rowMeter; }
    public Double getCarriageW() { return carriageW; }
    public String getCarriageM() { return carriageM; }
    public String getCondition() { return condition; }
    public Integer  getYearOfCo() { return yearOfCo; }
    public String getCus() { return cus; }
    public String getEducationa() { return educationa; }
    public String getHospital() { return hospital; }
    public String getBankAtm() { return bankAtm; }
    public LocalDateTime getConfirmedAt() {return confirmedAt;}
    public String getGeomWkt() { return geomWKT; }
}

