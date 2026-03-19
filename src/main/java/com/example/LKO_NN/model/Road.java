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
public class Road {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long gid;
    @Column(name = "road_id", unique = true)
    private String roadId;
    public String getRoadId() {
		return roadId;
	}
	public void setRoadId(String roadId) {
		this.roadId = roadId;
	}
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
    // getters and setters
}
