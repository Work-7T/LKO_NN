package com.example.LKO_NN.controller;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.LKO_NN.dto.KanpurMobileLoginRequest;
import com.example.LKO_NN.dto.ZoneResponse;
import com.example.LKO_NN.model.Kanpur_user_mobile;
import com.example.LKO_NN.model.User_mobile;
import com.example.LKO_NN.repository.MissingRoadRepository;
import com.example.LKO_NN.repository.kanpurRoadRepository;
import com.example.LKO_NN.service.KanpurDynamicDataService;
import com.example.LKO_NN.service.kanpurRoadMobileService;

@RestController
@RequestMapping("/api/roads_mobile")
public class kanpurControllerMobileRoad {
	
	
	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private DataSource dataSource;
	

	
	@GetMapping("/checkapi")
	public String checkapi() {
		return "War Working !";
	}
	
	@GetMapping("/ping")
	public String ping() {
	    return "ok";
	}
	
	
	@Autowired
	private kanpurRoadRepository roadRepositorymobile;

//	@Autowired
//	private RoadRepositoryMobile roadRepositorymobile;

	@Autowired
	private kanpurRoadMobileService roadmobileservice;

	@Autowired
	private KanpurDynamicDataService dynamicDataService;

	// ---------------------------------------------------------------------
	// ✅ Road confirmation endpoint for mobile application
	// ---------------------------------------------------------------------

