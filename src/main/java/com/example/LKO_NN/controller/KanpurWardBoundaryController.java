package com.example.LKO_NN.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.LKO_NN.dto.BoundaryRequest;
import com.example.LKO_NN.service.KanpurDynamicDataService;

@RestController
@RequestMapping("/api/kanpur_boundary")
public class KanpurWardBoundaryController {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private KanpurDynamicDataService dynamicDataService;

	@PostMapping("/save")
	public ResponseEntity<?> saveBoundary(@RequestParam("nagarNigam") String nagarNigam,
			@RequestBody BoundaryRequest request, @RequestHeader(value = "X-User", required = false) String updatedBy) {

		// fallback safety
		if (updatedBy == null || updatedBy.isBlank()) {
			updatedBy = "mobile_unknown";
		}

		System.out.println("📩 Boundary save for: " + nagarNigam);
		System.out.println("👤 updated_by = " + updatedBy);

		dynamicDataService.saveBoundary(nagarNigam, request, updatedBy);

		return ResponseEntity
				.ok(Map.of("success", true, "message", "Boundary saved successfully", "updatedBy", updatedBy));
	}

	private boolean columnExists(String schema, String table, String column) {
		String sql = """
				    SELECT COUNT(*)
				    FROM information_schema.columns
				    WHERE table_schema = ? AND table_name = ? AND column_name = ?
				""";

		Integer count = jdbcTemplate.queryForObject(sql, Integer.class, schema, table, column);
		return count != null && count > 0;
	}

	@GetMapping("/boundaries")
	public ResponseEntity<List<Map<String, Object>>> getWardBoundaries(@RequestParam String nagarNigam,
			@RequestParam(required = false) String wardName) {

		String city = nagarNigam.replace("_nn", "");
		String schema = nagarNigam.equalsIgnoreCase("lucknow_nn") ? "public" : nagarNigam;
		String tableName = city + "_ward_boundary";

		// Lucknow → id is primary key
		String pkCol = (schema.equals("public") && tableName.startsWith("lucknow_")) ? "\"id\"" : "gid";

		String wardCol = "ward_name"; // Always lowercase

		Integer resolvedWardNo = null;

		// Step 1 — resolve ward_no from ward_name
		if (wardName != null && !wardName.trim().isEmpty()) {
			try {
				String resolveSql = "SELECT ward_no FROM " + schema + "." + tableName + " WHERE LOWER(TRIM(" + wardCol
						+ ")) = LOWER(TRIM(?)) " + "AND ward_name IS NOT NULL AND ward_no IS NOT NULL LIMIT 1";

				resolvedWardNo = jdbcTemplate.queryForObject(resolveSql, new Object[] { wardName }, Integer.class);

				System.out.println("🔍 Resolved ward_no = " + resolvedWardNo);

			} catch (Exception e) {
				System.out.println("⚠ ward_no not found for ward_name = " + wardName);
			}
		}

		// Step 2 — main query
		StringBuilder sql = new StringBuilder();
		List<Object> params = new ArrayList<>();

		sql.append("SELECT ").append(pkCol).append(" AS gid, ").append("ward_name AS ward_name, ward_no, ")
				.append("ST_AsGeoJSON(geom) AS geojson ").append("FROM ").append(schema).append(".").append(tableName)
				.append(" WHERE geom IS NOT NULL AND ST_IsValid(geom)")
				// Exclude rows with NULL ward_name or ward_no
				.append(" AND ward_name IS NOT NULL AND ward_no IS NOT NULL");

		// Compare ward_no as TEXT
		if (resolvedWardNo != null) {
			sql.append(" AND ward_no = ?");
			params.add(String.valueOf(resolvedWardNo));
		}

		System.out.println("🏗 Final SQL: " + sql);

		List<Map<String, Object>> result = jdbcTemplate.queryForList(sql.toString(), params.toArray());

		return ResponseEntity.ok(result);
	}

}
