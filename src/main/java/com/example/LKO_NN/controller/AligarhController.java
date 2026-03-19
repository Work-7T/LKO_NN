
package com.example.LKO_NN.controller;

import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.example.LKO_NN.service.LocationService;
import com.example.LKO_NN.security.RequireAuth;


@RestController
@RequestMapping("/Aligarh")
public class AligarhController {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private LocationService locationservice;

	private static final Logger logger = LoggerFactory.getLogger(AligarhController.class);

	@GetMapping("/checkapi")
	public String checkapi() {
		return "War Working !";
	}

	// ---------------------------------------------------------------------------
	// 🟢 Amenities / Location data
	// ---------------------------------------------------------------------------

	//	@CrossOrigin(origins = "*")
	@RequireAuth
	@Cacheable(value = "aligarhLocationData", key = "#type")
	@GetMapping("/getLocationData")
	public Map<String, Object> getLocationData(@RequestParam("type") String type) {
		String normalized = type == null ? null : type.trim().toLowerCase();
		String tableName = getTableNameByType(normalized);
		if (tableName != null) {
			return locationservice.getLocationData("aligarh_nn", tableName);
		} else {
			Map<String, Object> errorResponse = new HashMap<>();
			errorResponse.put("status", false);
			errorResponse.put("message", "Invalid location type requested");
			return errorResponse;
		}
	}

	private String getTableNameByType(String type) {
		switch (type.toLowerCase()) {
		case "bank":
			return "atm_bank";
		case "bus":
			return "bus_stop";
		case "central_gov":
			return "central_gov";
		case "education":
			return "education";
		case "hospital":
			return "hospital";
		case "hotel":
			return "hotel";
		case "landmark":
			return "landmark";
		case "petrol_pump":
			return "petrol_pump";
		case "post_office":
			return "post_office";
		case "religious":
			return "religious";
		case "state_gov":
			return "state_gov";
		case "graveyard":
			return "graveyard";
		default:
			return null;
		}
	}

	// ---------------------------------------------------------------------------
	// 🟢 Park
	// ---------------------------------------------------------------------------
	//	@CrossOrigin(origins = "*")
	@RequireAuth
	@Cacheable(value = "aligarhPark")
	@GetMapping("/getPark_newName")
	public Map<String, Object> getPark_newName() {
		Map<String, Object> map = new HashMap<>();
		try {
			List<Map<String, Object>> state = jdbcTemplate
					.queryForList("SELECT name, ST_AsText(ST_Transform(geom, 4326)) AS geom_point FROM aligarh_nn.park;");
			map.put("status", true);
			map.put("message", state.isEmpty() ? "No Data Found!" : "Data Found!");
			map.put("data", state);
			map.put("total_records", state.size());
		} catch (Exception e) {
			map.put("status", false);
			map.put("message", "Error retrieving data: " + e.getMessage());
		}
		return map;
	}

	// ---------------------------------------------------------------------------
	// 🟢 Road network filters
	// ---------------------------------------------------------------------------