	@PostMapping("/confirmMobileSelection")
	public ResponseEntity<Map<String, Object>> confirmMobileSelection(@RequestParam("roadId") String roadId,
			@RequestParam("nagarNigam") String nagarNigam) {

		try {
			System.out.println("📨 Road confirmation request for: " + roadId);
			System.out.println("🏙 Nagar Nigam: " + nagarNigam);

			// Dynamic schema
			String schema = nagarNigam.equalsIgnoreCase("lucknow_nn") ? "public" : nagarNigam;
			String city = nagarNigam.replace("_nn", "");
			String table = city + "_road_net";

			// 1️⃣ Check if road exists
			String checkSql = "SELECT COUNT(*) FROM " + schema + "." + table + " WHERE road_id = ?";
			Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, roadId);

			boolean alreadyConfirmed = false;

			if (count != null && count > 0) {

				// 2️⃣ Check if already confirmed
				String confirmCheckSql = "SELECT confirmed_at FROM " + schema + "." + table
						+ " WHERE road_id = ? AND confirmed_at IS NOT NULL";

				List<Timestamp> list = jdbcTemplate.query(confirmCheckSql, (rs, i) -> rs.getTimestamp("confirmed_at"),
						roadId);

				alreadyConfirmed = !list.isEmpty();

				// 3️⃣ If not confirmed, update it
				if (!alreadyConfirmed) {
					String updateSql = "UPDATE " + schema + "." + table
							+ " SET confirmed_at = NOW(), is_confirmed = TRUE WHERE road_id = ?";
					jdbcTemplate.update(updateSql, roadId);
				}
			}

			// Build response
			Map<String, Object> response = new HashMap<>();
			response.put("roadId", roadId);
			response.put("alreadyConfirmed", alreadyConfirmed);
			response.put("confirmedAt", LocalDateTime.now());

			return ResponseEntity.ok(response);

		} catch (Exception e) {
			Map<String, Object> error = new HashMap<>();
			error.put("error", e.getMessage());
			return ResponseEntity.status(500).body(error);
		}
	}

	// --------------------------------------------------------- new road data
	// -----------------------------------------------------------------------------------------------------------

	@PostMapping("/createWithAttributes")
	public ResponseEntity<?> createRoadWithAttributes(@RequestBody Map<String, Object> request,
			@RequestParam String nagarNigam) {

		try {

			// -------------------------------
			// 1. Extract required fields
			// -------------------------------
			String geomWKT = (String) request.get("geomWKT");
			String roadName = (String) request.get("roadName");
			String zoneNo = (String) request.get("zoneNo");
			String zoneName = (String) request.get("zoneName");
			String wardNo = (String) request.get("wardNo");
			String wardName = (String) request.get("wardName");

			if (geomWKT == null || geomWKT.isBlank()) {
				return ResponseEntity.badRequest().body("Missing geometry");
			}
			if (roadName == null || zoneName == null || wardNo == null) {
				return ResponseEntity.badRequest().body("Missing essential attributes");
			}

			// -------------------------------
			// 2. Convert LINESTRING → MULTILINESTRING
			// -------------------------------
			if (geomWKT.startsWith("LINESTRING")) {
				String inner = geomWKT.replace("LINESTRING", "").trim().replaceAll("^\\(|\\)$", "");
				geomWKT = "MULTILINESTRING((" + inner + "))";
			}

			// -------------------------------
			// 3. Extract remaining attributes
			// -------------------------------
			String category = (String) request.get("category");
			String condition = (String) request.get("condition");
			Integer yoc = (Integer) request.getOrDefault("yoc", 0);
			String majorLand = (String) request.get("major_land");

			String ownership = (String) request.get("ownership");
			String ownClass = (String) request.get("own_class");
			String material = (String) request.get("material");
			String materialC = (String) request.get("material_c");
			String cus = (String) request.get("cus");

			String rowMeter = (String) request.get("row_meter");
			String rowApr = (String) request.get("row_apr");
			String carriageW = (String) request.get("carriage_w");

			String drain = (String) request.get("drain");
			String drainType = (String) request.get("drain_type");
			String drainMtrl = (String) request.get("drain_mtrl");

			// Infra yes/no fields
			String foothpath = (String) request.get("foothpath");
			String manhole = (String) request.get("manhole");
			String median = (String) request.get("median");
			String transforme = (String) request.get("transforme");
			String rmu = (String) request.get("rmu");
			String electricP = (String) request.get("electric_p");
			String strtSlrL = (String) request.get("strt_slr_l");
			String hpWell = (String) request.get("hp_well");
			String govOffice = (String) request.get("gov_office");
			String eduInstit = (String) request.get("edu_instit");
			String bankAtm = (String) request.get("bank_atm");
			String hospital = (String) request.get("hospital");
			String stadium = (String) request.get("stadium");
			String park = (String) request.get("park");
			String reliPlace = (String) request.get("reli_place");
			String graveyard = (String) request.get("graveyard");
			String transport = (String) request.get("transport");
			String park_name = (String) request.get("park_name");
			String park_ownership = (String) request.get("park_ownership");
			String water_body = (String) request.get("water_body");
			String remark = (String) request.get("remark");

			String createdBy = (String) request.get("createdBy");

			// -------------------------------
			// 4. Schema + table logic
			// -------------------------------
			String schema = nagarNigam.equalsIgnoreCase("lucknow_nn") ? "public" : nagarNigam;
			String city = nagarNigam.replace("_nn", "");
			String table = city + "_road_net_new";

			ensureNewRoadTable(schema, city);
			System.out.println("createdBy = " + createdBy);

			String roadId = "MOB_" + System.currentTimeMillis();


			String sql = String.format("""
					    INSERT INTO %s.%s (
					      road_id, road_name, category, condition, yoc, major_land,
					      zone_no, zone_name, ward_no, ward_name,
					      ownership, own_class, material, material_c, cus,
					      row_meter, row_apr, carriage_w,
					      drain, drain_type, drain_mtrl,
					      foothpath, manhole, median, transforme, rmu, electric_p,
					      strt_slr_l, hp_well, gov_office, edu_instit, bank_atm,
					      hospital, stadium, park, reli_place, graveyard, transport,
					      park_name, park_ownership, water_body,
					      mob_latitude, mob_longitude,
					      remark,
					      created_by, geom
					    )
					    VALUES (
					      ?, ?, ?, ?, ?, ?,
					      ?, ?, ?, ?,
					      ?, ?, ?, ?, ?,
					      ?, ?, ?,
					      ?, ?, ?,
					      ?, ?, ?, ?, ?, ?,
					      ?, ?, ?, ?, ?,
					      ?, ?, ?, ?, ?, ?,
					      ?, ?, ?,
					      ?, ?,
					      ?,
					      ?, ST_GeomFromText(?, 4326)
					    )
					""", schema, table);

			// Convert numeric fields safely
			Double rowMeterNum = null;
			Double rowAprNum = null;
			Double carriageWNum = null;

			try {
				rowMeterNum = request.get("row_meter") != null ? Double.valueOf(request.get("row_meter").toString())
						: null;
			} catch (Exception ex) {
				rowMeterNum = null;
			}

			try {
				rowAprNum = request.get("row_apr") != null ? Double.valueOf(request.get("row_apr").toString()) : null;
			} catch (Exception ex) {
				rowAprNum = null;
			}

			try {
				carriageWNum = request.get("carriage_w") != null ? Double.valueOf(request.get("carriage_w").toString())
						: null;
			} catch (Exception ex) {
				carriageWNum = null;
			}

			// -------------------------------
			// Mobile latitude / longitude
			// -------------------------------
			Double mobLat = null;
			Double mobLng = null;

			try {
				mobLat = request.get("mob_latitude") != null ? Double.valueOf(request.get("mob_latitude").toString())
						: null;
			} catch (Exception ignored) {
			}

			try {
				mobLng = request.get("mob_longitude") != null ? Double.valueOf(request.get("mob_longitude").toString())
						: null;
			} catch (Exception ignored) {
			}

			jdbcTemplate.update(sql, roadId, roadName, category, condition, yoc, majorLand, zoneNo, zoneName, wardNo,
					wardName, ownership, ownClass, material, materialC, cus, rowMeterNum, rowAprNum, carriageWNum, // <--
																													// FIXED
					drain, drainType, drainMtrl, foothpath, manhole, median, transforme, rmu, electricP, strtSlrL,
					hpWell, govOffice, eduInstit, bankAtm, hospital, stadium, park, reliPlace, graveyard, transport,
					park_name, park_ownership, water_body, mobLat, mobLng, remark, createdBy, geomWKT);

			return ResponseEntity.ok(Map.of("roadId", roadId, "message", "Road created successfully in " + table));

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(500).body(Map.of("error", "Error creating road: " + e.getMessage()));
		}
	}

	private void ensureMobileLocationColumns(String schema, String table) {

		jdbc.execute(String.format("""
				    ALTER TABLE %s.%s
				    ADD COLUMN IF NOT EXISTS mob_latitude DOUBLE PRECISION;
				""", schema, table));

		jdbc.execute(String.format("""
				    ALTER TABLE %s.%s
				    ADD COLUMN IF NOT EXISTS mob_longitude DOUBLE PRECISION;
				""", schema, table));
	}



	private void ensureNewRoadTable(String schema, String city) {

	    String newTable  = city + "_road_net_new";
	    String baseTable = city + "_road_net";

	    // 1️⃣ Ensure BASE table has mobile columns (future-proof)
	    ensureMobileLocationColumns(schema, baseTable);

	    // 2️⃣ Check if NEW table exists
	    Boolean exists = jdbcTemplate.queryForObject("""
	        SELECT EXISTS (
	            SELECT 1 FROM information_schema.tables
	            WHERE table_schema = ? AND table_name = ?
	        )
	    """, Boolean.class, schema, newTable);

	    // 3️⃣ Create NEW table if missing
	    if (!Boolean.TRUE.equals(exists)) {
	        System.out.println("🆕 Creating table: " + schema + "." + newTable);

	        jdbcTemplate.execute(
	            String.format(
	                "CREATE TABLE %s.%s AS TABLE %s.%s WITH NO DATA",
	                schema, newTable, schema, baseTable
	            )
	        );
	    }

	    // 4️⃣ 🔥 FORCE mobile columns on NEW table (THIS IS THE KEY FIX)
	    ensureMobileLocationColumns(schema, newTable);

	    // 5️⃣ created_by
	    jdbcTemplate.execute(String.format("""
	        ALTER TABLE %s.%s
	        ADD COLUMN IF NOT EXISTS created_by VARCHAR(100);
	    """, schema, newTable));

	    // 6️⃣ created_at
	    jdbcTemplate.execute(String.format("""
	        ALTER TABLE %s.%s
	        ADD COLUMN IF NOT EXISTS created_at TIMESTAMP DEFAULT NOW();
	    """, schema, newTable));
	}


	// ------------------------------------------------------reshape form data
	// ------------------------------------------------------------------------------------------------------------

	@PostMapping("/reshape")
	public ResponseEntity<?> reshapeRoad(@RequestBody Map<String, Object> request, @RequestParam String nagarNigam) {

		try {
			// --------------------------------
			// 1. Required values
			// --------------------------------

			// 1️⃣ Extract the road_id from frontend
			String roadId = request.get("road_id") != null ? request.get("road_id").toString()
					: request.get("roadId") != null ? request.get("roadId").toString() : null;
			if (roadId == null || roadId.isBlank()) {
				return ResponseEntity.badRequest().body("road_id missing for reshape");
			}

			String reshapedBy = (String) request.get("reshapedBy");
			if (reshapedBy == null || reshapedBy.isBlank()) {
				reshapedBy = "mobile_unknown";
			}

			String geomWKT = (String) request.get("geomWKT");
			if (geomWKT == null || geomWKT.isBlank()) {
				return ResponseEntity.badRequest().body("Missing geometry");
			}

			// Convert LINESTRING → MULTILINESTRING
			if (geomWKT.startsWith("LINESTRING")) {
				String inner = geomWKT.replace("LINESTRING", "").trim().replaceAll("^\\(|\\)$", "");
				geomWKT = "MULTILINESTRING((" + inner + "))";
			}

			System.out.println("REQUEST KEYS: " + request.keySet());
			System.out.println("road_id value: " + request.get("road_id"));
			System.out.println("roadId value: " + request.get("roadId"));

			// --------------------------------
			// 2. Schema + table
			// --------------------------------
			String schema = nagarNigam.equalsIgnoreCase("lucknow_nn") ? "public" : nagarNigam;
			String city = nagarNigam.replace("_nn", "");

			String reshapeTable = city + "_road_net_reshape";

			// Ensure reshape table exists
			ensureReshapeTable(schema, city);

			String reshapeId = "RESHAPE_" + System.currentTimeMillis();

			// --------------------------------
			// 3. INSERT query (only reshape table)
			// --------------------------------
			String sql = String.format("""
				    INSERT INTO %s.%s
				    (
				      reshape_id, road_id,
				      road_name, category, condition, yoc, major_land,
				      zone_no, zone_name, ward_no, ward_name,
				      ownership, own_class, material, material_c, cus,
				      row_meter, row_apr, carriage_w,
				      drain, drain_type, drain_mtrl,
				      foothpath, manhole, median, transforme, rmu, electric_p,
				      strt_slr_l, hp_well, gov_office, edu_instit, bank_atm,
				      hospital, stadium, park, reli_place, graveyard, transport,
				      park_name, park_ownership, water_body,
				      mob_latitude, mob_longitude,
				      reshaped_by,
				      geom
				    )
				    VALUES (
				      ?, ?, ?, ?, ?, ?, ?,
				      ?, ?, ?, ?,
				      ?, ?, ?, ?, ?,
				      ?, ?, ?,
				      ?, ?, ?,
				      ?, ?, ?, ?, ?, ?,
				      ?, ?, ?, ?, ?,
				      ?, ?, ?, ?, ?, ?,
				      ?, ?, ?,
				      ?, ?,
				      ?,
				      ST_GeomFromText(?, 4326)
				    )
				""", schema, reshapeTable);


			// --------------------------------
			// 4. Numeric conversions
			// --------------------------------
			Double rowMeter = safeDouble(request.get("row_meter"));
			Double rowApr = safeDouble(request.get("row_apr"));
			Double carriageW = safeDouble(request.get("carriage_w"));
			Double mobLat = safeDouble(request.get("mob_latitude"));
			Double mobLng = safeDouble(request.get("mob_longitude"));


			// --------------------------------
			// 5. Insert ONLY into reshape table
			// --------------------------------
			jdbcTemplate.update(sql, reshapeId, roadId, request.get("roadName"), request.get("category"),
					request.get("condition"), request.get("yoc"), request.get("major_land"),

					request.get("zoneNo"), request.get("zoneName"), request.get("wardNo"), request.get("wardName"),

					request.get("ownership"), request.get("own_class"), request.get("material"),
					request.get("material_c"), request.get("cus"),

					rowMeter, rowApr, carriageW,

					request.get("drain"), request.get("drain_type"), request.get("drain_mtrl"),

					request.get("foothpath"), request.get("manhole"), request.get("median"), request.get("transforme"),
					request.get("rmu"), request.get("electric_p"),

					request.get("strt_slr_l"), request.get("hp_well"), request.get("gov_office"),
					request.get("edu_instit"), request.get("bank_atm"),

					request.get("hospital"), request.get("stadium"), request.get("park"), request.get("reli_place"),
					request.get("graveyard"), request.get("transport"),

					request.get("park_name"), request.get("park_ownership"), request.get("water_body"),  mobLat,
				    mobLng,reshapedBy,
					geomWKT);

			return ResponseEntity.ok(Map.of("message", "Reshaped road saved successfully", "reshape_id", reshapeId));

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(500).body(Map.of("error", "Failed to save reshape: " + e.getMessage()));
		}
	}

	private Double safeDouble(Object o) {
		try {
			return o == null ? null : Double.valueOf(o.toString());
		} catch (Exception e) {
			return null;
		}
	}


	
	private void ensureReshapeTable(String schema, String city) {

	    String reshapeTable = city + "_road_net_reshape";
	    String sourceTable  = city + "_road_net";

	    Boolean exists = jdbcTemplate.queryForObject("""
	        SELECT EXISTS (
	            SELECT 1 FROM information_schema.tables
	            WHERE table_schema = ? AND table_name = ?
	        )
	    """, Boolean.class, schema, reshapeTable);

	    if (!Boolean.TRUE.equals(exists)) {

	        // Create reshape table
	        jdbcTemplate.execute(
	            String.format(
	                "CREATE TABLE %s.%s AS TABLE %s.%s WITH NO DATA",
	                schema, reshapeTable, schema, sourceTable
	            )
	        );

	        jdbcTemplate.execute(String.format("""
	            ALTER TABLE %s.%s
	            ADD COLUMN reshape_id TEXT PRIMARY KEY;
	        """, schema, reshapeTable));
	    }

	    // 🔥 ALWAYS ensure GPS columns
	    ensureMobileLocationColumns(schema, reshapeTable);

	    // reshaped_by
	    jdbcTemplate.execute(String.format("""
	        ALTER TABLE %s.%s
	        ADD COLUMN IF NOT EXISTS reshaped_by VARCHAR(100);
	    """, schema, reshapeTable));
	}


	@CrossOrigin(origins = "*")
	@GetMapping("/filter")
	public List<Map<String, Object>> getFilteredRoads(@RequestParam String nagarNigam,
			@RequestParam(value = "roadAgeCategory", required = false) List<String> roadAgeCategoryList,
			@RequestParam(value = "zoneNo", required = false) String zoneNo,
			@RequestParam(value = "wardName", required = false) String wardName,
			@RequestParam(value = "wardNo", required = false) String wardNo,
			@RequestParam(value = "zoneName", required = false) String zoneName) {

		System.out.println("🏙 Nagar Nigam: " + nagarNigam);

		String schema = nagarNigam.equalsIgnoreCase("lucknow_nn") ? "public" : nagarNigam;
		String city = nagarNigam.replace("_nn", "");
		String table = city + "_road_net";

		// Resolve ward_no from ward_name
		String resolvedWardNo = wardNo;

		if ((wardNo == null || wardNo.isEmpty()) && wardName != null && !wardName.isEmpty()) {
			String wardSql = "SELECT ward_no FROM " + schema + "." + table
					+ " WHERE LOWER(TRIM(ward_name)) = LOWER(TRIM(?)) LIMIT 1";

			try {
				resolvedWardNo = jdbcTemplate.queryForObject(wardSql, new Object[] { wardName }, String.class);
			} catch (Exception e) {
				resolvedWardNo = null;
			}
		}

		// ✅ FIXED + CLEAN SELECT QUERY
		StringBuilder sql = new StringBuilder("SELECT *, " + " ST_AsText(geom) AS wkt_geom, " +

		// Road updated or not
				" EXISTS (SELECT 1 FROM public.road_update_log l " + "         WHERE l.road_id = " + table + ".road_id "
				+ "           AND l.nagar_nigam = ?) AS is_updated, " +

				// Last updated timestamp
				" (SELECT MAX(updated_at) FROM public.road_update_log l " + "   WHERE l.road_id = " + table
				+ ".road_id " + "     AND l.nagar_nigam = ?) AS last_updated_at " +

				" FROM " + schema + "." + table + " WHERE geom IS NOT NULL AND ST_IsValid(geom)");

		List<Object> params = new ArrayList<>();
		params.add(nagarNigam); // for is_updated
		params.add(nagarNigam); // for last_updated_at

		// Zone filters
		if (zoneNo != null && !zoneNo.isEmpty()) {
			sql.append(" AND zone_no = ?");
			params.add(zoneNo);
		}

		if (zoneName != null && !zoneName.isEmpty()) {
			sql.append(" AND LOWER(TRIM(zone_name)) = LOWER(TRIM(?))");
			params.add(zoneName);
		}

		// Ward filters
		if (resolvedWardNo != null && !resolvedWardNo.isEmpty()) {
			sql.append(" AND ward_no = ?");
			params.add(resolvedWardNo);
		}

		if (wardName != null && !wardName.isEmpty()) {
			sql.append(" AND LOWER(TRIM(ward_name)) = LOWER(TRIM(?))");
			params.add(wardName);
		}

		// Age category filter
		List<String> ageConditions = new ArrayList<>();
		if (roadAgeCategoryList != null) {
			for (String category : roadAgeCategoryList) {
				switch (category) {
				case "between_1_5":
					ageConditions.add("(EXTRACT(YEAR FROM CURRENT_DATE) - CAST(yoc AS INTEGER)) BETWEEN 1 AND 5");
					break;
				case "greater_than_5":
					ageConditions.add("(EXTRACT(YEAR FROM CURRENT_DATE) - CAST(yoc AS INTEGER)) > 5");
					break;
				case "less_than_1":
					ageConditions.add("(EXTRACT(YEAR FROM CURRENT_DATE) - CAST(yoc AS INTEGER)) < 1");
					break;
				}
			}
		}

		if (!ageConditions.isEmpty()) {
			sql.append(" AND (").append(String.join(" OR ", ageConditions)).append(")");
		}

		System.out.println("🧱 Final SQL: " + sql);

		try {
			return jdbcTemplate.queryForList(sql.toString(), params.toArray());
		} catch (Exception e) {
			System.err.println("❌ SQL Error: " + e.getMessage());
			throw new RuntimeException("Error executing query", e);
		}
	}

	
	@CrossOrigin(origins = "*")
	@GetMapping("/filtered_roads")
	public ResponseEntity<List<Map<String, Object>>> getFilteredRoads(@RequestParam String nagarNigam, // ✅ added
			@RequestParam String zoneName, @RequestParam String wardNo,
			@RequestParam(required = false, defaultValue = "false") boolean mainRoads,
			@RequestParam(required = false, defaultValue = "false") boolean hospitalRoads,
			@RequestParam(required = false, defaultValue = "false") boolean schoolRoads,
			@RequestParam(required = false, defaultValue = "false") boolean bankAtmRoads,
			@RequestParam(required = false) String condition) {

		// --- 🧩 Validation ---
		if (zoneName == null || zoneName.trim().isEmpty()) {
			return ResponseEntity.badRequest()
					.body(List.of(Map.of("error", "Zone name is mandatory and cannot be empty.")));
		}
		if (wardNo == null || wardNo.trim().isEmpty()) {
			return ResponseEntity.badRequest()
					.body(List.of(Map.of("error", "Ward number is mandatory and cannot be empty.")));
		}

		// --- 🏙 Derive Schema and Table dynamically ---
		String schema = nagarNigam.equalsIgnoreCase("lucknow_nn") ? "public" : nagarNigam;
		String city = nagarNigam.replace("_nn", "");
		String table = city + "_road_net";

		StringBuilder sql = new StringBuilder();
		sql.append("SELECT *, ST_AsGeoJSON(geom) AS geojson FROM ").append(schema).append(".").append(table)
				.append(" WHERE geom IS NOT NULL AND ST_IsValid(geom)");

		List<Object> params = new ArrayList<>();
		List<String> filters = new ArrayList<>();

		// --- 🛣 Filters ---
		if (mainRoads)
			filters.add("category IN ('Arterial', 'Sub Arterial')");
		if (hospitalRoads)
			filters.add("LOWER(hospital) = 'yes'");
		if (schoolRoads)
			filters.add("LOWER(edu_instit) = 'yes'");
		if (bankAtmRoads)
			filters.add("LOWER(bank_atm) = 'yes'");
		if (condition != null && !condition.isEmpty())
			filters.add("LOWER(condition) = LOWER(?)");

		if (!filters.isEmpty()) {
			sql.append(" AND (").append(String.join(" AND ", filters)).append(")");
			if (condition != null && !condition.isEmpty())
				params.add(condition);
		}

		sql.append(" AND LOWER(TRIM(zone_name)) = LOWER(TRIM(?))");
		params.add(zoneName.trim());

		sql.append(" AND ward_no = ?");
		params.add(wardNo.trim());

		System.out.println("🏗 Final SQL: " + sql);
		System.out.println("📦 Params: " + params);

		try {
			List<Map<String, Object>> roads = jdbcTemplate.queryForList(sql.toString(), params.toArray());
			return ResponseEntity.ok(roads);
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.internalServerError()
					.body(List.of(Map.of("error", "SQL execution failed: " + e.getMessage())));
		}
	}

	@GetMapping("/getRoadNamefilter")
	public List<Map<String, Object>> getFilteredRoads_get(@RequestParam("nagarNigam") String nagarNigam,
			@RequestParam("roadAgeCategory") List<String> ageList,
			@RequestParam(value = "zoneName", required = false) String zoneName,
			@RequestParam("wardNo") String wardNo) {

		String schema = nagarNigam.equalsIgnoreCase("lucknow_nn") ? "public" : nagarNigam;
		String city = nagarNigam.replace("_nn", "");
		String table = city + "_road_net";

		StringBuilder sql = new StringBuilder("SELECT road_name FROM " + schema + "." + table + " WHERE 1=1 ");

		sql.append(" AND road_name IS NOT NULL AND LENGTH(TRIM(road_name)) > 0 ");

		// ✅ Zone optional
		if (zoneName != null && !zoneName.trim().isEmpty()) {
			sql.append(" AND LOWER(TRIM(zone_name)) = LOWER(TRIM('").append(zoneName).append("'))");
		}

		// ✅ Ward mandatory
		sql.append(" AND ward_no = '").append(wardNo).append("'");

		// Age filter
		if (ageList != null && !ageList.isEmpty()) {
			sql.append(" AND (");
			for (int i = 0; i < ageList.size(); i++) {
				switch (ageList.get(i)) {
				case "between_1_5":
					sql.append("(EXTRACT(YEAR FROM CURRENT_DATE) - CAST(yoc AS INTEGER)) BETWEEN 1 AND 5");
					break;
				case "greater_than_5":
					sql.append("(EXTRACT(YEAR FROM CURRENT_DATE) - CAST(yoc AS INTEGER)) > 5");
					break;
				case "less_than_1":
					sql.append("(EXTRACT(YEAR FROM CURRENT_DATE) - CAST(yoc AS INTEGER)) < 1");
					break;
				}
				if (i < ageList.size() - 1)
					sql.append(" OR ");
			}
			sql.append(")");
		}

		return jdbcTemplate.queryForList(sql.toString());
	}

	@CrossOrigin(origins = "*")
	@GetMapping("/roadDetails")
	public ResponseEntity<Map<String, Object>> getRoadDetailsByName(@RequestParam("nagarNigam") String nagarNigam,
			@RequestParam("roadName") String roadName) {

		try {
			List<Map<String, Object>> roads = getRoadDetails(nagarNigam, roadName);

			if (roads != null && !roads.isEmpty()) {
				return ResponseEntity.ok(Map.of("success", true, "count", roads.size(), "roads", roads));
			} else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(Collections.singletonMap("error", "Road not found"));
			}

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(500).body(Collections.singletonMap("error", e.getMessage()));
		}
	}

	private List<Map<String, Object>> getRoadDetails(String nagarNigam, String roadName) {

		String schema = nagarNigam.equalsIgnoreCase("lucknow_nn") ? "public" : nagarNigam;

		String city = nagarNigam.replace("_nn", "");
		String table = city + "_road_net";

		System.out.println("🔎 Fetching from: " + schema + "." + table);

		String sql = "SELECT road_id, road_name, zone_name, ward_no, " + "ST_AsGeoJSON(geom) AS geojson " + "FROM "
				+ schema + "." + table + " WHERE LOWER(TRIM(road_name)) = LOWER(TRIM(?))";

		try {
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, roadName);

			if (rows.isEmpty()) {
				return null;
			}

			// Parse GeoJSON for each record
			for (Map<String, Object> row : rows) {
				String geoJson = (String) row.get("geojson");
				row.put("coordinates", parseGeoJsonToCoordinates(geoJson));
			}

			return rows;

		} catch (Exception e) {
			System.out.println("⚠️ Road fetch error: " + e.getMessage());
			return null;
		}
	}

	public List<Map<String, Double>> parseGeoJsonToCoordinates(String geoJson) {
		List<Map<String, Double>> coordinates = new ArrayList<>();

		// Remove brackets, braces, and quotes, then split by comma
		String[] coords = geoJson.replaceAll("[\\[\\]{}\"]", "").split(",");

		if (coords.length == 2) {
			double lat = Double.parseDouble(coords[1].trim());
			double lng = Double.parseDouble(coords[0].trim());

			Map<String, Double> point = new HashMap<>();
			point.put("lat", lat);
			point.put("lng", lng);

			coordinates.add(point);
		}

		return coordinates;
	}

	@PutMapping("/update/{roadId}")
	public ResponseEntity<?> updateRoad(@PathVariable String roadId, @RequestParam("nagarNigam") String nagarNigam,
			@RequestBody Map<String, Object> updatedData, @RequestHeader("X-User") String username) {

		roadmobileservice.updateRoadData(nagarNigam, roadId, updatedData, username);

		return ResponseEntity.ok("Road updated successfully");
	}

	@PostMapping("/kanpur_login_mobile")
	public ResponseEntity<?> login(@RequestBody KanpurMobileLoginRequest request) {

	    System.out.println("Received login: " + request.getUsername());

	    // 1️⃣ Fetch user directly from MASTER credentials table
	    String sql = """
	        SELECT id, username, password, nagar_nigam
	        FROM public.user_mobile_credentials_final
	        WHERE username = ?
	    """;

	    Kanpur_user_mobile user;
	    try {
	        user = jdbcTemplate.queryForObject(
	            sql,
	            new Object[]{ request.getUsername() },
	            (rs, rowNum) -> {
	                Kanpur_user_mobile u = new Kanpur_user_mobile();
	                u.setId(rs.getLong("id"));
	                u.setUsername(rs.getString("username"));
	                u.setPassword(rs.getString("password"));
	                u.setNagarNigam(rs.getString("nagar_nigam"));
	                return u;
	            }
	        );
	    } catch (EmptyResultDataAccessException e) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
	                .body("User not registered");
	    }

	    // 2️⃣ Password verification
	    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

	    String inputPassword = request.getPassword();
	    String storedPassword = user.getPassword();

	    boolean isBCrypt =
	            storedPassword.startsWith("$2a$") ||
	            storedPassword.startsWith("$2b$") ||
	            storedPassword.startsWith("$2y$");

	    if (isBCrypt) {
	        if (!encoder.matches(inputPassword, storedPassword)) {
	            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
	                    .body("Invalid password");
	        }
	    } else {
	        // legacy plain-text password
	        if (!inputPassword.equals(storedPassword)) {
	            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
	                    .body("Invalid password");
	        }

	        // 🔐 auto-upgrade to BCrypt
	        String newHash = encoder.encode(inputPassword);
	        jdbcTemplate.update(
	            "UPDATE public.user_mobile_credentials_final SET password = ? WHERE username = ?",
	            newHash,
	            user.getUsername()
	        );
	    }

	    // 3️⃣ Success response
	    Map<String, Object> response = new HashMap<>();
	    response.put("userId", user.getId());
	    response.put("nagarNigam", user.getNagarNigam());

	    return ResponseEntity.ok(response);
	}



	@GetMapping("/zones")
	public ResponseEntity<ZoneResponse> getZones(@RequestParam String nagarNigam) {

		ZoneResponse response = dynamicDataService.getDistinctZones(nagarNigam);

		return ResponseEntity.ok(response);
	}

	@GetMapping("/wards/by-city")
	public ResponseEntity<List<Map<String, Object>>> getWardsByCity(@RequestParam String nagarNigam) {

		return ResponseEntity.ok(dynamicDataService.getWardsByCity(nagarNigam));
	}

	@GetMapping("/wards")
	public ResponseEntity<?> getWardsByZone(@RequestParam String nagarNigam, @RequestParam String zoneName) {

		System.out.println("🎯 Received from Flutter -> nagarNigam: " + nagarNigam + ", zoneName: " + zoneName);

		return ResponseEntity.ok(dynamicDataService.getWardsByZone(nagarNigam, zoneName));
	}

	// --------------------------------------------- showing new Road
	// --------------------------------------------------------------------------------------------------

    @GetMapping("/all_new_road")
    public List<Map<String, Object>> getAllRoads(
            @RequestParam String nagarNigam,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) Integer offset) {

		// Determine schema
		String schema = nagarNigam.equalsIgnoreCase("lucknow_nn") ? "public" : nagarNigam;

		// Determine city
		String city = nagarNigam.replace("_nn", "");

		// Build table name
		String table = city + "_road_net_new";

		// Final SQL
        String baseSql = "SELECT road_id, road_name, category, condition, yoc, major_land, "
				+ "zone_no, zone_name, ward_no, ward_name, ownership, own_class, "
				+ "material, material_c, cus, row_meter, row_apr, carriage_w, "
				+ "drain, drain_type, drain_mtrl, foothpath, manhole, median, "
				+ "transforme, rmu, electric_p, strt_slr_l, hp_well, gov_office, "
				+ "edu_instit, bank_atm, hospital, stadium, park, reli_place, "
                + "graveyard, transport, water_body, park_name, park_ownership, " + "ST_AsText(geom) AS wkt_geom "
                + "FROM " + schema + "." + table;
        
        StringBuilder sql = new StringBuilder(baseSql);
        List<Object> params = new ArrayList<>();
        if (limit != null && limit > 0) {
            sql.append(" LIMIT ?");
            params.add(limit);
        }
        if (offset != null && offset >= 0) {
            sql.append(" OFFSET ?");
            params.add(offset);
        }

        return params.isEmpty() ? jdbc.queryForList(sql.toString()) : jdbc.queryForList(sql.toString(), params.toArray());
	}
	
	
	

