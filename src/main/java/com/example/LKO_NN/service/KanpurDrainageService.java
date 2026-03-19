package com.example.LKO_NN.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.example.LKO_NN.repository.KanpurDrainageRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;



@Service
public class KanpurDrainageService {
	
	@Autowired
	private KanpurDrainageRepository drainageRepository;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	/*
	 * ------------------------------- FETCH DRAINS FOR MAP
	 * -------------------------------
	 */
	public Map<String, Object> fetchDrainage(String zoneName, String wardName, String wardNo) {
		List<Map<String, Object>> drains = drainageRepository.getDrainsByZoneAndWard(zoneName, wardName, wardNo);

		Map<String, Object> response = new HashMap<>();
		response.put("status", true);
		response.put("count", drains.size());
		response.put("data", drains);

		return response;
	}

	/*
	 * ------------------------------- FETCH SINGLE DRAIN BY gid
	 * -------------------------------
	 */
	public Map<String, Object> fetchDrainByGid(Integer gid) {
		return Map.of("status", true, "data", drainageRepository.getDrainByGid(gid));
	}

	/*
	 * ------------------------------- UPDATE DRAIN -------------------------------
	 */
	public void updateDrain(Integer gid, Map<String, Object> payload, String updatedBy) {
		drainageRepository.updateDrain(gid, payload,updatedBy);
	}


	public void createDrain(Map<String, Object> payload, String username) {

	    if (payload.get("wkt_geom") == null) {
	        throw new IllegalArgumentException("Geometry is required");
	    }

	    if (username == null || username.isBlank()) {
	        username = "mobile_unknown";
	    }

	    // ✅ ensure table + audit columns
	    drainageRepository.ensureMobileDrainTable();

	    // ✅ pass username to repository
	    drainageRepository.insertMobileDrain(payload, username);
	}
	
	
	
	public int markDrainNotExist(Integer gid, String updatedBy) {

	    if (updatedBy == null || updatedBy.isBlank()) {
	        updatedBy = "mobile_unknown";
	    }

	    String sql = """
	        UPDATE kanpur_nn.kanpur_drain
	        SET
	            condition   = 'NOT EXIST',
	            status      = 'NOT EXIST',
	            is_updated  = TRUE,
	            updated_by  = ?,
	            updated_at  = now()
	        WHERE gid = ?;
	    """;

	    return jdbcTemplate.update(sql, updatedBy, gid);
	}
	
	
//	public List<Map<String, Object>> fetchNewCreatedDrains() {
//
//	    String sql = """
//	        SELECT
//	            gid,
//	            zone_name,
//	            ward_name,
//	            ward_no,
//	            ST_AsGeoJSON(geom) AS geojson
//	        FROM kanpur_nn.new_created_drain_table_mobile
//	        WHERE geom IS NOT NULL
//	          AND ST_IsValid(geom);
//	    """;
//
//	    return jdbcTemplate.queryForList(sql);
//	}
	
	
	public List<Map<String, Object>> fetchNewCreatedDrains(
	        String zoneNo,
	        String wardNo
	) {

	    String sql = """
	        SELECT
	            gid,
	            zone_no,
	            zone_name,
	            ward_no,
	            ward_name,
	            ST_AsGeoJSON(geom) AS geojson
	        FROM kanpur_nn.new_created_drain_table_mobile
	        WHERE geom IS NOT NULL
	          AND ST_IsValid(geom)
	          AND zone_no = ?
	          AND ward_no = ?;
	    """;

	    return jdbcTemplate.queryForList(sql, zoneNo, wardNo);
	}


}
