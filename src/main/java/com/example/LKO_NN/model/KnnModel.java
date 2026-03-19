package com.example.LKO_NN.model;


import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import org.locationtech.jts.geom.MultiLineString;
@Entity
@Table(name = "kanpur_road_net",schema = "kanpur_nn")

public class KnnModel {
		
	    @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long gid;
	    
	    @Column(name = "road_id", unique = true)
	    private String roadId;
	    
		public void setRoadId(String roadId) {
			this.roadId = roadId;
		}
	    
	    public String getRoadId() {
			return roadId;
		}
	    
	
		
		@Column(name = "gis_id")
		private Long gisId;

		@Column(name = "zone_no")
		private String zoneNo;

		@Column(name = "ward_name")
		private String wardName;

		@Column(name = "ownership")
		private String ownership;



		@Column(name = "category")
		private String category;

		@Column(name = "road_name")
		private String roadName;

		@Column(name = "row_meter")
		private Long rowMeter;

		@Column(name = "carriage_w")
		private Double carriageW;

		@Column(name = "material")
		private String carriageM;

		@Column(name = "condition")
		private String condition;

		@Column(name = "yoc")
		private Integer  yearOfCo;

		@Column(name = "cus")
		private String cus;

		@Column(name = "educationa")
		private String educationa;

		@Column(name = "hospital")
		private String hospital;

		@Column(name = "bank_atm")
		private String bankAtm;

//		@Column(name = "confirmed_at")
//		private String confirmedAt;

		private String name;
	    @Column(name = "zone_name")
	    private String zoneName;
	    @Column(name = "ward_no")
	    private String wardNo;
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
		
		public void setWardName(String wardName) {
		    this.wardName = wardName;
		}

		@Column(columnDefinition = "geometry(MultiLineString, 4326)")
	    private MultiLineString geom;
		public Long getId() {
			return gid;
		}
		public void setId(Long gid) {
			this.gid = gid;
		}
		public String getName() {
			return name;
		}
		public void setName(String name) {
			this.name = name;
		}
		public MultiLineString getGeom() {
			return geom;
		}
		public void setGeom(MultiLineString geom) {
			this.geom = geom;
		}
		
		@Column(name = "is_confirmed")
	    private Boolean isConfirmed = false;
		
	    @Column(name = "confirmed_at")
	    private LocalDateTime confirmedAt;
	    
		public Boolean getIsConfirmed() {
			return isConfirmed;
		}
		public void setIsConfirmed(Boolean isConfirmed) {
			this.isConfirmed = isConfirmed;
		}
		public LocalDateTime getConfirmedAt() {
			return confirmedAt;
		}
		public void setConfirmedAt(LocalDateTime confirmedAt) {
			this.confirmedAt = confirmedAt;
		}
		
		
		public Long getGisId() {
		    return gisId;
		}
		
		public String getZoneNo() {
		    return zoneNo;
		}

		public String getWardName() {
		    return wardName;
		}

		public String getOwnership() {
		    return ownership;
		}



		public String getCategory() {
		    return category;
		}

		public String getRoadName() {
		    return roadName;
		}

		public Long getRowMeter() {
		    return rowMeter;
		}

		public Double getCarriageW() {
		    return carriageW;
		}

		public String getCarriageM() {
		    return carriageM;
		}

		public String getCondition() {
		    return condition;
		}

		public Integer  getYearOfCo() {
		    return yearOfCo;
		}

		public String getCus() {
		    return cus;
		}

		public String getEducationa() {
		    return educationa;
		}

		public String getHospital() {
		    return hospital;
		}

		public String getBankAtm() {
		    return bankAtm;
		}

		
		
}