//------------------------------------------------------- Missing Road Code --------------------------------------------------------------------------------------------------------
	@Autowired
	private MissingRoadRepository repository;

	@GetMapping("/missing")
	public List<Map<String, Object>> getMissingRoads(@RequestParam String zoneName, @RequestParam String wardNo) {
		return repository.fetchMissingRoads(zoneName, wardNo);
	}

	@PostMapping("/saveMissingRoad")
	public ResponseEntity<?> saveMissingRoad(@RequestParam String nagarNigam, @RequestBody Map<String, Object> payload,
			@RequestHeader(value = "X-User", required = false) String username) {

		if (username == null || username.isBlank()) {
			username = "mobile_unknown";
		}

		dynamicDataService.saveOrUpdateMissingRoad(nagarNigam, payload, username);

		return ResponseEntity.ok(Map.of("success", true, "updatedBy", username));
	}


//	@PostMapping("/saveRemarkForMissingRoad")
//	public ResponseEntity<?> saveRemarkForMissingRoad(@RequestBody Map<String, Object> payload,
//			@RequestHeader(value = "X-User", required = false) String username) {
//
//		String nagarNigam = (String) payload.get("nagarNigam");
//		String roadId = (String) payload.get("road_id");
//
//		if (nagarNigam == null || nagarNigam.isBlank())
//			return ResponseEntity.badRequest().body("nagarNigam required");
//
//		if (roadId == null || roadId.isBlank())
//			return ResponseEntity.badRequest().body("road_id required");
//
//		if (username == null || username.isBlank())
//			username = "mobile_unknown";
//
//		dynamicDataService.saveRemarkForMissingRoad(nagarNigam, roadId, username);
//
//		return ResponseEntity.ok(Map.of("success", true));
//	}




}
