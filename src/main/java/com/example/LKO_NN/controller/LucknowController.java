package com.example.LKO_NN.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.LKO_NN.security.RequireAuth;
import com.example.LKO_NN.service.LocationService;





@RestController
@RequestMapping("/Lucknow")
public class LucknowController {

	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	@Autowired
	private LocationService locationservice;

	private static final Logger logger = LoggerFactory.getLogger(LucknowController.class);


	@GetMapping("/checkapi")
	public String checkapi() {
		return "War Working !";
	}

	

	
    // ----------------------------- 🟢 CACHED: Park data -----------------------------
	@RequireAuth
    @Cacheable(value = "parks", key = "'park_all'")
    @GetMapping("/getPark_newName")
    public Map<String, Object> getPark_newName() {
        Map<String, Object> map = new HashMap<>();
        try {
            List<Map<String, Object>> state = jdbcTemplate.queryForList(
                    "SELECT name, ST_AsText(ST_Transform(geom, 4326)) AS geom_point FROM public.park;"
            );

            map.put("status", true);
            map.put("message", state.isEmpty() ? "No Data Found!" : "Data Found!");
            map.put("data", state);
            map.put("total_records", state.size());

        } catch (Exception e) {
            map.put("status", false);
            map.put("message", "Error retrieving data: " + e.getMessage());
            map.put("data", new ArrayList<>());
            map.put("total_records", 0);
        }
        return map;
    }




    
 // ----------------------------- 🟢 CACHED: Location data -----------------------------
	@RequireAuth
    @Cacheable(value = "location", key = "#type")
    @GetMapping("/getLocationData")
    public Map<String, Object> getLocationData(@RequestParam("type") String type) {
        String tableName = getTableNameByType(type);
        if (tableName != null) {
            return locationservice.getLocationData("public", tableName);
        } else {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", false);
            errorResponse.put("message", "Invalid location type requested");
            return errorResponse;
        }
    }

    private String getTableNameByType(String type) {
        switch (type.toLowerCase()) {
            case "bank": return "atm_bank";
            case "bus": return "bus_stop";
            case "central_gov": return "central_gov";
            case "education": return "education";
            case "graveyard": return "graveyard";
            case "hospital": return "hospital";
            case "hotel": return "hotel";
            case "petrol": return "petrol_pump";
            case "post_office": return "post_office";
            case "religious": return "religious";
            case "stadium": return "stadium";
            case "state_gov": return "state_gov";
            default: return null;
        }
    }



	
	
