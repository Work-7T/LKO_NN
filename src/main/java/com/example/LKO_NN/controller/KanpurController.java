package com.example.LKO_NN.controller;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import javax.transaction.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.LKO_NN.dto.RoadDTO;
import com.example.LKO_NN.model.KnnModel;
import com.example.LKO_NN.repository.RoadRepository;
import com.example.LKO_NN.service.LocationService;
import com.example.LKO_NN.service.RoadService;

import java.util.stream.Collectors;
import com.example.LKO_NN.security.RequireAuth;

@RestController
@RequestMapping("/Kanpur")
public class KanpurController {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private DataSource dataSource;

	@Autowired
	private LocationService locationservice;

	private static final Logger logger = LoggerFactory.getLogger(KanpurController.class);

	@GetMapping("/checkapi")
	public String checkapi() {
		return "War Working !";
	}

	@Autowired
	private RoadRepository roadRepository;

	@Autowired
	private RoadService roadService;
	// :arrows_counterclockwise: POST API to confirm road selection

	@RequireAuth
	@PostMapping("/confirmSelection")
	public ResponseEntity<Map<String, Object>> confirmSelection(@RequestBody Map<String, String> payload) {
		String roadId = payload.get("roadId");
		System.out.println("Received roadId: " + roadId); // ✅ debug

		if (roadId == null || roadId.trim().isEmpty()) {
			return ResponseEntity.badRequest().body(Map.of("error", "roadId is missing or blank"));
		}

		try {
			Map<String, Object> result = roadService.confirmRoadSelection(roadId);
			return ResponseEntity.ok(result);
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
		} catch (Exception e) {
			e.printStackTrace(); // ✅ important for debugging
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(Map.of("error", "Internal Server Error"));
		}
	}

	@RequireAuth
	@GetMapping("/confirmed-roads")
	public ResponseEntity<List<RoadDTO>> getConfirmedRoads() {
		List<KnnModel> confirmed = roadRepository.findByIsConfirmedTrueOrderByConfirmedAtDesc();

		List<RoadDTO> response = confirmed.stream()
				.map(road -> new RoadDTO(road.getGisId(), road.getRoadId(), road.getZoneNo(), road.getZoneName(),
						road.getWardNo(), road.getWardName(), road.getOwnership(), road.getCategory(),
						road.getRoadName(), road.getRowMeter(), road.getCarriageW(), road.getCarriageM(),
						road.getCondition(), road.getYearOfCo(), road.getCus(), road.getEducationa(),
						road.getHospital(), road.getBankAtm(), road.getConfirmedAt(),
						road.getGeom() != null ? road.getGeom().toText() : null))
				.collect(Collectors.toList());

		return ResponseEntity.ok(response);
	}

