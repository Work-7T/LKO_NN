package com.example.LKO_NN.controller;







import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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
@RequestMapping("/Shahajahanpur")
public class ShahajahanpurController {





	

	@Autowired
	private JdbcTemplate jdbcTemplate;

	
	@Autowired
	private LocationService locationservice;
	private static final Logger logger = LoggerFactory.getLogger(ShahajahanpurController.class);

	
	@GetMapping("/checkapi")
	public String checkapi() {
		return "War Working !";
	}
	
	
	
	
	
	
	
	
	//-----------------------------shahajahanpur road-----------------------------------------------//
	
	   @RequireAuth
	@PostMapping("/getData")
	public ResponseEntity<Map<String, Object>> getData(
	        @RequestParam String column,
	        @RequestParam String value) {

	    Map<String, Object> response = new HashMap<>();

	    try {
	        List<String> allowedColumns = Arrays.asList("condition","category", "material", "ownership", "zone_no", "ward_no", "cus");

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
	                    FROM shahjahanpur_nn.shahjahanpur_road_net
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
	            String sql = "SELECT *, ST_AsText(geom) AS geom_wkt FROM shahjahanpur_nn.shahjahanpur_road_net WHERE " + column + " = ?";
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
	@PostMapping("/getDataByZoneAndFilter")
	public ResponseEntity<Map<String, Object>> getDataByZoneAndFilter(
	        @RequestParam String zone_no,
	        @RequestParam String column,
	        @RequestParam String value) {

	    Map<String, Object> response = new HashMap<>();

	    try {
	        List<String> validColumns = Arrays.asList("zone_no", "condition", "category", "material", "ownership", "cus");

	        if (!validColumns.contains(column.toLowerCase())) {
	            response.put("status", false);
	            response.put("message", "Invalid column name!");
	            response.put("data", new ArrayList<>());
	            return ResponseEntity.badRequest().body(response);
	        }

	        List<Map<String, Object>> roadData;

	        if (Arrays.asList("condition", "category", "material", "ownership").contains(column)) {
	            // ✅ Smart match for multi-value columns (Java 8 compatible)
	            String query = "SELECT *, ST_AsText(geom) AS geom_wkt "
	                    + "FROM shahjahanpur_nn.shahjahanpur_road_net "
	                    + "WHERE zone_no = ? "
	                    + "AND ("
	                    + column + " = ? "
	                    + "OR " + column + " ILIKE ? "
	                    + "OR " + column + " ILIKE ? "
	                    + "OR " + column + " ILIKE ? "
	                    + "OR " + column + " ILIKE ?"
	                    + ")";

	            roadData = jdbcTemplate.queryForList(query,
	                    zone_no,
	                    value,
	                    "%/" + value,
	                    value + "/%",
	                    "%/" + value + "/%",
	                    value);
	        } else {
	            // ✅ Simple query for exact match
	            String query = "SELECT *, ST_AsText(geom) AS geom_wkt FROM shahjahanpur_nn.shahjahanpur_road_net WHERE zone_no = ? AND " + column + " = ?";
	            roadData = jdbcTemplate.queryForList(query, zone_no, value);
	        }

	        response.put("status", true);
	        response.put("message", roadData.isEmpty() ? "No data found for the given Zone and Filter!" : "Data found!");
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
	@PostMapping("/getDataByWardAndFilter")
	public ResponseEntity<Map<String, Object>> getDataByWardAndFilter(
	        @RequestParam String ward_no,
	        @RequestParam String column,
	        @RequestParam String value) {

	    Map<String, Object> response = new HashMap<>();

	    try {
	        List<String> validColumns = Arrays.asList("ward_no", "condition","category", "material", "ownership", "cus");

	        if (!validColumns.contains(column.toLowerCase())) {
	            response.put("status", false);
	            response.put("message", "Invalid column name!");
	            response.put("data", new ArrayList<>());
	            return ResponseEntity.badRequest().body(response);
	        }

	        List<Map<String, Object>> roadData;

	        if (column.equalsIgnoreCase("ward_no")) {
	            // ✅ Smart match for ward_no field where ward_no can be 'ward21/44/53'
	            String query =
	                "SELECT *, ST_AsText(geom) AS geom_wkt " +
	                "FROM shahjahanpur_nn.shahjahanpur_road_net " +
	                "WHERE ( " +
	                "ward_no = ? " +
	                "OR ward_no ILIKE ? " +
	                "OR ward_no ILIKE ? " +
	                "OR ward_no ILIKE ? " +
	                "OR ward_no ILIKE ? " +
	                ")";

	            roadData = jdbcTemplate.queryForList(query,
	                    ward_no,
	                    "%/" + ward_no,
	                    ward_no + "/%",
	                    "%/" + ward_no + "/%",
	                    ward_no);
	        }
	        else if (Arrays.asList("condition", "type", "material", "ownership").contains(column.toLowerCase())) {
	            // ✅ Smart match for multi-value material/condition/type
	            String query =
	                "SELECT *, ST_AsText(geom) AS geom_wkt " +
	                "FROM shahjahanpur_nn.shahjahanpur_road_net " +
	                "WHERE ( " +
	                "ward_no = ? " +
	                "OR ward_no ILIKE ? " +
	                "OR ward_no ILIKE ? " +
	                "OR ward_no ILIKE ? " +
	                "OR ward_no ILIKE ? " +
	                ") " +
	                "AND ( " +
	                column + " = ? " +
	                "OR " + column + " ILIKE ? " +
	                "OR " + column + " ILIKE ? " +
	                "OR " + column + " ILIKE ? " +
	                "OR " + column + " ILIKE ? " +
	                ")";

	            roadData = jdbcTemplate.queryForList(query,
	                    ward_no,
	                    "%/" + ward_no,
	                    ward_no + "/%",
	                    "%/" + ward_no + "/%",
	                    ward_no,
	                    value,
	                    "%/" + value,
	                    value + "/%",
	                    "%/" + value + "/%",
	                    value);
	        }
	        else {
	            // ✅ Simple fallback (exact match for both ward_no and column)
	            String query = "SELECT *, ST_AsText(geom) AS geom_wkt FROM shahjahanpur_nn.shahjahanpur_road_net WHERE ward_no = ? AND " + column + " = ?";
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
	
	   @RequireAuth
	@GetMapping("/getgraveyardName")
	public Map<String, Object>getgraveyardName() {
	    Map<String, Object> map = new HashMap<>();
	    try {
	        List<Map<String, Object>> state = jdbcTemplate.queryForList(
	                "SELECT name,  ST_AsText(geom) as geom_point, address FROM graveyard"); // Corrected column name
	        
	        map.put("status", true);
	        map.put("message", "Data Found!");
	        map.put("data", state);
	        map.put("total_records", state.size());
	    } catch (Exception e) {
	        // Handle any exceptions that occur during the database query
	        map.put("status", false);
	        map.put("message", "Error retrieving data: " + e.getMessage());
	    }
	    return map;
	}
	
	   @RequireAuth
	@GetMapping("/getPark_newName")
	public Map<String, Object> getPark_newName() {
	    Map<String, Object> map = new HashMap<>();
	    try {
	        List<Map<String, Object>> state = jdbcTemplate.queryForList(
	            "SELECT name, ST_AsText(ST_Transform(geom, 4326)) AS geom_point FROM shahjahanpur_nn.park;"
	        );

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

	 

     @RequireAuth
    @GetMapping("/getLocationData")
    public Map<String, Object> getLocationData(@RequestParam("type") String type) {
        String tableName = getTableNameByType(type);
        if (tableName != null) {
        	 return locationservice.getLocationData("shahjahanpur_nn", tableName);// ← this fixes everything
        } else {
            Map<String, Object> errorResponse = Map.of(
                "status", false,
                "message", "Invalid location type requested"
            );
            return errorResponse;
        }
    }

    private String getTableNameByType(String type) {
        // You can map types to actual table names here
        switch (type.toLowerCase()) {
            case "bank":
                return "atm_bank";
            case "bus":
                return "bus_stop";
//            case "charging":
//                return "car_charging";
            case "gov_office":
            	 return "central_govt";
              //  return "central_gov_kanpur";
            case "education":
                return "education";
           case "graveyard":
           return "graveyard";
            case "hospital":
                return "hospital";
            case "hotel":
                return "hotel";
//            case "park":
//                return "park_new";
            case "petrol":
                return "petrol_pump";
            case "post_office":
                return "post_office";
            case "religious":
                return "religious";
//            case "stadium"
//                return "stadium";
            case "state_gov":
                return "state_gov";
//            case "police":
//                return "police_station";
            default:
                return null;  // If type is invalid, return null
        }
    }

   @RequireAuth
@PostMapping("/getAlltypeName")
public Map<String, Object> getAlltypeName() {
    Map<String, Object> map = new HashMap<>();
    List<Map<String, Object>> surveyNumList;
    try {
        // Fetch all records without filtering by priority
        surveyNumList = jdbcTemplate.queryForList(
        		"Select *,ST_AsText(geom) AS geom_wkt FROM  shahjahanpur_nn.shahjahanpur_road_net "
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

	
	//----------------------------------------------------  get all Summary data for ayodhya ------------------------------------------------------------------


   @RequireAuth
@GetMapping("/getTotalZone")
public Map<String, Object> getTotalZone() {
    Map<String, Object> response = new HashMap<>();
    try {
        String sql =
        		
        	    "SELECT " +
        	    " COUNT(DISTINCT zone_no) AS zone_count, " +
        	    " COUNT(DISTINCT ward_no) AS ayo_ward, " +
        	    " SUM(length_km::double precision) AS total_length_km, " +
        	    " COUNT(*) AS total_length_count, " +
        	    " COUNT(CASE WHEN condition = 'Poor' THEN 1 END) AS condition_count_red, " +
        	    " COUNT(CASE WHEN condition = 'Good' THEN 1 END) AS condition_count_green, " +
        	    " COUNT(CASE WHEN condition = 'Moderate' THEN 1 END) AS condition_count_yellow, " +
        	    " COUNT(CASE WHEN material = 'BOE' THEN 1 END) AS count_BOE, " +
        	    " COUNT(CASE WHEN material = 'CC' THEN 1 END) AS count_CC, " +
        	    " COUNT(CASE WHEN material = 'Interlocking' THEN 1 END) AS count_Interlocking, " +
        	    " COUNT(CASE WHEN material = 'Kachcha' THEN 1 END) AS count_Kachcha, " +
        	    " COUNT(CASE WHEN material = 'Bitumen' THEN 1 END) AS count_Bitumen, " +
        	    " COUNT(CASE WHEN ownership = 'SNN' THEN 1 END) AS count_snn, " +
        	    " COUNT(CASE WHEN ownership = 'PWD' THEN 1 END) AS pwd_count, " +
        	    " COUNT(CASE WHEN cus = 'PWD' THEN 1 END) AS count_pwd, " +
        	    " COUNT(CASE WHEN cus = '15th Finance' THEN 1 END) AS count_15th, " +
        	    " COUNT(CASE WHEN cus = 'Vidhayak Nidhi' THEN 1 END) AS count_vn, " +
        	    " COUNT(CASE WHEN cus = 'SFC' THEN 1 END) AS count_cus_sfc, " +
        	    " COUNT(CASE WHEN cus = 'NA' THEN 1 END) AS count_cus_na, " +
        	    " COUNT(CASE WHEN category = 'Local Street' THEN 1 END) AS count_local_street, " +   // <-- FIXED
        	    " COUNT(CASE WHEN category = 'Collector' THEN 1 END) AS count_collector, " +
        	    " COUNT(CASE WHEN category = 'Arterial' THEN 1 END) AS count_arterial, " +
        	    " COUNT(CASE WHEN category = 'Sub Arterial' THEN 1 END) AS count_subarterial " +
        	    "FROM shahjahanpur_nn.shahjahanpur_road_net";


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
/*-------------------------------------------------------  trying to implement in it -----------------------------------------------------------------------------------------*/
	
   @RequireAuth
@GetMapping("/getZoneData")
public Map<String, Object> getZoneData(@RequestParam String zone_no) {
    Map<String, Object> response = new HashMap<>();
    try {
        String sql =
            "SELECT " +
//           
"   COUNT(length_km) AS total_no_of_roads, " +
            " SUM(length_km::double precision) AS total_length_km, " +
            "   COALESCE(SUM(length_km::double precision), 0) AS length_km, " +  // ✅ FIXED LINE
         //   "   COALESCE(SUM(length_km), 0) AS length_km, " +
            "   COUNT(CASE WHEN condition = 'Good' THEN 1 END) AS count_green, " +
            "   COUNT(CASE WHEN condition = 'Poor' THEN 1 END) AS count_red, " +
            "   COUNT(CASE WHEN condition = 'Moderate' THEN 1 END) AS count_yellow, " +
            "   COUNT(CASE WHEN material = 'BOE' THEN 1 END) AS BOE, " +
            "   COUNT(CASE WHEN material = 'CC' THEN 1 END) AS CC, " +
            "   COUNT(CASE WHEN material = 'Interlocking' THEN 1 END) AS Interlocking, " +
            "   COUNT(CASE WHEN material = 'Bitumen' THEN 1 END) AS Bitumen, " +
            "   COUNT(CASE WHEN material = 'Kachcha' THEN 1 END) AS Kachcha, " +
          //  "   COUNT(CASE WHEN ownership = 'NHAI' THEN 1 END) AS NHAI, " +
            "   COUNT(CASE WHEN ownership = 'SNN' THEN 1 END) AS SNN, " +
            "   COUNT(CASE WHEN ownership = 'PWD' THEN 1 END) AS PWD, " +
//            "   COUNT(CASE WHEN ownership = 'Private Roads' THEN 1 END) AS PVT, " +
//            "   COUNT(CASE WHEN ownership = 'KDA' THEN 1 END) AS kda, " +
//            "   COUNT(CASE WHEN ownership = 'Railway' THEN 1 END) AS railway, " +
//            "   COUNT(CASE WHEN ownership = 'Defence' THEN 1 END) AS defence, " +
//            "   COUNT(CASE WHEN ownership = 'Others' THEN 1 END) AS others, " +
//            "   COUNT(CASE WHEN ownership = 'Department Roads' THEN 1 END) AS department, " +
//            "   COUNT(CASE WHEN ownership = 'Institutional Roads' THEN 1 END) AS institutional, " +
            " COUNT(CASE WHEN cus = 'PWD' THEN 1 END) AS count_pwd, " +
            " COUNT(CASE WHEN cus = '15th Finance' THEN 1 END) AS count_finance15th, " +
            " COUNT(CASE WHEN cus = 'Vidhayak Nidhi' THEN 1 END) AS count_vn, " +
            " COUNT(CASE WHEN cus = 'SFC' THEN 1 END) AS count_sfc, " +
            " COUNT(CASE WHEN cus = 'NA' THEN 1 END) AS count_na, " +
            " COUNT(CASE WHEN category = 'Local Street' THEN 1 END) AS count_local_street, " +
            " COUNT(CASE WHEN category = 'Collector' THEN 1 END) AS count_collector, " +
//            " COUNT(CASE WHEN category = 'Expressway' THEN 1 END) AS count_expressway, " +
            " COUNT(CASE WHEN category = 'Arterial' THEN 1 END) AS count_arterial, " +
            " COUNT(CASE WHEN category = 'Sub Arterial' THEN 1 END) AS count_subarterial " +

            "FROM shahjahanpur_nn.shahjahanpur_road_net " +
        "WHERE zone_no = ?";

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
        String sql = 
            "SELECT " +
//            "   COUNT(CASE WHEN type = 'Major' THEN 1 END) AS total_major_sum, " +
//            "   COUNT(CASE WHEN type = 'Minor' THEN 1 END) AS total_minor_sum, " +
            "   COUNT(length_km) AS total_no_of_roads, " +
            "   COALESCE(SUM(length_km), 0) AS length_km, " +
        //    "   COALESCE(SUM(length_km), 0) AS length_km, " +
            "   COUNT(CASE WHEN condition = 'Good' THEN 1 END) AS count_green, " +
            "   COUNT(CASE WHEN condition = 'Poor' THEN 1 END) AS count_red, " +
            "   COUNT(CASE WHEN condition = 'Moderate' THEN 1 END) AS count_yellow, " +
            "   COUNT(CASE WHEN material = 'BOE' THEN 1 END) AS BOE, " +
            "   COUNT(CASE WHEN material = 'CC' THEN 1 END) AS CC, " +
            "   COUNT(CASE WHEN material = 'Interlocking' THEN 1 END) AS Interlocking, " +
            "   COUNT(CASE WHEN material = 'Bitumen' THEN 1 END) AS Bitumen, " +
            "   COUNT(CASE WHEN material = 'Kachcha' THEN 1 END) AS Kachcha, " +
         //   "   COUNT(CASE WHEN ownership = 'NHAI' THEN 1 END) AS NHAI, " +
            "   COUNT(CASE WHEN ownership = 'SNN' THEN 1 END) AS SNN, " +
            "   COUNT(CASE WHEN ownership = 'PWD' THEN 1 END) AS PWD, " +
//            "   COUNT(CASE WHEN ownership = 'PVT' THEN 1 END) AS PVT, " +
//            "   COUNT(CASE WHEN ownership = 'KDA' THEN 1 END) AS kda, " +
//            "   COUNT(CASE WHEN ownership = 'Railway' THEN 1 END) AS railway, " +
//            "   COUNT(CASE WHEN ownership = 'Defence' THEN 1 END) AS defence, " +
//            "   COUNT(CASE WHEN ownership = 'Others' THEN 1 END) AS others, " +
//            "   COUNT(CASE WHEN ownership = 'Department Roads' THEN 1 END) AS department, " +
//            "   COUNT(CASE WHEN ownership = 'Institutional Roads' THEN 1 END) AS institutional, " +
            "   COUNT(CASE WHEN cus = 'PWD' THEN 1 END) AS count_pwd, " +
            "   COUNT(CASE WHEN cus = '15th Finance' THEN 1 END) AS count_finance15th, " +
            "   COUNT(CASE WHEN cus = 'Vidhayak Nidhi' THEN 1 END) AS count_vn, " +
            "   COUNT(CASE WHEN cus = 'SFC' THEN 1 END) AS count_sfc, " +
            "   COUNT(CASE WHEN cus = 'NA' THEN 1 END) AS count_na, " +
            " COUNT(CASE WHEN category = 'Local Street' THEN 1 END) AS count_local_street, " +
            " COUNT(CASE WHEN category = 'Collector' THEN 1 END) AS count_collector, " +
//            " COUNT(CASE WHEN category = 'Expressway' THEN 1 END) AS count_expressway, " +
            " COUNT(CASE WHEN category = 'Arterial' THEN 1 END) AS count_arterial, " +
            " COUNT(CASE WHEN category = 'Sub Arterial' THEN 1 END) AS count_subarterial " +
            "FROM shahjahanpur_nn.shahjahanpur_road_net " +
            "WHERE zone_no = ? AND ward_no = ?";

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
@GetMapping("/getWardsForZone")
public Map<String, Object> getWardsForZone(@RequestParam String zone_no) {
    Map<String, Object> map = new HashMap<>();
    List<Map<String, Object>> ward_list;
    try {
        // Query to fetch wards based on zone_no
        String sql = "SELECT DISTINCT ward_no FROM shahjahanpur_nn.shahjahanpur_road_net WHERE zone_no = ?";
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
            String sql = "SELECT DISTINCT zone_no FROM shahjahanpur_nn.shahjahanpur_road_net ORDER BY zone_no ASC"; // Assuming "zones" table stores zone data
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
	
	
	
	
	//----------------------------------------------------------  ZoneBoundary  --------------------------------------------------------------------------------
	
		   @RequireAuth
		@GetMapping("/getZoneBoundary")
		public ResponseEntity<Map<String, Object>> getZoneBoundary(@RequestParam String zone_no) {
		    Map<String, Object> response = new HashMap<>();
		    try {
		        String sql = "SELECT ST_AsGeoJSON(geom) AS geometry FROM shahjahanpur_nn.shahajahanpur_zone_boundary WHERE zone_no = ?";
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
		
		//----------------------------------------------------------- Ward Boundary ----------------------------------------------------------------------------------------
		
		   @RequireAuth
		@GetMapping("/getWardBoundary")
		public ResponseEntity<Map<String, Object>> getWardBoundary(@RequestParam String ward_no) {
		    Map<String, Object> response = new HashMap<>();
		    try {
		        String sql = "SELECT ST_AsGeoJSON(geom) AS geometry FROM shahjahanpur_nn.shahajahanpur_ward_boundary WHERE ward_no = ?";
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

	
		//--------------------------------------------------------- Road with Bank and ATM -----------------------------------------------------------------------------------------------
			
			

	
	
}
		