package com.example.LKO_NN.dto;






import java.util.List;
import com.example.LKO_NN.entity.Patch;

public class GroupedPatchesResponse {

    private Long projectId;
    private int totalPatches;
    private List<Patch> patches;

    public GroupedPatchesResponse(Long projectId, int totalPatches, List<Patch> patches) {
        this.projectId = projectId;
        this.totalPatches = totalPatches;
        this.patches = patches;
    }

    public Long getProjectId() {
        return projectId;
    }

    public int getTotalPatches() {
        return totalPatches;
    }

    public List<Patch> getPatches() {
        return patches;
    }
}