		//@CrossOrigin(origins = "*")
	@RequireAuth
	@Cacheable(value = "aligarhRoadData", key = "#column + '-' + #value")
	@PostMapping("/getData")
	public ResponseEntity<Map<String, Object>> getData(@RequestParam String column, @RequestParam String value) {
		Map<String, Object> response = new HashMap<>();
		try {
			List<String> allowedColumns = Arrays.asList("condition", "category", "material", "ownership", "ward_no",
					"cus","cus_class");
			if (!allowedColumns.contains(column)) {
				response.put("status", false);
				response.put("message", "Invalid column name.");
				response.put("data", new ArrayList<>());
				return ResponseEntity.badRequest().body(response);
			}

			List<Map<String, Object>> roadData;
			if (column.equals("ward_no") || column.equals("material")) {
				String sql = "SELECT *, ST_AsText(geom) AS geom_wkt FROM aligarh_nn.aligarh_road_net " + "WHERE "
						+ column + " = ? OR " + column + " ILIKE ? OR " + column + " ILIKE ? " + "OR " + column
						+ " ILIKE ? OR " + column + " ILIKE ?";
				roadData = jdbcTemplate.queryForList(sql, value, "%/" + value, value + "/%", "%/" + value + "/%",
						value);
			} else {
				String sql = "SELECT *, ST_AsText(geom) AS geom_wkt FROM aligarh_nn.aligarh_road_net WHERE "
						+ column + " = ?";
				roadData = jdbcTemplate.queryForList(sql, value);
			}

			response.put("status", true);
			response.put("message", roadData.isEmpty() ? "Data not available!" : "Data Found!");
			response.put("data", roadData);
			response.put("total_records", roadData.size());
			return ResponseEntity.ok(response);

		} catch (Exception e) {
			response.put("status", false);
			response.put("message", "Error: " + e.getMessage());
			response.put("data", new ArrayList<>());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	//	@CrossOrigin(origins = "*")
	@RequireAuth
	@Cacheable(value = "aligarhDataByZoneAndFilter", key = "#zone_no + '-' + #column + '-' + #value")
	@PostMapping("/getDataByZoneAndFilter")
	public ResponseEntity<Map<String, Object>> getDataByZoneAndFilter(@RequestParam String zone_no,
			@RequestParam String column, @RequestParam String value) {

		Map<String, Object> response = new HashMap<>();

		try {
			List<String> validColumns = Arrays.asList("zone_no", "condition", "category", "material", "ownership",
					"cus","cus_class");

			if (!validColumns.contains(column.toLowerCase())) {
				response.put("status", false);
				response.put("message", "Invalid column name!");
				response.put("data", new ArrayList<>());
				return ResponseEntity.badRequest().body(response);
			}

			List<Map<String, Object>> roadData;

			if (Arrays.asList("condition", "type", "material", "ownership").contains(column.toLowerCase())) {
				// ✅ Smart match for multi-value columns (Java 8 compatible)
				String query = "SELECT *, ST_AsText(geom) AS geom_wkt " + "FROM aligarh_nn.aligarh_road_net "
						+ "WHERE zone_no = ? AND (" + column + " = ? " + "OR " + column + " ILIKE ? " + "OR " + column
						+ " ILIKE ? " + "OR " + column + " ILIKE ? " + "OR " + column + " ILIKE ?)";
				roadData = jdbcTemplate.queryForList(query, zone_no, value, "%/" + value, value + "/%",
						"%/" + value + "/%", value);
			} else {
				// ✅ Simple query for exact match
				String query = "SELECT *, ST_AsText(geom) AS geom_wkt " + "FROM aligarh_nn.aligarh_road_net "
						+ "WHERE zone_no = ? AND " + column + " = ?";
				roadData = jdbcTemplate.queryForList(query, zone_no, value);
			}

			response.put("status", true);
			response.put("message",
					roadData.isEmpty() ? "No data found for the given Zone and Filter!" : "Data found!");
			response.put("data", roadData);
			response.put("total_records", roadData.size());

			return ResponseEntity.ok(response);

		} catch (Exception e) {
			response.put("status", false);
			response.put("message", "Error: " + e.getMessage());
			response.put("data", new ArrayList<>());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	//	@CrossOrigin(origins = "*")
	@RequireAuth
	@Cacheable(
	    value = "aligarhDataByWardAndFilter", 
	    key = "#ward_no + '-' + #column + '-' + #value",
	    unless = "#result == null || #result.body['data'] == null || #result.body['data'].isEmpty()" // don't cache empty
	)
	@PostMapping("/getDataByWardAndFilter")
	public ResponseEntity<Map<String, Object>> getDataByWardAndFilter(
	        @RequestParam String ward_no,
	        @RequestParam String column,
	        @RequestParam String value) {

	    Map<String, Object> response = new HashMap<>();

	    try {
	        List<String> validColumns = Arrays.asList("ward_no", "condition", "material", "ownership", "category", "cus", "cus_class");

	        if (!validColumns.contains(column.toLowerCase())) {
	            response.put("status", false);
	            response.put("message", "Invalid column name!");
	            response.put("data", new ArrayList<>());
	            return ResponseEntity.badRequest().body(response);
	        }

	        List<Map<String, Object>> roadData;

	        if (column.equalsIgnoreCase("ward_no")) {
	            // ✅ Smart match for ward_no field where ward_no can be 'ward21/44/53'
	            String query = "SELECT *, ST_AsText(geom) AS geom_wkt FROM aligarh_nn.aligarh_road_net " +
	                           "WHERE (ward_no = ? OR ward_no ILIKE ? OR ward_no ILIKE ? OR ward_no ILIKE ? OR ward_no ILIKE ?)";
	            roadData = jdbcTemplate.queryForList(query, ward_no, "%/" + ward_no, ward_no + "/%", "%/" + ward_no + "/%", ward_no);
	        } 
	        else if (Arrays.asList("condition", "type", "material", "ownership").contains(column.toLowerCase())) {
	            // ✅ Smart match for multi-value material/condition/type
	            String query = "SELECT *, ST_AsText(geom) AS geom_wkt FROM aligarh_nn.aligarh_road_net " +
	                           "WHERE (ward_no = ? OR ward_no ILIKE ? OR ward_no ILIKE ? OR ward_no ILIKE ? OR ward_no ILIKE ?) " +
	                           "AND (" + column + " = ? OR " + column + " ILIKE ? OR " + column + " ILIKE ? OR " + column + " ILIKE ? OR " + column + " ILIKE ?)";
	            roadData = jdbcTemplate.queryForList(
	                    query, ward_no, "%/" + ward_no, ward_no + "/%", "%/" + ward_no + "/%", ward_no,
	                    value, "%/" + value, value + "/%", "%/" + value + "/%", value
	            );
	        } 
	        else {
	            // ✅ Simple fallback (exact match for both ward_no and column)
	            String query = "SELECT *, ST_AsText(geom) AS geom_wkt FROM aligarh_nn.aligarh_road_net " +
	                           "WHERE ward_no = ? AND " + column + " = ?";
	            roadData = jdbcTemplate.queryForList(query, ward_no, value);
	        }

	        response.put("status", true);
	        response.put("message", roadData.isEmpty() ? "No data found for the given Ward and Filter!" : "Data found!");
	        response.put("data", roadData);
	        response.put("total_records", roadData.size());

	        return ResponseEntity.ok(response);

	    } catch (Exception e) {
	        response.put("status", false);
	        response.put("message", "Error: " + e.getMessage());
	        response.put("data", new ArrayList<>());
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}




	//	@CrossOrigin(origins = "*")
	@RequireAuth
	@Cacheable(value = "aligarhZoneData", key = "#zone_no")
	@GetMapping("/getZoneData")
	public Map<String, Object> getZoneData(@RequestParam String zone_no) {
		Map<String, Object> response = new HashMap<>();
		try {
			String sql = "SELECT " + "COUNT(length_km) AS total_no_of_roads, "
					+ "COALESCE(SUM(length_km), 0) AS length_km, "
					+ "COUNT(CASE WHEN condition = 'Good' THEN 1 END) AS count_green, "
					+ "COUNT(CASE WHEN condition = 'Poor' THEN 1 END) AS count_red, "
					+ "COUNT(CASE WHEN condition = 'Moderate' THEN 1 END) AS count_yellow, "
					+ "COUNT(CASE WHEN condition = 'NA' THEN 1 END) AS count_na, "

					+ "COUNT(CASE WHEN material = 'BOE' THEN 1 END) AS BOE, "
					+ "COUNT(CASE WHEN material = 'CC' THEN 1 END) AS CC, "
					+ "COUNT(CASE WHEN material = 'Interlocking' THEN 1 END) AS Interlocking, "
					+ "COUNT(CASE WHEN material = 'Bitumen' THEN 1 END) AS Bitumen, "
					+ "COUNT(CASE WHEN material = 'Kachcha' THEN 1 END) AS Kachcha, "
					+ "COUNT(CASE WHEN material = 'NA' THEN 1 END) AS count_na, "

					+ "COUNT(CASE WHEN ownership = 'Nagar Nigam' THEN 1 END) AS count_algnn, "
					+ "COUNT(CASE WHEN ownership = 'PWD' THEN 1 END) AS count_pwd, "
					+ "COUNT(CASE WHEN ownership = 'Railway' THEN 1 END) AS count_railway, "
					+ "COUNT(CASE WHEN ownership = 'Private' THEN 1 END) AS count_pvt, "
					+ "COUNT(CASE WHEN ownership = 'Department Roads' THEN 1 END) AS count_Department_Roads, "
					+ "COUNT(CASE WHEN ownership = 'Institutional Roads' THEN 1 END) AS count_Institutional_Roads, "
					+ "COUNT(CASE WHEN ownership = 'NHAI' THEN 1 END) AS count_NHAI, "

					+ "COUNT(CASE WHEN cus_class = 'PWD' THEN 1 END) AS count_cus_pwd, "
					+ "COUNT(CASE WHEN cus_class = 'Nagar Nigam Nidhi' THEN 1 END) AS count_cus_nnn, "
					+ "COUNT(CASE WHEN cus_class = 'SFC' THEN 1 END) AS count_cus_SFC, "
					+ "COUNT(CASE WHEN cus_class = 'ADA' THEN 1 END) AS count_cus_ADA, "
					+ "COUNT(CASE WHEN cus_class = 'NA' THEN 1 END) AS count_cus_na, "
					+ "COUNT(CASE WHEN cus NOT IN('SFC','ADA','PWD','NA','Nagar Nigam Nidhi') THEN 1 END) AS count_cus_others, "

					+ "COUNT(CASE WHEN category = 'Local Street' THEN 1 END) AS count_local_street, "
					+ "COUNT(CASE WHEN category = 'Collector' THEN 1 END) AS count_collector, "
					+ "COUNT(CASE WHEN category = 'NA' THEN 1 END) AS count_expressway, "
					+ "COUNT(CASE WHEN category = 'Arterial' THEN 1 END) AS count_arterial, "
					+ "COUNT(CASE WHEN category = 'Sub Arterial' THEN 1 END) AS count_subarterial "
					+ "FROM aligarh_nn.aligarh_road_net WHERE zone_no = ?";

			Map<String, Object> result = jdbcTemplate.queryForMap(sql, zone_no);

			response.put("status", true);
			response.put("message", "Data Found!");
			response.putAll(result);
		} catch (Exception e) {
			response.put("status", false);
			response.put("message", "Error retrieving data: " + e.getMessage());
		}
		return response;
	}

	// ---------------------------------------------------------------------------
	// 🟢 Summary & boundary data
	// ---------------------------------------------------------------------------

	// ---------------------------------------------------------- getTotalZone
	// -------------------------------------------------------------------------------------

	//	@CrossOrigin(origins = "*")
	@RequireAuth
	@Cacheable(value = "aligarhTotalZone")
	@GetMapping("/getTotalZone")
	public Map<String, Object> getTotalZone() {
		Map<String, Object> response = new HashMap<>();
		try {
			String sql = "SELECT COUNT(DISTINCT zone_no) AS zone_count, COUNT(DISTINCT ward_no) AS ayo_ward, "
					+ "SUM(length_km) AS total_length_km, COUNT(*) AS total_length_count, "
					+ "COUNT(CASE WHEN condition = 'Poor' THEN 1 END) AS condition_count_red, "
					+ "COUNT(CASE WHEN condition = 'Good' THEN 1 END) AS condition_count_green, "
					+ "COUNT(CASE WHEN condition = 'Moderate' THEN 1 END) AS condition_count_yellow, "
					+ "COUNT(CASE WHEN condition = 'NA' THEN 1 END) AS condition_count_na, "
					+ "COUNT(CASE WHEN material = 'NA' THEN 1 END) AS count_NA, "
					+ "COUNT(CASE WHEN material = 'CC' THEN 1 END) AS count_cc, "
					+ "COUNT(CASE WHEN material = 'BOE' THEN 1 END) AS count_boe, "
					+ "COUNT(CASE WHEN material = 'Interlocking' THEN 1 END) AS count_interlocking, "
					+ "COUNT(CASE WHEN material = 'Kachcha' THEN 1 END) AS count_kachcha, "
					+ "COUNT(CASE WHEN material = 'Bitumen' THEN 1 END) AS count_bitumen, "
					+ "COUNT(CASE WHEN ownership = 'Nagar Nigam' THEN 1 END) AS count_algnn, "
					+ "COUNT(CASE WHEN ownership = 'PWD' THEN 1 END) AS count_pwd, "
					+ "COUNT(CASE WHEN ownership = 'Railway' THEN 1 END) AS count_railway, "
					+ "COUNT(CASE WHEN ownership = 'Private' THEN 1 END) AS count_pvt, "
					+ "COUNT(CASE WHEN ownership = 'Department Roads' THEN 1 END) AS count_Department_Roads, "
					+ "COUNT(CASE WHEN ownership = 'Institutional Roads' THEN 1 END) AS count_Institutional_Roads, "
					+ "COUNT(CASE WHEN ownership = 'NHAI' THEN 1 END) AS count_NHAI, "
					+ "COUNT(CASE WHEN cus_class = 'PWD' THEN 1 END) AS count_cus_pwd, "
					+ "COUNT(CASE WHEN cus_class = 'Nagar Nigam Nidhi' THEN 1 END) AS count_cus_nnn, "
					+ "COUNT(CASE WHEN cus_class = 'SFC' THEN 1 END) AS count_cus_SFC, "
					+ "COUNT(CASE WHEN cus_class = 'ADA' THEN 1 END) AS count_cus_ADA, "
					+ "COUNT(CASE WHEN cus_class = 'NA' THEN 1 END) AS count_cus_na, "
					+ "COUNT(CASE WHEN cus NOT IN('SFC','ADA','PWD','NA','Nagar Nigam Nidhi') THEN 1 END) AS count_cus_others, "
					+ "COUNT(CASE WHEN category = 'Local Street' THEN 1 END) AS count_local_street, "
					+ "COUNT(CASE WHEN category = 'Collector' THEN 1 END) AS count_collector, "
					+ "COUNT(CASE WHEN category = 'NA' THEN 1 END) AS count_expressway, "
					+ "COUNT(CASE WHEN category = 'Arterial' THEN 1 END) AS count_arterial, "
					+ "COUNT(CASE WHEN category = 'Sub Arterial' THEN 1 END) AS count_subarterial "
					+ "FROM aligarh_nn.aligarh_road_net WHERE ward_no NOT LIKE '%,%' AND ward_no NOT LIKE '%.%'";
			Map<String, Object> result = jdbcTemplate.queryForMap(sql);
			response.put("status", true);
			response.put("message", "Data Found!");
			response.putAll(result);
		} catch (Exception e) {
			response.put("status", false);
			response.put("message", "Error retrieving data: " + e.getMessage());
			e.printStackTrace();
		}
		return response;
	}

	//	@CrossOrigin(origins = "*")
	@RequireAuth
	@Cacheable(value = "aligarhZoneWardData", key = "#zone_no + '-' + #ward_no")
	@GetMapping("/getZoneWardData")
	public Map<String, Object> getZoneWardData(@RequestParam(required = false) String zone_no,
			@RequestParam(required = true) String ward_no) {

		Map<String, Object> response = new HashMap<>();

		try {
			// Validate ward_no
			if (ward_no == null || ward_no.trim().isEmpty()) {
				response.put("status", false);
				response.put("message", "Parameter 'ward_no' is required and cannot be empty.");
				return response;
			}

			StringBuilder sql = new StringBuilder("SELECT " + "COUNT(length_km) AS total_no_of_roads, "
					+ "COALESCE(SUM(length_km), 0) AS length_km, "
					+ "COUNT(CASE WHEN condition = 'Good' THEN 1 END) AS count_green, "
					+ "COUNT(CASE WHEN condition = 'Poor' THEN 1 END) AS count_red, "
					+ "COUNT(CASE WHEN condition = 'Moderate' THEN 1 END) AS count_yellow, "
					+ "COUNT(CASE WHEN condition = 'NA' THEN 1 END) AS count_na, "

					+ "COUNT(CASE WHEN material = 'BOE' THEN 1 END) AS boe, "
					+ "COUNT(CASE WHEN material = 'CC' THEN 1 END) AS cc, "
					+ "COUNT(CASE WHEN material = 'Interlocking' THEN 1 END) AS interlocking, "
					+ "COUNT(CASE WHEN material = 'Bitumen' THEN 1 END) AS bitumen, "
					+ "COUNT(CASE WHEN material = 'Kachcha' THEN 1 END) AS kachcha, "
					+ "COUNT(CASE WHEN material = 'NA' THEN 1 END) AS count_na, "

					+ "COUNT(CASE WHEN ownership = 'Nagar Nigam' THEN 1 END) AS count_algnn, "
					+ "COUNT(CASE WHEN ownership = 'PWD' THEN 1 END) AS count_pwd, "
					+ "COUNT(CASE WHEN ownership = 'Railway' THEN 1 END) AS count_railway, "
					+ "COUNT(CASE WHEN ownership = 'Private' THEN 1 END) AS count_pvt, "
					+ "COUNT(CASE WHEN ownership = 'Department Roads' THEN 1 END) AS count_Department_Roads, "
					+ "COUNT(CASE WHEN ownership = 'Institutional Roads' THEN 1 END) AS count_Institutional_Roads, "
					+ "COUNT(CASE WHEN ownership = 'NHAI' THEN 1 END) AS count_NHAI, "

					+ "COUNT(CASE WHEN cus_class = 'PWD' THEN 1 END) AS count_cus_pwd, "
					+ "COUNT(CASE WHEN cus_class = 'Nagar Nigam Nidhi' THEN 1 END) AS count_cus_nnn, "
					+ "COUNT(CASE WHEN cus_class = 'SFC' THEN 1 END) AS count_cus_SFC, "
					+ "COUNT(CASE WHEN cus_class = 'ADA' THEN 1 END) AS count_cus_ADA, "
					+ "COUNT(CASE WHEN cus_class = 'NA' THEN 1 END) AS count_cus_na, "
					+ "COUNT(CASE WHEN cus NOT IN('SFC','ADA','PWD','NA','Nagar Nigam Nidhi') THEN 1 END) AS count_cus_others, "

					+ "COUNT(CASE WHEN category = 'Local Street' THEN 1 END) AS count_local_street, "
					+ "COUNT(CASE WHEN category = 'Collector' THEN 1 END) AS count_collector, "
					+ "COUNT(CASE WHEN category = 'NA' THEN 1 END) AS count_expressway, "
					+ "COUNT(CASE WHEN category = 'Arterial' THEN 1 END) AS count_arterial, "
					+ "COUNT(CASE WHEN category = 'Sub Arterial' THEN 1 END) AS count_subarterial "
					+ "FROM aligarh_nn.aligarh_road_net WHERE ward_no = ?");

			Map<String, Object> result;

			if (zone_no != null && !zone_no.trim().equalsIgnoreCase("NA")) {
				sql.append(" AND zone_no = ?");
				result = jdbcTemplate.queryForMap(sql.toString(), ward_no, zone_no);
				result.put("zone_no", zone_no); // Use provided zone_no
			} else {
				result = jdbcTemplate.queryForMap(sql.toString(), ward_no);

				// Automatically fetch zone_no if not provided
				try {
					String zoneQuery = "SELECT DISTINCT zone_no FROM aligarh_nn.aligarh_road_net "
							+ "WHERE ward_no = ? AND zone_no IS NOT NULL LIMIT 1";
					String autoZone = jdbcTemplate.queryForObject(zoneQuery, new Object[] { ward_no }, String.class);
					result.put("zone_no", autoZone != null ? autoZone : "NA");
				} catch (Exception ex) {
					result.put("zone_no", "NA");
				}
			}

			response.put("status", true);
			response.put("message", "Data Found!");
			response.putAll(result);

		} catch (Exception e) {
			response.put("status", false);
			response.put("message", "Error: " + e.getMessage());
		}

		return response;
	}

	// ---------------------------------------------------------- getWards
	// -------------------------------------------------------------------------------------

	//	@CrossOrigin(origins = "*")
	@RequireAuth
	@Cacheable(value = "aligarhWards")
	@GetMapping("/getWards")
	public Map<String, Object> getWards() {
		Map<String, Object> map = new HashMap<>();
		List<Map<String, Object>> ward_list;
		try {
			String sql = "SELECT DISTINCT ward_no FROM aligarh_nn.aligarh_road_net ORDER BY ward_no ASC";
			ward_list = jdbcTemplate.queryForList(sql);
			if (ward_list == null || ward_list.isEmpty()) {
				map.put("status", true);
				map.put("message", "No wards found!");
				map.put("data", ward_list);
			} else {
				map.put("status", true);
				map.put("message", "Wards found!");
				map.put("data", ward_list);
			}
		} catch (Exception e) {
			map.put("status", false);
			map.put("message", "Error occurred: " + e.getLocalizedMessage());
			e.printStackTrace();
		}
		return map;
	}

	// ---------------------------------------------------------- getZones
	// -------------------------------------------------------------------------------------

	//	@CrossOrigin(origins = "*")
	@RequireAuth
	@Cacheable(value = "aligarhZones")
	@GetMapping("/getZones")
	public Map<String, Object> getZones() {
		Map<String, Object> response = new HashMap<>();
		List<Map<String, Object>> zones;
		try {
			String sql = "SELECT DISTINCT zone_no FROM aligarh_nn.aligarh_road_net ORDER BY zone_no ASC";
			zones = jdbcTemplate.queryForList(sql);
			if (zones.isEmpty()) {
				response.put("status", false);
				response.put("message", "No zones found.");
				response.put("data", zones);
			} else {
				response.put("status", true);
				response.put("message", "Zones found.");
				response.put("data", zones);
			}
		} catch (Exception e) {
			response.put("status", false);
			response.put("message", "Error occurred: " + e.getLocalizedMessage());
			e.printStackTrace();
		}
		return response;
	}

	//	@CrossOrigin(origins = "*")
	@RequireAuth
	@Cacheable(value = "aligarhWardsForZone", key = "#zone_no")
	@GetMapping("/getWardsForZone")
	public Map<String, Object> getWardsForZone(@RequestParam String zone_no) {
		Map<String, Object> map = new HashMap<>();
		List<Map<String, Object>> ward_list;
		try {
			String sql = "SELECT DISTINCT ward_no FROM aligarh_nn.aligarh_road_net WHERE zone_no = ?";
			ward_list = jdbcTemplate.queryForList(sql, zone_no);
			if (ward_list == null || ward_list.isEmpty()) {
				map.put("status", true);
				map.put("message", "No wards found for this zone!");
				map.put("data", ward_list);
			} else {
				map.put("status", true);
				map.put("message", "Wards found!");
				map.put("data", ward_list);
			}
		} catch (Exception e) {
			map.put("status", false);
			map.put("message", "Error occurred: " + e.getLocalizedMessage());
			e.printStackTrace();
		}
		return map;
	}

	//	@CrossOrigin(origins = "*")
	@RequireAuth
	@Cacheable(value = "aligarhZoneBoundary", key = "#zone_no")
	@GetMapping("/getZoneBoundary")
	public ResponseEntity<Map<String, Object>> getZoneBoundary(@RequestParam String zone_no) {
		Map<String, Object> response = new HashMap<>();
		try {
			String sql = "SELECT ST_AsGeoJSON(geom) AS geometry FROM aligarh_nn.aligarh_zone_boundary WHERE zone_no = ?";
			Map<String, Object> result = jdbcTemplate.queryForMap(sql, zone_no);
			response.put("status", true);
			response.put("message", "Boundary found!");
			response.put("geometry", result.get("geometry"));
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			response.put("status", false);
			response.put("message", "Error retrieving boundary: " + e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	//	@CrossOrigin(origins = "*")
	@RequireAuth
	@Cacheable(value = "aligarhWardBoundary", key = "#ward_no")
	@GetMapping("/getWardBoundary")
	public ResponseEntity<Map<String, Object>> getWardBoundary(@RequestParam String ward_no) {
		Map<String, Object> response = new HashMap<>();
		try {
			String sql = "SELECT ST_AsGeoJSON(geom) AS geometry FROM aligarh_nn.aligarh_ward_boundary WHERE ward_no = ?";
			Map<String, Object> result = jdbcTemplate.queryForMap(sql, ward_no);
			response.put("status", true);
			response.put("message", "Boundary found!");
			response.put("geometry", result.get("geometry"));
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			response.put("status", false);
			response.put("message", "Error retrieving boundary: " + e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

//	//	@CrossOrigin(origins = "*")
	@RequireAuth
//	@RequireAuth
	@Cacheable(value = "aligarhAllTypeName", key = "'allTypeName'")
	@PostMapping("/getAlltypeName")
	public Map<String, Object> getAlltypeName() {
		Map<String, Object> map = new HashMap<>();
		List<Map<String, Object>> surveyNumList;
		try {
			// Fetch all records without filtering by priority
			surveyNumList = jdbcTemplate
					.queryForList("SELECT *, ST_AsText(geom) AS geom_wkt FROM aligarh_nn.aligarh_road_net");

			if (surveyNumList == null || surveyNumList.isEmpty()) {
				map.put("status", true);
				map.put("message", "Data not available!");
				map.put("data", surveyNumList);
				map.put("total_records", 0);
			} else {
				map.put("status", true);
				map.put("message", "Data Found!");
				map.put("data", surveyNumList);
				map.put("total_records", surveyNumList.size());
			}
		} catch (Exception e) {
			map.put("status", false);
			map.put("message", e.getLocalizedMessage());
		}
		return map;
	}

}