	// -------------------------------------------------Kanpur
	// road-----------------------------------------------------------------------------------------------------------------//
	@RequireAuth
	@PostMapping("/getData_kanpur")
	public ResponseEntity<Map<String, Object>> getData_Kanpur(@RequestParam String column, @RequestParam String value) {

		Map<String, Object> response = new HashMap<>();

		try {
			List<String> allowedColumns = Arrays.asList("condition", "material", "ownership", "zone_no", "category",
					"ward_no", "cus", "cus_class");

			if (!allowedColumns.contains(column)) {
				response.put("status", false);
				response.put("message", "Invalid column name.");
				response.put("data", new ArrayList<>());
				return ResponseEntity.badRequest().body(response);
			}

			List<Map<String, Object>> roadData;

			if (column.equals("ward_no") || column.equals("material")) {
				// Multi-value match logic
				String sql = "SELECT *, ST_AsText(geom) AS geom_wkt " + "FROM kanpur_nn.kanpur_road_net " + "WHERE "
						+ column + " = ? " + "OR " + column + " ILIKE ? " + "OR " + column + " ILIKE ? " + "OR "
						+ column + " ILIKE ? " + "OR " + column + " ILIKE ?";

				roadData = jdbcTemplate.queryForList(sql, value, "%/" + value, value + "/%", "%/" + value + "/%",
						value);

			} else {
				String sql = "SELECT *, ST_AsText(geom) AS geom_wkt FROM kanpur_nn.kanpur_road_net WHERE " + column
						+ " = ?";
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

	@RequireAuth
	@PostMapping("/getDataByZoneAndFilter_kanpur")
	public ResponseEntity<Map<String, Object>> getDataByZoneAndFilter_kanpur(@RequestParam String zone_no,
			@RequestParam String column, @RequestParam String value) {

		Map<String, Object> response = new HashMap<>();

		try {
			List<String> validColumns = Arrays.asList("zone_no", "condition", "material", "ownership", "category",
					"cus", "cus_class");

			if (!validColumns.contains(column.toLowerCase())) {
				response.put("status", false);
				response.put("message", "Invalid column name!");
				response.put("data", new ArrayList<>());
				return ResponseEntity.badRequest().body(response);
			}

			List<Map<String, Object>> roadData;

			if (Arrays.asList("condition", "type", "material", "ownership").contains(column)) {
				// ✅ Smart match for multi-value columns (Java 8 compatible)
				String query = "SELECT *, ST_AsText(geom) AS geom_wkt " + "FROM kanpur_nn.kanpur_road_net "
						+ "WHERE zone_no = ? " + "AND (" + column + " = ? " + "OR " + column + " ILIKE ? " + "OR "
						+ column + " ILIKE ? " + "OR " + column + " ILIKE ? " + "OR " + column + " ILIKE ?" + ")";

				roadData = jdbcTemplate.queryForList(query, zone_no, value, "%/" + value, value + "/%",
						"%/" + value + "/%", value);
			} else {
				// ✅ Simple query for exact match
				String query = "SELECT *, ST_AsText(geom) AS geom_wkt FROM kanpur_nn.kanpur_road_net WHERE zone_no = ? AND "
						+ column + " = ?";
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

	@RequireAuth
	@PostMapping("/getDataByWardAndFilter_kanpur")
	public ResponseEntity<Map<String, Object>> getDataByWardAndFilter_Kanpur(@RequestParam String ward_no,
			@RequestParam String column, @RequestParam String value) {

		Map<String, Object> response = new HashMap<>();

		try {
			List<String> validColumns = Arrays.asList("ward_no", "condition", "material", "ownership", "category",
					"cus", "cus_class");

			if (!validColumns.contains(column.toLowerCase())) {
				response.put("status", false);
				response.put("message", "Invalid column name!");
				response.put("data", new ArrayList<>());
				return ResponseEntity.badRequest().body(response);
			}

			List<Map<String, Object>> roadData;

			if (column.equalsIgnoreCase("ward_no")) {
				// ✅ Smart match for ward_no field where ward_no can be 'ward21/44/53'
				String query = "SELECT *, ST_AsText(geom) AS geom_wkt " + "FROM kanpur_nn.kanpur_road_net " + "WHERE ( "
						+ "ward_no = ? " + "OR ward_no ILIKE ? " + "OR ward_no ILIKE ? " + "OR ward_no ILIKE ? "
						+ "OR ward_no ILIKE ? " + ")";

				roadData = jdbcTemplate.queryForList(query, ward_no, "%/" + ward_no, ward_no + "/%",
						"%/" + ward_no + "/%", ward_no);
			} else if (Arrays.asList("condition", "material", "ownership").contains(column.toLowerCase())) {
				// ✅ Smart match for multi-value material/condition/type
				String query = "SELECT *, ST_AsText(geom) AS geom_wkt " + "FROM kanpur_nn.kanpur_road_net " + "WHERE ( "
						+ "ward_no = ? " + "OR ward_no ILIKE ? " + "OR ward_no ILIKE ? " + "OR ward_no ILIKE ? "
						+ "OR ward_no ILIKE ? " + ") " + "AND ( " + column + " = ? " + "OR " + column + " ILIKE ? "
						+ "OR " + column + " ILIKE ? " + "OR " + column + " ILIKE ? " + "OR " + column + " ILIKE ? "
						+ ")";

				roadData = jdbcTemplate.queryForList(query, ward_no, "%/" + ward_no, ward_no + "/%",
						"%/" + ward_no + "/%", ward_no, value, "%/" + value, value + "/%", "%/" + value + "/%", value);
			} else {
				// ✅ Simple fallback (exact match for both ward_no and column)
				String query = "SELECT *, ST_AsText(geom) AS geom_wkt FROM kanpur_nn.kanpur_road_net WHERE ward_no = ? AND "
						+ column + " = ?";
				roadData = jdbcTemplate.queryForList(query, ward_no, value);
			}

			response.put("status", true);
			response.put("message",
					roadData.isEmpty() ? "No data found for the given Ward and Filter!" : "Data found!");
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

//------------------------ameneties------------------------------//

	@RequireAuth
	@GetMapping("/getPark_newName")
	public Map<String, Object> getPark_newName() {
		Map<String, Object> map = new HashMap<>();
		try {
			List<Map<String, Object>> state = jdbcTemplate.queryForList(
					"SELECT name, ST_AsText(ST_Transform(geom, 4326)) AS geom_point FROM kanpur_nn.park;");

			if (state == null || state.isEmpty()) {
				map.put("status", false);
				map.put("message", "No Data Found!");
				map.put("data", new ArrayList<>()); // Empty array to match expected format
				map.put("total_records", 0);
			} else {
				map.put("status", true);
				map.put("message", "Data Found!");
				map.put("data", state);
				map.put("total_records", state.size());
			}
		} catch (Exception e) {
			map.put("status", false);
			map.put("message", "Error retrieving data: " + e.getMessage());
			map.put("data", new ArrayList<>());
			map.put("total_records", 0);
		}
		return map;
	}

//    @Cacheable(value = "Kanpurlocation", key = "#type")
	@GetMapping("/getLocationData")
	public Map<String, Object> getLocationData(@RequestParam("type") String type) {
		String tableName = getTableNameByType(type);
		if (tableName != null) {
			return locationservice.getLocationData("kanpur_nn", tableName);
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
		case "graveyard":
			return "graveyard";
		case "hospital":
			return "hospital";
		case "hotel":
			return "hotel";
		case "petrol":
			return "petrol_pump";
		case "post_office":
			return "post_office";
		case "religious":
			return "religious";
		case "stadium":
			return "stadium";
		case "state_gov":
			return "state_gov";
		case "car_charging":
			return "car_charging";
		default:
			return null;
		}
	}

	@RequireAuth
	@PostMapping("/getAlltypeName")
	public Map<String, Object> getAlltypeName() {
		Map<String, Object> map = new HashMap<>();
		List<Map<String, Object>> surveyNumList;
		try {
			// Fetch all records without filtering by priority
			surveyNumList = jdbcTemplate
					.queryForList("Select *,ST_AsText(geom) AS geom_wkt FROM  kanpur_nn.kanpur_road_net "
//            "SELECT t1.*, t2.*, ST_AsText(t1.geom) AS geom_wkt FROM zone4_road_query1 t1 " +
//            "INNER JOIN zonenew t2 ON t1.gis_road_i = t2.gis_road_i"
					);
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

	// ---------------------------------------------------- get all Summary data for
	// ------------------------------------------------------------------

	@RequireAuth
	@GetMapping("/getTotalZone")
	public Map<String, Object> getTotalZone() {
		Map<String, Object> response = new HashMap<>();
		try {
			String sql = "SELECT " + " COUNT(DISTINCT zone_no) AS zone_count, "
					+ " COUNT(DISTINCT ward_no) AS ayo_ward, " + " SUM(length_km) AS total_length_km, "
					// + "COALESCE(SUM(length_km), 0)::double precision AS total_length_km, "

					+ " COUNT(*) AS total_length_count, "

					+ " COUNT(CASE WHEN condition = 'Poor' THEN 1 END) AS condition_count_red, "
					+ " COUNT(CASE WHEN condition = 'Good' THEN 1 END) AS condition_count_green, "
					+ " COUNT(CASE WHEN condition = 'Moderate' THEN 1 END) AS condition_count_yellow, "
					+ "   COUNT(CASE WHEN condition = 'NA' THEN 1 END) AS condition_count_NA, "

					+ " COUNT(CASE WHEN material = 'BOE' THEN 1 END) AS count_BOE, "
					+ " COUNT(CASE WHEN material = 'CC' THEN 1 END) AS count_CC, "
					+ " COUNT(CASE WHEN material = 'Interlocking' THEN 1 END) AS count_Interlocking, "
					+ " COUNT(CASE WHEN material = 'Kachcha' THEN 1 END) AS count_Kachcha, "
					+ " COUNT(CASE WHEN material = 'Bitumen' THEN 1 END) AS count_Bitumen, "
					+ "   COUNT(CASE WHEN material = 'NA' THEN 1 END) AS count_material_NA, "

					+ " COUNT(CASE WHEN ownership = 'KNN' THEN 1 END) AS count_knn, "
					+ " COUNT(CASE WHEN ownership = 'PWD' THEN 1 END) AS count_PWD, "
					+ " COUNT(CASE WHEN ownership = 'Railway' THEN 1 END) AS count_Railway, "
					+ " COUNT(CASE WHEN ownership = 'Private Roads' THEN 1 END) AS count_PVT, "
					+ " COUNT(CASE WHEN ownership = 'NHAI' THEN 1 END) AS count_NHAI, "
					+ " COUNT(CASE WHEN ownership = 'Development Authority' THEN 1 END) AS count_kda, "
					+ " COUNT(CASE WHEN ownership = 'Defence' THEN 1 END) AS count_defence, "
					+ " COUNT(CASE WHEN ownership = 'Others' THEN 1 END) AS count_others, "
					+ " COUNT(CASE WHEN ownership = 'Department Roads' THEN 1 END) AS count_department, "
					+ " COUNT(CASE WHEN ownership = 'Institutional Road' THEN 1 END) AS count_institutional, "

					+ " COUNT(CASE WHEN cus_class = '14th Finance' THEN 1 END) AS count_finance14th, "
					+ " COUNT(CASE WHEN cus_class = '15th Finance' THEN 1 END) AS count_finance15th, "
					+ " COUNT(CASE WHEN cus_class = 'Nagar Nigam Nidhi' THEN 1 END) AS count_NNN, "
					+ " COUNT(CASE WHEN cus_class = 'NA' THEN 1 END) AS count_NA, "
					+ " COUNT(CASE WHEN cus_class = 'PWD' THEN 1 END) AS count_PWD, "
					+ " COUNT(CASE WHEN cus_class = 'Others' THEN 1 END) AS count_cus_class_others, "

					+ " COUNT(CASE WHEN category = 'Local Street' THEN 1 END) AS count_local_street, "
					+ " COUNT(CASE WHEN category = 'Collector' THEN 1 END) AS count_collector, "
					+ " COUNT(CASE WHEN category = 'Expressway' THEN 1 END) AS count_expressway, "
					+ " COUNT(CASE WHEN category = 'Arterial' THEN 1 END) AS count_arterial, "
					+ " COUNT(CASE WHEN category = 'Subarterial' THEN 1 END) AS count_subarterial "
					+ "FROM kanpur_nn.kanpur_road_net";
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
	/*-------------------------------------------------------  summary zone wise data fetching  -----------------------------------------------------------------------------------------*/

	@RequireAuth
	@GetMapping("/getZoneData")
	public Map<String, Object> getZoneData(@RequestParam String zone_no) {
		Map<String, Object> response = new HashMap<>();
		try {
			String sql = "SELECT " + "   COUNT(length_km) AS total_no_of_roads, "
					+ "   COALESCE(SUM(length_km), 0) AS length_km, "
					+ "   COUNT(CASE WHEN condition = 'Good' THEN 1 END) AS count_green, "
					+ "   COUNT(CASE WHEN condition = 'Poor' THEN 1 END) AS count_red, "
					+ "   COUNT(CASE WHEN condition = 'Moderate' THEN 1 END) AS count_yellow, "
					+ "   COUNT(CASE WHEN condition = 'NA' THEN 1 END) AS condition_count_NA, "
					+ "   COUNT(CASE WHEN material = 'BOE' THEN 1 END) AS BOE, "
					+ "   COUNT(CASE WHEN material = 'CC' THEN 1 END) AS CC, "
					+ "   COUNT(CASE WHEN material = 'Interlocking' THEN 1 END) AS Interlocking, "
					+ "   COUNT(CASE WHEN material = 'Bitumen' THEN 1 END) AS Bitumen, "
					+ "   COUNT(CASE WHEN material = 'Kachcha' THEN 1 END) AS Kachcha, "
					+ "   COUNT(CASE WHEN material = 'NA' THEN 1 END) AS count_material_NA, "
					+ "   COUNT(CASE WHEN ownership = 'NHAI' THEN 1 END) AS NHAI, "
					+ "   COUNT(CASE WHEN ownership = 'KNN' THEN 1 END) AS KNN, "
					+ "   COUNT(CASE WHEN ownership = 'PWD' THEN 1 END) AS PWD, "
					+ "   COUNT(CASE WHEN ownership = 'Private Roads' THEN 1 END) AS PVT, "
					+ "   COUNT(CASE WHEN ownership = 'Development Authority' THEN 1 END) AS kda, "
					+ "   COUNT(CASE WHEN ownership = 'Railway' THEN 1 END) AS railway, "
					+ "   COUNT(CASE WHEN ownership = 'Defence' THEN 1 END) AS defence, "
					+ "   COUNT(CASE WHEN ownership = 'Others' THEN 1 END) AS others, "
					+ "   COUNT(CASE WHEN ownership = 'Department Roads' THEN 1 END) AS department, "
					+ " COUNT(CASE WHEN ownership = 'Institutional Road' THEN 1 END) AS count_institutional, "

					+ " COUNT(CASE WHEN cus_class = '14th Finance' THEN 1 END) AS count_finance14th, "
					+ " COUNT(CASE WHEN cus_class = '15th Finance' THEN 1 END) AS count_finance15th, "
					+ " COUNT(CASE WHEN cus_class = 'Nagar Nigam Nidhi' THEN 1 END) AS count_NNN, "
					+ " COUNT(CASE WHEN cus_class = 'NA' THEN 1 END) AS count_NA, "
					+ " COUNT(CASE WHEN cus_class = 'PWD' THEN 1 END) AS count_PWD, "
					+ " COUNT(CASE WHEN cus_class = 'Others' THEN 1 END) AS count_cus_class_others, "

					+ " COUNT(CASE WHEN category = 'Local Street' THEN 1 END) AS count_local_street, "
					+ " COUNT(CASE WHEN category = 'Collector' THEN 1 END) AS count_collector, "
					+ " COUNT(CASE WHEN category = 'Expressway' THEN 1 END) AS count_expressway, "
					+ " COUNT(CASE WHEN category = 'Arterial' THEN 1 END) AS count_arterial, "
					+ " COUNT(CASE WHEN category = 'Subarterial' THEN 1 END) AS count_subarterial "
					+ "FROM kanpur_nn.kanpur_road_net " + "WHERE zone_no = ?";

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

	/*------------------------------------------------------------------Showing All Ward Data value  ----------------------------------------------------------------------------------*/

	@RequireAuth
	@GetMapping("/getZoneWardData")
	public Map<String, Object> getZoneWardData(@RequestParam String zone_no, @RequestParam String ward_no) {
		Map<String, Object> response = new HashMap<>();
		try {
			String sql = "SELECT " + "   COUNT(length_km) AS total_no_of_roads, "
					+ "   COALESCE(SUM(length_km), 0) AS length_km, "
					+ "   COUNT(CASE WHEN condition = 'Good' THEN 1 END) AS count_green, "
					+ "   COUNT(CASE WHEN condition = 'Poor' THEN 1 END) AS count_red, "
					+ "   COUNT(CASE WHEN condition = 'Moderate' THEN 1 END) AS count_yellow, "
					+ "   COUNT(CASE WHEN condition = 'NA' THEN 1 END) AS condition_count_NA, "
					+ "   COUNT(CASE WHEN material = 'BOE' THEN 1 END) AS BOE, "
					+ "   COUNT(CASE WHEN material = 'CC' THEN 1 END) AS CC, "
					+ "   COUNT(CASE WHEN material = 'Interlocking' THEN 1 END) AS Interlocking, "
					+ "   COUNT(CASE WHEN material = 'Bitumen' THEN 1 END) AS Bitumen, "
					+ "   COUNT(CASE WHEN material = 'Kachcha' THEN 1 END) AS Kachcha, "
					+ "   COUNT(CASE WHEN ownership = 'NHAI' THEN 1 END) AS NHAI, "
					+ "   COUNT(CASE WHEN ownership = 'KNN' THEN 1 END) AS KNN, "
					+ "   COUNT(CASE WHEN ownership = 'PWD' THEN 1 END) AS PWD, "
					+ "   COUNT(CASE WHEN ownership = 'Private Roads' THEN 1 END) AS PVT, "
					+ "   COUNT(CASE WHEN ownership = 'Development Authority' THEN 1 END) AS kda, "
					+ "   COUNT(CASE WHEN ownership = 'Railway' THEN 1 END) AS railway, "
					+ "   COUNT(CASE WHEN ownership = 'Defence' THEN 1 END) AS defence, "
					+ "   COUNT(CASE WHEN ownership = 'Others' THEN 1 END) AS others, "
					+ "   COUNT(CASE WHEN ownership = 'Department Roads' THEN 1 END) AS department, "
					+ " COUNT(CASE WHEN ownership = 'Institutional Road' THEN 1 END) AS count_institutional, "

					+ " COUNT(CASE WHEN cus_class = '14th Finance' THEN 1 END) AS count_finance14th, "
					+ " COUNT(CASE WHEN cus_class = '15th Finance' THEN 1 END) AS count_finance15th, "
					+ " COUNT(CASE WHEN cus_class = 'Nagar Nigam Nidhi' THEN 1 END) AS count_NNN, "
					+ " COUNT(CASE WHEN cus_class = 'NA' THEN 1 END) AS count_NA, "
					+ " COUNT(CASE WHEN cus_class = 'PWD' THEN 1 END) AS count_PWD, "
					+ " COUNT(CASE WHEN cus_class = 'Others' THEN 1 END) AS count_cus_class_others, "

					+ " COUNT(CASE WHEN category = 'Local Street' THEN 1 END) AS count_local_street, "
					+ " COUNT(CASE WHEN category = 'Collector' THEN 1 END) AS count_collector, "
					+ " COUNT(CASE WHEN category = 'Expressway' THEN 1 END) AS count_expressway, "
					+ " COUNT(CASE WHEN category = 'Arterial' THEN 1 END) AS count_arterial, "
					+ " COUNT(CASE WHEN category = 'Subarterial' THEN 1 END) AS count_subarterial1 "
					+ "FROM kanpur_nn.kanpur_road_net " + "WHERE zone_no = ? AND ward_no = ?";

			Map<String, Object> result = jdbcTemplate.queryForMap(sql, zone_no, ward_no);

			response.put("status", true);
			response.put("message", "Data Found!");
			response.putAll(result);
		} catch (Exception e) {
			response.put("status", false);
			response.put("message", "Error retrieving data: " + e.getMessage());
		}
		return response;
	}

	/*------------------------------------------------------------------- filter table data basis of ward no ,type ,material----------------------------- ------------------------------*/

	@GetMapping("/getWardsForZone")
	public Map<String, Object> getWardsForZone(@RequestParam String zone_no) {
		Map<String, Object> map = new HashMap<>();
		List<Map<String, Object>> ward_list;
		try {
			// Query to fetch wards based on zone_no
			String sql = "SELECT DISTINCT ward_no FROM kanpur_nn.kanpur_road_net WHERE zone_no = ?";
			// Execute the query
			ward_list = jdbcTemplate.queryForList(sql, zone_no);
			// Check if the wards list is empty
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
			// Log the exception and return error message
			map.put("status", false);
			map.put("message", "Error occurred: " + e.getLocalizedMessage());
			e.printStackTrace();
		}
		return map;
	}

	@RequireAuth
	@GetMapping("/getZones")
	public Map<String, Object> getZones() {
		Map<String, Object> response = new HashMap<>();
		List<Map<String, Object>> zones;
		try {
			// Query to fetch all zones
			String sql = "SELECT DISTINCT zone_no, zone_name FROM kanpur_nn.kanpur_road_net ORDER BY zone_no ASC";
			// table stores zone
			// data
			zones = jdbcTemplate.queryForList(sql);
			if (zones.isEmpty()) {
				response.put("status", false);
				response.put("message", "No zones found.");
				response.put("data", zones); // Return the non-empty list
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

	@RequireAuth
	@Cacheable(value = "kanpurZones")
	@GetMapping("/getZonesFillter")
	public Map<String, Object> getZones1() {
		Map<String, Object> response = new HashMap<>();
		List<Map<String, Object>> zones;
		try {
			String sql = "SELECT DISTINCT zone_no FROM kanpur_nn.kanpur_road_net ORDER BY zone_no ASC";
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

	// ----------------------------------------------------------
	// ZoneBoundary--------------------------------------------------------------------------------------------------------

	@RequireAuth
	@GetMapping("/getZoneBoundary")
	public ResponseEntity<Map<String, Object>> getZoneBoundary(@RequestParam String zone_no) {
		Map<String, Object> response = new HashMap<>();
		try {
			String sql = "SELECT ST_AsGeoJSON(geom) AS geometry FROM kanpur_nn.kanpur_zone_boundary WHERE zone_no = ?";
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

	// ----------------------------------------------------------- Ward Boundary
	// -------------------------------------------------------------------------------------------------------------

	@RequireAuth
	@GetMapping("/getWardBoundary")
	public ResponseEntity<Map<String, Object>> getWardBoundary(@RequestParam String ward_no) {
		Map<String, Object> response = new HashMap<>();
		try {
			String sql = "SELECT ST_AsGeoJSON(geom) AS geometry FROM kanpur_nn.kanpur_ward_boundary WHERE ward_no = ?";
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

	// -----------------------------------------------------------------update form
	// submit button
	// --------------------------------------------------------------------------

	@RequireAuth
	@PostMapping("/update-roads")
	public ResponseEntity<String> updateWithFullArchiveOnFirst(@RequestBody Map<String, String> updatedFields) {
		String roadId = updatedFields.get("road_id");
		if (roadId == null)
			return ResponseEntity.badRequest().body("Missing road_id");

		try (Connection conn = dataSource.getConnection()) {
			conn.setAutoCommit(false);

			// 1. Archive full table if archive is empty
			String checkArchive = "SELECT COUNT(*) FROM kanpur_nn.kanpur_road_net_archive";
			try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(checkArchive)) {
				rs.next();
				int count = rs.getInt(1);
				if (count == 0) {
					String copySql = "INSERT INTO kanpur_nn.kanpur_road_net_archive SELECT * FROM kanpur_nn.kanpur_road_net";
					stmt.executeUpdate(copySql);
				}
			}

			// 2. Fetch original row for comparison
			String fetchSql = "SELECT * FROM kanpur_nn.kanpur_road_net WHERE road_id = ?";
			Map<String, String> original = new HashMap<>();

			try (PreparedStatement fetchStmt = conn.prepareStatement(fetchSql)) {
				fetchStmt.setString(1, roadId);
				try (ResultSet rs = fetchStmt.executeQuery()) {
					if (!rs.next()) {
						return ResponseEntity.badRequest().body("Road ID not found");
					}

					ResultSetMetaData meta = rs.getMetaData();
					for (int i = 1; i <= meta.getColumnCount(); i++) {
						String col = meta.getColumnName(i);
						original.put(col, rs.getString(i));
					}
				}
			}

			// 3. Detect changes
			boolean changed = false;
			for (Map.Entry<String, String> entry : updatedFields.entrySet()) {
				String key = entry.getKey();
				if (!key.equals("remark")) {
					String newValue = entry.getValue() != null ? entry.getValue().trim() : "";
					String oldValue = original.getOrDefault(key, "").trim();
					if (!newValue.equals(oldValue)) {
						changed = true;
						break;
					}
				}
			}

			if (!changed) {
				conn.rollback();
				return ResponseEntity.ok("No changes detected. Nothing was updated.");
			}

			// 4. Update main table
			String updateSql = """
					    UPDATE kanpur_nn.kanpur_road_net SET
					      zone_name = ?, ward_name = ?, ownership = ?, road_name = ?,
					      row_meter = ?, material = ?, length_met = ?, type = ?,
					      condition = ?, category = ?, year_of_co = ?, cus_class = ?,remark = ?
					    WHERE road_id = ?
					""";

			try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
				updateStmt.setString(1, updatedFields.get("zone_name"));
				updateStmt.setString(2, updatedFields.get("ward_name"));
				updateStmt.setString(3, updatedFields.get("ownership"));
				updateStmt.setString(4, updatedFields.get("road_name"));
				updateStmt.setDouble(5, Double.parseDouble(updatedFields.get("row_meter")));
				updateStmt.setString(6, updatedFields.get("material"));
				updateStmt.setDouble(7, Double.parseDouble(updatedFields.get("length_met")));
				updateStmt.setString(9, updatedFields.get("condition"));
				updateStmt.setString(10, updatedFields.get("category"));
				updateStmt.setInt(11, Integer.parseInt(updatedFields.get("yoc")));
				updateStmt.setString(12, updatedFields.get("cus_class"));
				updateStmt.setString(13, updatedFields.getOrDefault("remark", "No remark"));
				updateStmt.setString(14, roadId);

				updateStmt.executeUpdate();
			}

			conn.commit();
			return ResponseEntity.ok("✅ Archived full table (if first time) and updated road_id: " + roadId);

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(500).body("❌ Error: " + e.getMessage());
		}
	}

	// -----------------------------------------------------------------selection of
	// roads on basis of criteria button
	// -----------------------------------------------------

	@RequireAuth
	@GetMapping("/getRoadsForZone")
	public Map<String, Object> getRoadsForZone(@RequestParam String zone_no) {
		Map<String, Object> map = new HashMap<>();
		List<Map<String, Object>> road_list;
		try {
			// Query to fetch all columns for roads based on zone_no, including geometry
			// (ST_AsText) as geom_wkt
			String sql = "SELECT *, ST_AsText(geom) AS geom_wkt FROM kanpur_nn.kanpur_road_net WHERE zone_no = ?";

			// Execute the query to fetch roads for the given zone_no
			road_list = jdbcTemplate.queryForList(sql, zone_no);

			if (road_list == null || road_list.isEmpty()) {
				map.put("status", true);
				map.put("message", "No roads found for this zone!");
				map.put("data", road_list);
			} else {
				map.put("status", true);
				map.put("message", "Roads found!");
				map.put("data", road_list);
			}
		} catch (Exception e) {
			map.put("status", false);
			map.put("message", "Error occurred: " + e.getLocalizedMessage());
			e.printStackTrace();
		}
		return map;
	}

	@RequireAuth
	@GetMapping("/getRoadsForWard")
	public Map<String, Object> getRoadsForWard(@RequestParam String zone_no, @RequestParam String ward_no) {
		Map<String, Object> map = new HashMap<>();
		List<Map<String, Object>> road_list;
		try {
			// Query to fetch all columns for roads based on zone_no and ward_no, including
			// geometry (ST_AsText) as geom_wkt
			String sql = "SELECT *, ST_AsText(geom) AS geom_wkt FROM kanpur_nn.kanpur_road_net WHERE zone_no = ? AND ward_no = ?";

			// Execute the query to fetch roads for the given zone_no and ward_no
			road_list = jdbcTemplate.queryForList(sql, zone_no, ward_no);

			if (road_list == null || road_list.isEmpty()) {
				map.put("status", true);
				map.put("message", "No roads found for this ward!");
				map.put("data", road_list);
			} else {
				map.put("status", true);
				map.put("message", "Roads found!");
				map.put("data", road_list);
			}
		} catch (Exception e) {
			map.put("status", false);
			map.put("message", "Error occurred: " + e.getLocalizedMessage());
			e.printStackTrace();
		}
		return map;
	}

	@RequireAuth
	@GetMapping("/filter-roads-greater-than-5")
	public Map<String, Object> getFilteredRoads(@RequestParam(value = "zoneNo", required = false) Integer zoneNo,
			@RequestParam(value = "zoneName", required = false) String zoneName,
			@RequestParam(value = "wardNo", required = false) Integer wardNo,
			@RequestParam(value = "condition", required = false) List<String> condition,
			@RequestParam(value = "amenities", required = false) List<String> amenities,
			@RequestParam(value = "mainRoadOnly", required = false, defaultValue = "false") boolean mainRoadOnly) {

		// Base SQL
		StringBuilder sql = new StringBuilder(
				"SELECT *, ST_AsText(geom) AS geom_wkt FROM kanpur_nn.kanpur_road_net WHERE yoc < EXTRACT(YEAR FROM CURRENT_DATE) - 5 ");
		StringBuilder countSql = new StringBuilder(
				"SELECT COUNT(*) FROM kanpur_nn.kanpur_road_net WHERE yoc < EXTRACT(YEAR FROM CURRENT_DATE) - 5 ");

		// Zone filter
		if (zoneNo != null) {
			sql.append("AND zone_no = '").append(zoneNo).append("' ");
			countSql.append("AND zone_no = '").append(zoneNo).append("' ");
		}

		// Zone name filter (if you want to filter by zone_name as well)
		if (zoneName != null && !zoneName.isEmpty()) {
			sql.append("AND zone_name = '").append(zoneName).append("' ");
			countSql.append("AND zone_name = '").append(zoneName).append("' ");
		}

		// Ward filter (for ward-specific roads)
		if (wardNo != null) {
			sql.append("AND ward_no = '").append(wardNo).append("' ");
			countSql.append("AND ward_no = '").append(wardNo).append("' ");
		}

		// Main road filter
		if (mainRoadOnly) {
			sql.append("AND category IN ('Sub Arterial', 'Arterial') ");
			countSql.append("AND category IN ('Sub Arterial', 'Arterial') ");
		}

		// Condition filter
		if (condition != null && !condition.isEmpty()) {
			String condClause = condition.stream().map(c -> "condition = '" + c + "'")
					.collect(Collectors.joining(" OR ", "AND (", ") "));
			sql.append(condClause);
			countSql.append(condClause);
		}

		// Amenity filters
		if (amenities != null && !amenities.isEmpty()) {
			for (String amenity : amenities) {
				String filter = switch (amenity.toLowerCase()) {
				case "hospital" -> "AND hospital = 'yes' ";
				case "education" -> "AND educationa = 'yes' ";
				case "atm" -> "AND bank_atm = 'yes' ";
				default -> "";
				};
				sql.append(filter);
				countSql.append(filter);
			}
		}

		List<Map<String, Object>> roads = jdbcTemplate.queryForList(sql.toString());
		int count = jdbcTemplate.queryForObject(countSql.toString(), Integer.class);

		Map<String, Object> response = new HashMap<>();
		response.put("count", count);
		response.put("data", roads);
		return response;
	}

	@RequireAuth
	@GetMapping("/filter-roads-between-1-and-5")
	public Map<String, Object> getFilteredRoadsBetween1and5(
			@RequestParam(value = "zoneNo", required = false) Integer zoneNo,
			@RequestParam(value = "zoneName", required = false) String zoneName,
			@RequestParam(value = "wardNo", required = false) Integer wardNo,
			@RequestParam(value = "condition", required = false) List<String> condition,
			@RequestParam(value = "amenities", required = false) List<String> amenities,
			@RequestParam(value = "mainRoadOnly", required = false, defaultValue = "false") boolean mainRoadOnly) {

		// Base SQL for data (YoC between 1 and 5 years ago)
		StringBuilder sql = new StringBuilder("SELECT *, ST_AsText(geom) AS geom_wkt FROM kanpur_nn.kanpur_road_net ");
		sql.append("WHERE yoc BETWEEN EXTRACT(YEAR FROM CURRENT_DATE) - 5 AND EXTRACT(YEAR FROM CURRENT_DATE) - 1 ");

		StringBuilder countSql = new StringBuilder("SELECT COUNT(*) FROM kanpur_nn.kanpur_road_net ");
		countSql.append(
				"WHERE yoc BETWEEN EXTRACT(YEAR FROM CURRENT_DATE) - 5 AND EXTRACT(YEAR FROM CURRENT_DATE) - 1 ");

		// ✅ Add zoneNo filter
		if (zoneNo != null) {
			sql.append("AND zone_no = '").append(zoneNo).append("' ");
			countSql.append("AND zone_no = '").append(zoneNo).append("' ");
		}

		// Zone name filter (if you want to filter by zone_name as well)
		if (zoneName != null && !zoneName.isEmpty()) {
			sql.append("AND zone_name = '").append(zoneName).append("' ");
			countSql.append("AND zone_name = '").append(zoneName).append("' ");
		}

		// Ward filter (for ward-specific roads)
		if (wardNo != null) {
			sql.append("AND ward_no = '").append(wardNo).append("' ");
			countSql.append("AND ward_no = '").append(wardNo).append("' ");
		}

		// Main road filter
		if (mainRoadOnly) {
			sql.append("AND category IN ('Sub Arterial', 'Arterial') ");
			countSql.append("AND category IN ('Sub Arterial', 'Arterial') ");
		}

		// Condition filter
		if (condition != null && !condition.isEmpty()) {
			StringBuilder condClause = new StringBuilder("AND (");
			for (int i = 0; i < condition.size(); i++) {
				condClause.append("condition = '").append(condition.get(i)).append("'");
				if (i < condition.size() - 1) {
					condClause.append(" OR ");
				}
			}
			condClause.append(") ");
			sql.append(condClause);
			countSql.append(condClause);
		}

		// Amenity filters
		if (amenities != null && !amenities.isEmpty()) {
			for (String amenity : amenities) {
				String filter = switch (amenity.toLowerCase()) {
				case "hospital" -> "AND hospital = 'yes' ";
				case "education" -> "AND educationa = 'yes' ";
				case "atm" -> "AND bank_atm = 'yes' ";
				default -> "";
				};
				sql.append(filter);
				countSql.append(filter);
			}
		}

		// Execute queries
		List<Map<String, Object>> roads = jdbcTemplate.queryForList(sql.toString());
		int count = jdbcTemplate.queryForObject(countSql.toString(), Integer.class);

		// Return response
		Map<String, Object> response = new HashMap<>();
		response.put("count", count);
		response.put("data", roads);
		return response;
	}

	@RequireAuth
	@GetMapping("/filter-roads-All-Years")
	public Map<String, Object> getFilteredRoadsAllYears(
			@RequestParam(value = "zoneNo", required = false) Integer zoneNo,
			@RequestParam(value = "zoneName", required = false) String zoneName,
			@RequestParam(value = "wardNo", required = false) Integer wardNo,
			@RequestParam(value = "condition", required = false) List<String> condition,
			@RequestParam(value = "amenities", required = false) List<String> amenities,
			@RequestParam(value = "mainRoadOnly", required = false, defaultValue = "false") boolean mainRoadOnly) {

		String baseQuery = "FROM kanpur_nn.kanpur_road_net";
		StringBuilder filterClause = new StringBuilder(" WHERE 1=1 "); // Always true; makes appending filters easy

		// ✅ Apply filters
		if (zoneNo != null) {
			filterClause.append("AND zone_no = '").append(zoneNo).append("' ");
		}

		if (zoneName != null && !zoneName.isEmpty()) {
			filterClause.append("AND zone_name = '").append(zoneName).append("' ");
		}

		if (wardNo != null) {
			filterClause.append("AND ward_no = '").append(wardNo).append("' ");
		}

		if (mainRoadOnly) {
			filterClause.append("AND category IN ('Sub Arterial', 'Arterial') ");
		}

		if (condition != null && !condition.isEmpty()) {
			filterClause.append("AND (");
			for (int i = 0; i < condition.size(); i++) {
				filterClause.append("condition = '").append(condition.get(i)).append("'");
				if (i < condition.size() - 1) {
					filterClause.append(" OR ");
				}
			}
			filterClause.append(") ");
		}

		if (amenities != null && !amenities.isEmpty()) {
			for (String amenity : amenities) {
				switch (amenity.toLowerCase()) {
				case "hospital" -> filterClause.append("AND hospital = 'yes' ");
				case "education" -> filterClause.append("AND educationa = 'yes' ");
				case "atm" -> filterClause.append("AND bank_atm = 'yes' ");
				}
			}
		}

		// ✅ Final SQL
		String finalSql = "SELECT *, ST_AsText(geom) AS geom_wkt " + baseQuery + filterClause;
		String finalCountSql = "SELECT COUNT(*) " + baseQuery + filterClause;

		// Execute queries
		List<Map<String, Object>> roads = jdbcTemplate.queryForList(finalSql);
		int count = jdbcTemplate.queryForObject(finalCountSql, Integer.class);

		// Prepare response
		Map<String, Object> response = new HashMap<>();
		response.put("count", count);
		response.put("data", roads);

		return response;
	}

//------------------------------------Chainage code start-----------------------------------------//

	@RequireAuth
	@GetMapping("/chainage/{roadId}")
	public ResponseEntity<?> getChainage(@PathVariable String roadId) {
		try {
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(
					"SELECT distance FROM kanpur_nn.interpolatedpoints WHERE road_id = ? ORDER BY distance", roadId);
			return ResponseEntity.ok(rows); // [{distance:10}, ...]
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(500).body("DB error");
		}
	}

	@RequireAuth
	@PostMapping("/create-patch")
	@Transactional
	public ResponseEntity<?> createPatch(@RequestBody Map<String, Object> body) {
		try {
			String roadId = body.get("road_id").toString();
			int startPoint = Integer.parseInt(body.get("startPoint").toString());
			int endPoint = Integer.parseInt(body.get("endPoint").toString());

			String patchId = roadId + "P" + startPoint + "T" + endPoint;
			int startDistance = startPoint + 10;

			List<Map<String, Object>> segments = jdbcTemplate.queryForList("""
					SELECT *
					FROM kanpur_nn.segmentszone2roads
					WHERE road_id = ?
					  AND CAST(split_part(segment_id, 'S', 2) AS INTEGER)
					      BETWEEN ? AND ?
					ORDER BY CAST(split_part(segment_id, 'S', 2) AS INTEGER)
					""", roadId, startDistance, endPoint);

			if (segments.isEmpty()) {
				return ResponseEntity.status(500).body(Map.of("error", "No segments found for given range"));
			}

			ObjectMapper mapper = new ObjectMapper();

			for (Map<String, Object> row : segments) {
				jdbcTemplate.update("""
						INSERT INTO kanpur_nn.patch_table
						(patch_id, segment_id, road_id, geom, attributes)
						VALUES (?, ?, ?, ?, ?::jsonb)
						""", patchId, row.get("segment_id"), row.get("road_id"), row.get("geom"),
						mapper.writeValueAsString(row));
			}

			return ResponseEntity
					.ok(Map.of("success", true, "patch_id", patchId, "segments_inserted", segments.size()));

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
		}
	}

	@RequireAuth
	@GetMapping("/check-road-patch/{roadId}")
	public ResponseEntity<Map<String, Object>> checkRoadPatch(@PathVariable String roadId) {
		try {
			Integer result = jdbcTemplate.queryForObject(
					"SELECT 1 FROM kanpur_nn.patch_table WHERE road_id = ? LIMIT 1", Integer.class, roadId);
			return ResponseEntity.ok(Map.of("exists", result != null));
		} catch (Exception e) {
			return ResponseEntity.ok(Map.of("exists", false));
		}
	}

	@RequireAuth
	@GetMapping("/patch/exists/{roadId}")
	public ResponseEntity<Map<String, Object>> patchExists(@PathVariable String roadId) {
		try {
			Integer result = jdbcTemplate.queryForObject(
					"SELECT 1 FROM kanpur_nn.patch_table WHERE road_id = ? LIMIT 1", Integer.class, roadId);
			return ResponseEntity.ok(Map.of("exists", result != null));
		} catch (Exception e) {
			return ResponseEntity.ok(Map.of("exists", false));
		}
	}

	/*
	 * @RequireAuth
	 * 
	 * @GetMapping("/patch/geometry/{roadId}") public ResponseEntity<?>
	 * getPatchGeometry(@PathVariable String roadId) { try { List<Map<String,
	 * Object>> rows = jdbcTemplate.queryForList(
	 * "SELECT segment_id, ST_AsGeoJSON(geom) AS geom FROM kanpur_nn.patch_table WHERE road_id = ?"
	 * , roadId );
	 * 
	 * ObjectMapper mapper = new ObjectMapper(); List<Map<String, Object>> features
	 * = new ArrayList<>();
	 * 
	 * for (Map<String, Object> row : rows) { Map<String, Object> feature = new
	 * HashMap<>(); feature.put("type", "Feature"); feature.put("geometry",
	 * mapper.readValue(row.get("geom").toString(), Map.class));
	 * feature.put("properties", Map.of("segment_id", row.get("segment_id")));
	 * features.add(feature); }
	 * 
	 * return ResponseEntity.ok( Map.of( "type", "FeatureCollection", "features",
	 * features ) );
	 * 
	 * } catch (Exception e) { e.printStackTrace(); return
	 * ResponseEntity.status(500).body("DB error"); } }
	 * 
	 * @RequireAuth
	 * 
	 * @GetMapping("/segments-by-road/{roadId}") public ResponseEntity<?>
	 * getSegmentsByRoad(@PathVariable String roadId) { try { List<Map<String,
	 * Object>> rows = jdbcTemplate.queryForList( """ SELECT
	 * s.road_id,s.zone_no,s.zone_name,s.ward_no,s.ward_name,s.condition,s.material,
	 * s.category,s.ownership, s.length_km,s.row_meter,s.cus,s.yoc,s.segment_id FROM
	 * kanpur_nn.segmentszone2roads s INNER JOIN kanpur_nn.patch_table p ON
	 * s.segment_id = p.segment_id WHERE p.road_id = ? ORDER BY
	 * CAST(split_part(s.segment_id, 'S', 2) AS INTEGER) """, roadId ); return
	 * ResponseEntity.ok(rows); } catch (Exception e) { e.printStackTrace(); return
	 * ResponseEntity.status(500) .body("Failed to fetch patched segment data"); } }
	 */
	@RequireAuth
	@GetMapping("/patch/geometry/{roadId}")
	public ResponseEntity<?> getPatchGeometry(@PathVariable String roadId) {

		try {
			String sql = """
					    SELECT
					        patch_id,
					        segment_id,
					        ST_AsGeoJSON(geom) AS geom
					    FROM kanpur_nn.patch_table
					    WHERE road_id = ?
					""";

			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, roadId);

			List<Map<String, Object>> features = new ArrayList<>();
			ObjectMapper mapper = new ObjectMapper();

			for (Map<String, Object> r : rows) {

				Map<String, Object> feature = new HashMap<>();
				feature.put("type", "Feature");

				// geometry
				feature.put("geometry", mapper.readValue(r.get("geom").toString(), Map.class));

				// properties
				Map<String, Object> properties = new HashMap<>();
				properties.put("patch_id", r.get("patch_id"));
				properties.put("segment_id", r.get("segment_id"));

				feature.put("properties", properties);

				features.add(feature);
			}

			Map<String, Object> geojson = new HashMap<>();
			geojson.put("type", "FeatureCollection");
			geojson.put("features", features);

			return ResponseEntity.ok(geojson);

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(500).body("DB error");
		}
	}

	@RequireAuth
	@GetMapping("/patches-by-road/{roadId}")
	public ResponseEntity<?> getPatchesByRoad(@PathVariable String roadId) {

		try {
			String sql = """
					    SELECT DISTINCT patch_id
					    FROM kanpur_nn.patch_table
					    WHERE road_id = ?
					    ORDER BY patch_id
					""";

			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, roadId);

			return ResponseEntity.ok(rows);

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(500).body("Failed to fetch patch IDs");
		}
	}
	@RequireAuth
	@GetMapping("/segments/{roadId}/{patchId}")
	public ResponseEntity<Map<String, Object>> getPatchSegments(
	        @PathVariable String roadId,
	        @PathVariable String patchId) {

	    try {
	        String sql = """
	            SELECT
	                s.segment_id,
	                s.category,
	                s.condition,
	                s.material,
	                s.yoc,
	                s.cus,
	                s.carriage_w
	            FROM patch_table p
	            INNER JOIN segmentszone2roads s
	                ON p.segment_id = s.segment_id
	            WHERE
	                p.patch_id = ?
	                AND p.road_id = ?
	            ORDER BY CAST(split_part(s.segment_id, 'S', 2) AS INTEGER)
	        """;

	        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, patchId, roadId);

	        return ResponseEntity.ok(
	            Map.of(
	                "exists", !rows.isEmpty(),
	                "data", rows
	            )
	        );

	    } catch (Exception e) {
	        return ResponseEntity.ok(
	            Map.of(
	                "exists", false,
	                "data", List.of()
	            )
	        );
	    }
	}

	// -----new

	@RequireAuth
	@GetMapping("/segments-by-road/{roadId}")
	public ResponseEntity<?> getSegmentsByRoad(
	        @PathVariable String roadId,
	        @RequestParam(required = false) String patchId
	) {

	    try {

	        String sql = """
	            SELECT s.road_id,s.zone_no,s.zone_name,s.ward_no,s.ward_name,s.condition,s.material,s.category,s.ownership,
	            s.length_km,s.row_meter,s.cus,s.yoc,s.segment_id
	            FROM kanpur_nn.segmentszone2roads s
	            INNER JOIN kanpur_nn.patch_table p
	              ON s.segment_id = p.segment_id
	            WHERE p.road_id = ?
	        """;

	        List<Object> params = new ArrayList<>();
	        params.add(roadId);

	        if (patchId != null && !patchId.isEmpty()) {
	            sql += " AND p.patch_id = ?";
	            params.add(patchId);
	        }

	        sql += """
	            ORDER BY CAST(split_part(s.segment_id, 'S', 2) AS INTEGER)
	        """;

	        List<Map<String, Object>> rows =
	                jdbcTemplate.queryForList(sql, params.toArray());

	        return ResponseEntity.ok(rows);

	    } catch (Exception e) {
	        e.printStackTrace();
	        return ResponseEntity
	                .status(500)
	                .body("Failed to fetch patched segment data");
	    }
	}

	


}
