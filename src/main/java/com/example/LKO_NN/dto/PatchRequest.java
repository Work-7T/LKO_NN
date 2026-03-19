package com.example.LKO_NN.dto;



import java.util.List;
import com.example.LKO_NN.entity.Patch;

public class PatchRequest {

  private String roadId;
  private Integer startPoint;
  private Integer endPoint;
  private Long projectId;
  private Long userId;
 
  private List<String> patchIds;


  // Getters and setters
  public String getRoadId() {
      return roadId;
  }

  public void setRoadId(String roadId) {
      this.roadId = roadId;
  }

  public Integer getStartPoint() {
      return startPoint;
  }

  public void setStartPoint(Integer startPoint) {
      this.startPoint = startPoint;
  }

  public Integer getEndPoint() {
      return endPoint;
  }

  public void setEndPoint(Integer endPoint) {
      this.endPoint = endPoint;
  }

//Getters and Setters
  public Long getProjectId() {
      return projectId;
  }

  public void setProjectId(Long projectId) {
      this.projectId = projectId;
  }
  public Long getUserId() {
      return userId;
  }

  public void setUserId(Long userId) {
      this.userId = userId;
  }

  public List<String> getPatchIds() {
      return patchIds;
  }

  public void setPatchIds(List<String> patchIds) {
      this.patchIds = patchIds;
  }
}