	// -------------------------------------------------Lucknow road-----------------------------------------------------------------------------------------------------------------//
    @RequireAuth
 /*//   @CrossOrigin(origins = "*")
	@PostMapping("/getData")
	public ResponseEntity<Map<String, Object>> getData(
	        @RequestParam String column,
	        @RequestParam String value,
	        @RequestParam(defaultValue = "0") int page,      // :point_left: for pagination
	        @RequestParam(defaultValue = "10000") int size    // :point_left: rows per page
	) {
	    Map<String, Object> response = new HashMap<>();
	    try {
	        List<String> allowedColumns = Arrays.asList(
	                "condition", "category", "material", "ownership",
	                "zone_no", "ward_no", "cus"
	        );
	        if (!allowedColumns.contains(column.toLowerCase())) {
	            response.put("status", false);
	            response.put("message", "Invalid column name.");
	            response.put("data", new ArrayList<>());
	            return ResponseEntity.badRequest().body(response);
	        }
	        value = value.trim();
	        if (page < 0) page = 0;
	        if (size <= 0 || size > 50000) size = 10000; // prevent overload
	        int offset = page * size;
	        List<Map<String, Object>> roadData;
	        String countSql;
	        int totalRecords;
	        // :brain: COUNT total first (for progress indicator)
	        countSql = "SELECT COUNT(*) FROM lucknow_road_net WHERE " + column + " = ?";
	        if (column.equalsIgnoreCase("ward_no") || column.equalsIgnoreCase("material")) {
	            countSql = "SELECT COUNT(*) FROM lucknow_road_net WHERE " + column +
	                    " = ? OR " + column + " ILIKE ? OR " + column + " ILIKE ? OR " +
	                    column + " ILIKE ? OR " + column + " ILIKE ?";
	            totalRecords = jdbcTemplate.queryForObject(countSql, Integer.class,
	                    value, "%/" + value, value + "/%", "%/" + value + "/%", value);
	        } else {
	            totalRecords = jdbcTemplate.queryForObject(countSql, Integer.class, value);
	        }
	        // :jigsaw: Fetch paginated results
	        if (column.equalsIgnoreCase("ward_no") || column.equalsIgnoreCase("material")) {
	            String sql = "SELECT gis_id, road_id, zone_no, zone_name, ward_name, ward_no, road_name, category, condition, " +
	                    "material, ownership, cus, yoc, length_km, carriage_w, rowcls, row_meter " +
	                    "FROM lucknow_road_net " +
	                    "WHERE " + column + " = ? " +
	                    "OR " + column + " ILIKE ? " +
	                    "OR " + column + " ILIKE ? " +
	                    "OR " + column + " ILIKE ? " +
	                    "OR " + column + " ILIKE ? " +
	                    "LIMIT ? OFFSET ?";
	            roadData = jdbcTemplate.queryForList(sql,
	                    value, "%/" + value, value + "/%", "%/" + value + "/%", value, size, offset);
	        } else {
	            String sql = "SELECT gis_id, road_id, zone_no, zone_name, ward_name, ward_no, road_name, category, condition, " +
	                    "material, ownership, cus, yoc, length_km, carriage_w, rowcls, row_meter " +
	                    "FROM public.lucknow_road_net WHERE " + column + " = ? LIMIT ? OFFSET ?";
	            roadData = jdbcTemplate.queryForList(sql, value, size, offset);
	        }
	        // :receipt: Build response
	        response.put("status", true);
	        response.put("message", roadData.isEmpty() ? "Data not available!" : "Data Found!");
	        response.put("data", roadData);
	        response.put("page", page);
	        response.put("size", size);
	        response.put("total_records", totalRecords);
	        response.put("hasMore", (offset + roadData.size()) < totalRecords);
	        return ResponseEntity.ok(response);
	    } catch (Exception e) {
	        e.printStackTrace();
	        response.put("status", false);
	        response.put("message", "Error: " + e.getMessage());
	        response.put("data", new ArrayList<>());
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}
    */
    @CrossOrigin(origins = "*")
	@PostMapping("/getData")
	public ResponseEntity<Map<String, Object>> getData(
	        @RequestParam String column,
	        @RequestParam String value) {

	    Map<String, Object> response = new HashMap<>();

	    try {
	        List<String> allowedColumns = Arrays.asList("condition","category", "material", "ownership", "zone_no", "ward_no", "cus","cus_class");

	        if (!allowedColumns.contains(column)) {
	            response.put("status", false);
	            response.put("message", "Invalid column name.");
	            response.put("data", new ArrayList<>());
	            return ResponseEntity.badRequest().body(response);
	        }

	        List<Map<String, Object>> roadData;

	        if (column.equals("ward_no") || column.equals("material")) {
	            // ✅ Enhanced query for multi-value fields (ward_no and material)
	            String sql = String.format("""
	                    SELECT *, ST_AsText(geom) AS geom_wkt 
	                    FROM public.lucknow_road_net
	                    WHERE %s = ? 
	                       OR %s ILIKE ? 
	                       OR %s ILIKE ? 
	                       OR %s ILIKE ? 
	                       OR %s ILIKE ?
	                    """, column, column, column, column, column);

	            roadData = jdbcTemplate.queryForList(sql,
	                    value,
	                    "%/" + value,
	                    value + "/%",
	                    "%/" + value + "/%",
	                    value);

	        } else {
	            // ✅ Standard query for other columns
	            String sql = "SELECT *, ST_AsText(geom) AS geom_wkt FROM public.lucknow_road_net WHERE " + column + " = ?";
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
  /*  @CrossOrigin(origins = "*")
    @Cacheable(value = "dataByColumn", key = "#column + '_' + #value")
    @PostMapping("/getData")
    public ResponseEntity<Map<String, Object>> getData(@RequestParam String column, @RequestParam String value) {

        Map<String, Object> response = new HashMap<>();

        try {
            List<String> allowedColumns = Arrays.asList(
                "condition", "category", "material", "ownership", "zone_no", "ward_no", "cus", "cus_class"
            );

            if (!allowedColumns.contains(column.toLowerCase())) {
                response.put("status", false);
                response.put("message", "Invalid column name.");
                response.put("data", new ArrayList<>());
                return ResponseEntity.badRequest().body(response);
            }

            List<Map<String, Object>> roadData;

            if (column.equalsIgnoreCase("ward_no") || column.equalsIgnoreCase("material")) {
                // ✅ Multi-value match logic
                String sql = "SELECT *, ST_AsText(geom) AS geom_wkt " +
                             "FROM lucknow_road_net " +
                             "WHERE " + column + " = ? " +
                             "OR " + column + " ILIKE ? " +
                             "OR " + column + " ILIKE ? " +
                             "OR " + column + " ILIKE ? " +
                             "OR " + column + " ILIKE ?";
                roadData = jdbcTemplate.queryForList(sql, value, "%/" + value, value + "/%", "%/" + value + "/%", value);

            } else {
                // ✅ Simple exact match
                String sql = "SELECT *, ST_AsText(geom) AS geom_wkt FROM lucknow_road_net WHERE " + column + " = ?";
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
*/


    @RequireAuth
	//@CrossOrigin(origins = "*")
	@Cacheable(value = "zoneFilterData", key = "#zone_no + '_' + #column + '_' + #value")
	@PostMapping("/getDataByZoneAndFilter")
	public ResponseEntity<Map<String, Object>> getDataByZoneAndFilter(
	        @RequestParam String zone_no,
	        @RequestParam String column,
	        @RequestParam String value) {

	    Map<String, Object> response = new HashMap<>();

	    try {
	        List<String> validColumns = Arrays.asList(
	                "zone_no", "condition", "category", "material", "ownership", "cus", "cus_class"
	        );

	        if (!validColumns.contains(column.toLowerCase())) {
	            response.put("status", false);
	            response.put("message", "Invalid column name!");
	            response.put("data", new ArrayList<>());
	            return ResponseEntity.badRequest().body(response);
	        }

	        List<Map<String, Object>> roadData;

	        if (Arrays.asList("condition", "type", "material", "ownership").contains(column.toLowerCase())) {
	            // ✅ Smart match for multi-value columns
	            String query = "SELECT *, ST_AsText(geom) AS geom_wkt FROM public.lucknow_road_net "
	                    + "WHERE zone_no = ? AND ("
	                    + column + " = ? OR " + column + " ILIKE ? OR " + column + " ILIKE ? "
	                    + "OR " + column + " ILIKE ? OR " + column + " ILIKE ?)";
	            roadData = jdbcTemplate.queryForList(query, zone_no, value, "%/" + value, value + "/%",
	                    "%/" + value + "/%", value);
	        } else {
	            // ✅ Simple query for exact match
	            String query = "SELECT *, ST_AsText(geom) AS geom_wkt FROM public.lucknow_road_net "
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



    @RequireAuth
	//@CrossOrigin(origins = "*")
	@Cacheable(value = "wardFilterData", key = "#ward_no + '_' + #column + '_' + #value")
	@PostMapping("/getDataByWardAndFilter")
	public ResponseEntity<Map<String, Object>> getDataByWardAndFilter(
	        @RequestParam String ward_no,
	        @RequestParam String column,
	        @RequestParam String value) {

	    Map<String, Object> response = new HashMap<>();

	    try {
	        List<String> validColumns = Arrays.asList(
	                "ward_no", "condition", "material", "ownership", "category", "cus", "cus_class"
	        );

	        if (!validColumns.contains(column.toLowerCase())) {
	            response.put("status", false);
	            response.put("message", "Invalid column name!");
	            response.put("data", new ArrayList<>());
	            return ResponseEntity.badRequest().body(response);
	        }

	        List<Map<String, Object>> roadData;

	        if (column.equalsIgnoreCase("ward_no")) {
	            String query = "SELECT *, ST_AsText(geom) AS geom_wkt FROM lucknow_road_net WHERE ( "
	                    + "ward_no = ? OR ward_no ILIKE ? OR ward_no ILIKE ? OR ward_no ILIKE ? OR ward_no ILIKE ? )";
	            roadData = jdbcTemplate.queryForList(query, ward_no, "%/" + ward_no, ward_no + "/%",
	                    "%/" + ward_no + "/%", ward_no);

	        } else if (Arrays.asList("condition", "type", "material", "ownership").contains(column.toLowerCase())) {
	            String query = "SELECT *, ST_AsText(geom) AS geom_wkt FROM lucknow_road_net WHERE ( "
	                    + "ward_no = ? OR ward_no ILIKE ? OR ward_no ILIKE ? OR ward_no ILIKE ? OR ward_no ILIKE ? ) "
	                    + "AND ( " + column + " = ? OR " + column + " ILIKE ? OR " + column + " ILIKE ? OR "
	                    + column + " ILIKE ? OR " + column + " ILIKE ? )";
	            roadData = jdbcTemplate.queryForList(query, ward_no, "%/" + ward_no, ward_no + "/%",
	                    "%/" + ward_no + "/%", ward_no, value, "%/" + value, value + "/%",
	                    "%/" + value + "/%", value);

	        } else {
	            String query = "SELECT *, ST_AsText(geom) AS geom_wkt FROM lucknow_road_net WHERE ward_no = ? AND "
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

	
	

    @RequireAuth
	//@CrossOrigin(origins = "*")
	@Cacheable(value = "allTypeName", key = "'lucknow_all_types'")
	@PostMapping("/getAlltypeName")
	public Map<String, Object> getAlltypeName() {
	    Map<String, Object> map = new HashMap<>();
	    List<Map<String, Object>> surveyNumList;
	    try {
	        // Fetch all records (cached after first run)
	        surveyNumList = jdbcTemplate.queryForList(
	            "SELECT *, ST_AsText(geom) AS geom_wkt FROM public.lucknow_road_net"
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


	// ---------------------------------------------------- get all Summary data for  ------------------------------------------------------------------

    @RequireAuth
	//@CrossOrigin(origins = "*")
	@Cacheable(value = "totalZoneData", key = "'lucknow_total'")
	@GetMapping("/getTotalZone")
	public Map<String, Object> getTotalZone() {
	    Map<String, Object> response = new HashMap<>();
	    try {
	        String sql = "SELECT "
	                + "COUNT(DISTINCT zone_no) AS zone_count, "
	                + "COUNT(DISTINCT ward_no) AS lko_ward, "
	                + "SUM(length_km) AS total_length_km, "
	                + "COUNT(*) AS total_length_count, "
	                + "COUNT(CASE WHEN condition = 'Poor' THEN 1 END) AS condition_count_red, "
	                + "COUNT(CASE WHEN condition = 'Good' THEN 1 END) AS condition_count_green, "
	                + "COUNT(CASE WHEN condition = 'Moderate' THEN 1 END) AS condition_count_yellow, "
	                + "COUNT(CASE WHEN material = 'BOE' THEN 1 END) AS count_boe, "
	                + "COUNT(CASE WHEN material = 'CC' THEN 1 END) AS count_cc, "
	                + "COUNT(CASE WHEN material = 'Interlocking' THEN 1 END) AS count_interlocking, "
	                + "COUNT(CASE WHEN material = 'Kachcha' THEN 1 END) AS count_kachcha, "
	                + "COUNT(CASE WHEN material = 'Bitumen' THEN 1 END) AS count_bitumen, "
	                + "COUNT(CASE WHEN material = 'Stone' THEN 1 END) AS count_stone, "
	                + "COUNT(CASE WHEN ownership = 'LNN' THEN 1 END) AS count_lnn, "
	                + "COUNT(CASE WHEN ownership = 'PWD' THEN 1 END) AS count_pwd, "
	                + "COUNT(CASE WHEN ownership = 'Railway' THEN 1 END) AS count_railway, "
	                + "COUNT(CASE WHEN ownership = 'Private' THEN 1 END) AS count_pvt, "
	                + "COUNT(CASE WHEN ownership = 'NHAI' THEN 1 END) AS count_nhai, "
	                + "COUNT(CASE WHEN ownership = 'Development Authority' THEN 1 END) AS count_lda, "
	                + "COUNT(CASE WHEN ownership = 'Defence' THEN 1 END) AS count_defence, "
	                + "COUNT(CASE WHEN ownership = 'C.M Grid' THEN 1 END) AS count_grid, "
	                + "COUNT(CASE WHEN ownership = 'Department Roads' THEN 1 END) AS count_department, "
	                + "COUNT(CASE WHEN ownership = 'Institutional Road' THEN 1 END) AS count_institutional, "
	                + "COUNT(CASE WHEN cus = '14th Finance' THEN 1 END) AS count_14th, "
	                + "COUNT(CASE WHEN cus = '15th Finance' THEN 1 END) AS count_15th, "
	                + "COUNT(CASE WHEN cus = 'Nagar Nigam Nidhi' THEN 1 END) AS count_nnn, "
	                + "COUNT(CASE WHEN cus = 'PWD' THEN 1 END) AS count_cus_pwd, "
	                + "COUNT(CASE WHEN cus = 'Private' THEN 1 END) AS count_cus_pvt, "
	                + "COUNT(CASE WHEN cus = 'Duda' THEN 1 END) AS count_cus_duda, "
	                + "COUNT(CASE WHEN cus = 'LDA' THEN 1 END) AS count_cus_lda, "
	                + "COUNT(CASE WHEN cus = 'NA' THEN 1 END) AS count_cus_na, "
	                + "COUNT(CASE WHEN cus = 'Railway' THEN 1 END) AS count_cus_railway, "
	                + "COUNT(CASE WHEN cus_class = 'Others' THEN 1 END) AS count_cus_others, "
	                + "COUNT(CASE WHEN category = 'Local Street' THEN 1 END) AS count_local_street, "
	                + "COUNT(CASE WHEN category = 'Collector' THEN 1 END) AS count_collector, "
	                + "COUNT(CASE WHEN category = 'Arterial' THEN 1 END) AS count_arterial, "
	                + "COUNT(CASE WHEN category = 'Sub Arterial' THEN 1 END) AS count_subarterial "
	                + "FROM public.lucknow_road_net";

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


	
   @RequireAuth
	@Cacheable(value = "zoneData", key = "#zone_no")
	@GetMapping("/getZoneData")
	public Map<String, Object> getZoneData(@RequestParam String zone_no) {
	    Map<String, Object> response = new HashMap<>();
	    try {
	        String sql = "SELECT "
	                + "COUNT(length_km) AS total_no_of_roads, "
	                + "COALESCE(SUM(length_km), 0) AS length_km, "
	                + "COUNT(CASE WHEN condition = 'Good' THEN 1 END) AS count_green, "
	                + "COUNT(CASE WHEN condition = 'Poor' THEN 1 END) AS count_red, "
	                + "COUNT(CASE WHEN condition = 'Moderate' THEN 1 END) AS count_yellow, "
	                + "COUNT(CASE WHEN condition = 'NA' THEN 1 END) AS count_na, "
	                + "COUNT(CASE WHEN material = 'BOE' THEN 1 END) AS count_boe, "
	                + "COUNT(CASE WHEN material = 'CC' THEN 1 END) AS count_cc, "
	                + "COUNT(CASE WHEN material = 'Interlocking' THEN 1 END) AS count_interlocking, "
	                + "COUNT(CASE WHEN material = 'Kachcha' THEN 1 END) AS count_kachcha, "
	                + "COUNT(CASE WHEN material = 'Bitumen' THEN 1 END) AS count_bitumen, "
	                + "COUNT(CASE WHEN material = 'Stone' THEN 1 END) AS count_stone, "
	                + "COUNT(CASE WHEN ownership = 'LNN' THEN 1 END) AS count_lnn, "
	                + "COUNT(CASE WHEN ownership = 'PWD' THEN 1 END) AS count_pwd, "
	                + "COUNT(CASE WHEN ownership = 'Railway' THEN 1 END) AS count_railway, "
	                + "COUNT(CASE WHEN ownership = 'Private' THEN 1 END) AS count_pvt, "
	                + "COUNT(CASE WHEN ownership = 'NHAI' THEN 1 END) AS count_nhai, "
	                + "COUNT(CASE WHEN ownership = 'Development Authority' THEN 1 END) AS count_lda, "
	                + "COUNT(CASE WHEN ownership = 'Defence' THEN 1 END) AS count_defence, "
	                + "COUNT(CASE WHEN ownership = 'C.M Grid' THEN 1 END) AS count_grid, "
	                + "COUNT(CASE WHEN ownership = 'Department Roads' THEN 1 END) AS count_department, "
	                + "COUNT(CASE WHEN ownership = 'Institutional Road' THEN 1 END) AS count_institutional, "
	                + "COUNT(CASE WHEN cus = '14th Finance' THEN 1 END) AS count_14th, "
	                + "COUNT(CASE WHEN cus = '15th Finance' THEN 1 END) AS count_15th, "
	                + "COUNT(CASE WHEN cus = 'Nagar Nigam Nidhi' THEN 1 END) AS count_nnn, "
	                + "COUNT(CASE WHEN cus = 'PWD' THEN 1 END) AS count_cus_pwd, "
	                + "COUNT(CASE WHEN cus = 'Private' THEN 1 END) AS count_cus_pvt, "
	                + "COUNT(CASE WHEN cus = 'Duda' THEN 1 END) AS count_cus_duda, "
	                + "COUNT(CASE WHEN cus = 'LDA' THEN 1 END) AS count_cus_lda, "
	                + "COUNT(CASE WHEN cus = 'NA' THEN 1 END) AS count_cus_na, "
	                + "COUNT(CASE WHEN cus = 'Railway' THEN 1 END) AS count_cus_railway, "
	                + "COUNT(CASE WHEN cus_class = 'Others' THEN 1 END) AS count_cus_others, "
	                + "COUNT(CASE WHEN category = 'Local Street' THEN 1 END) AS count_local_street, "
	                + "COUNT(CASE WHEN category = 'Collector' THEN 1 END) AS count_collector, "
	                + "COUNT(CASE WHEN category = 'Arterial' THEN 1 END) AS count_arterial, "
	                + "COUNT(CASE WHEN category = 'Sub Arterial' THEN 1 END) AS count_subarterial "
	                + "FROM public.lucknow_road_net WHERE zone_no = ?";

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
	@Cacheable(value = "zoneWardData", key = "#zone_no + '_' + #ward_no")
	@GetMapping("/getZoneWardData")
	public Map<String, Object> getZoneWardData(@RequestParam String zone_no, @RequestParam String ward_no) {
	    Map<String, Object> response = new HashMap<>();
	    try {
	        String sql = "SELECT "
	                + "COUNT(length_km) AS total_no_of_roads, "
	                + "COALESCE(SUM(length_km), 0) AS length_km, "
	                + "COUNT(CASE WHEN condition = 'Good' THEN 1 END) AS count_green, "
	                + "COUNT(CASE WHEN condition = 'Poor' THEN 1 END) AS count_red, "
	                + "COUNT(CASE WHEN condition = 'Moderate' THEN 1 END) AS count_yellow, "
	                + "COUNT(CASE WHEN condition = 'NA' THEN 1 END) AS count_na, "
	                + "COUNT(CASE WHEN material = 'BOE' THEN 1 END) AS count_boe, "
	                + "COUNT(CASE WHEN material = 'CC' THEN 1 END) AS count_cc, "
	                + "COUNT(CASE WHEN material = 'Interlocking' THEN 1 END) AS count_interlocking, "
	                + "COUNT(CASE WHEN material = 'Kachcha' THEN 1 END) AS count_kachcha, "
	                + "COUNT(CASE WHEN material = 'Bitumen' THEN 1 END) AS count_bitumen, "
	                + "COUNT(CASE WHEN material = 'Stone' THEN 1 END) AS count_stone, "
	                + "COUNT(CASE WHEN material = 'Cobalt Stone' THEN 1 END) AS count_cobalt_stone, "
	                + "COUNT(CASE WHEN ownership = 'LNN' THEN 1 END) AS count_lnn, "
	                + "COUNT(CASE WHEN ownership = 'PWD' THEN 1 END) AS count_pwd, "
	                + "COUNT(CASE WHEN ownership = 'Railway' THEN 1 END) AS count_railway, "
	                + "COUNT(CASE WHEN ownership = 'Private' THEN 1 END) AS count_pvt, "
	                + "COUNT(CASE WHEN ownership = 'NHAI' THEN 1 END) AS count_nhai, "
	                + "COUNT(CASE WHEN ownership = 'Development Authority' THEN 1 END) AS count_lda, "
	                + "COUNT(CASE WHEN ownership = 'Defence' THEN 1 END) AS count_defence, "
	                + "COUNT(CASE WHEN ownership = 'C.M Grid' THEN 1 END) AS count_grid, "
	                + "COUNT(CASE WHEN ownership = 'Department Roads' THEN 1 END) AS count_department, "
	                + "COUNT(CASE WHEN ownership = 'Institutional Road' THEN 1 END) AS count_institutional, "
	                + "COUNT(CASE WHEN cus = '14th Finance' THEN 1 END) AS count_14th, "
	                + "COUNT(CASE WHEN cus = '15th Finance' THEN 1 END) AS count_15th, "
	                + "COUNT(CASE WHEN cus = 'Nagar Nigam Nidhi' THEN 1 END) AS count_nnn, "
	                + "COUNT(CASE WHEN cus = 'PWD' THEN 1 END) AS count_cus_pwd, "
	                + "COUNT(CASE WHEN cus = 'Private' THEN 1 END) AS count_cus_pvt, "
	                + "COUNT(CASE WHEN cus = 'Duda' THEN 1 END) AS count_cus_duda, "
	                + "COUNT(CASE WHEN cus = 'LDA' THEN 1 END) AS count_cus_lda, "
	                + "COUNT(CASE WHEN cus = 'NA' THEN 1 END) AS count_cus_na, "
	                + "COUNT(CASE WHEN cus = 'Railway' THEN 1 END) AS count_cus_railway, "
	                + "COUNT(CASE WHEN cus_class = 'Others' THEN 1 END) AS count_cus_others, "
	                + "COUNT(CASE WHEN category = 'Local Street' THEN 1 END) AS count_local_street, "
	                + "COUNT(CASE WHEN category = 'Collector' THEN 1 END) AS count_collector, "
	                + "COUNT(CASE WHEN category = 'Arterial' THEN 1 END) AS count_arterial, "
	                + "COUNT(CASE WHEN category = 'Sub Arterial' THEN 1 END) AS count_subarterial "
	                + "FROM public.lucknow_road_net WHERE zone_no = ? AND ward_no = ?";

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

	
    @RequireAuth
	@Cacheable(value = "wardList", key = "#zone_no")
	@GetMapping("/getWardsForZone")
	public Map<String, Object> getWardsForZone(@RequestParam String zone_no) {
	    Map<String, Object> map = new HashMap<>();
	    List<Map<String, Object>> ward_list;
	    try {
	        // Query to fetch wards based on zone_no
	        String sql = "SELECT DISTINCT ward_no FROM lucknow_road_net WHERE zone_no = ?";
	        // Execute the query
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


	
    @RequireAuth
	@Cacheable(value = "zoneList", key = "'all_zones'")
	@GetMapping("/getZones")
	public Map<String, Object> getZones() {
	    Map<String, Object> response = new HashMap<>();
	    List<Map<String, Object>> zones;
	    try {
	        String sql = "SELECT DISTINCT zone_no FROM lucknow_road_net ORDER BY zone_no ASC";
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


	// ---------------------------------------------------------- ZoneBoundary--------------------------------------------------------------------------------------------------------

	
    @RequireAuth
	@Cacheable(value = "zoneBoundaries", key = "#zone_no")
	@GetMapping("/getZoneBoundary")
	public ResponseEntity<Map<String, Object>> getZoneBoundary(@RequestParam String zone_no) {
	    Map<String, Object> response = new HashMap<>();
	    try {
	        String sql = "SELECT ST_AsGeoJSON(geom) AS geometry FROM lucknow_zone_boundary WHERE zone_no = ?";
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


	// ----------------------------------------------------------- Ward Boundary -------------------------------------------------------------------------------------------------------------

	
	// ----------------------------- 🟢 CACHED: Ward Boundary -----------------------------
    @RequireAuth
    @Cacheable(value = "boundaries", key = "'ward_' + #ward_no")
    @GetMapping("/getWardBoundary")
    public ResponseEntity<Map<String, Object>> getWardBoundary(@RequestParam String ward_no) {
        Map<String, Object> response = new HashMap<>();
        try {
            String sql = "SELECT ST_AsGeoJSON(geom) AS geometry FROM lucknow_ward_boundary WHERE ward_no = ?";
            Map<String, Object> result = jdbcTemplate.queryForMap(sql, ward_no);
            response.put("status", true);
            response.put("geometry", result.get("geometry"));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

	/*-----------------------------Scoring Data------------------------------------------------*/

	
    @RequireAuth
    @Cacheable(value = "priorityData", key = "#priority")
    @PostMapping("/getPriorityLko")
    public Map<String, Object> getFirstName(@RequestParam String priority) {
        Map<String, Object> map = new HashMap<>();

        try {
            List<Map<String, Object>> survey_num_list = jdbcTemplate.queryForList(
                "SELECT *, ST_AsText(geom) AS geom_wkt FROM public.score WHERE priority = ?", priority
            );

            if (survey_num_list == null || survey_num_list.isEmpty()) {
                map.put("status", true);
                map.put("message", "Data not available!");
                map.put("data", survey_num_list);
                map.put("total_records", 0);
            } else {
                map.put("status", true);
                map.put("message", "Data Found!");
                map.put("data", survey_num_list);
                map.put("total_records", survey_num_list.size());
            }

        } catch (Exception e) {
            map.put("status", false);
            map.put("message", "Error retrieving data: " + e.getLocalizedMessage());
            map.put("data", new ArrayList<>());
            map.put("total_records", 0);
        }

        return map;
    }


}
