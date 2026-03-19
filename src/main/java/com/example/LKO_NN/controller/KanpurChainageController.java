package com.example.LKO_NN.controller;







import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
//import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
//import com.example.Kanpur_chainage.service.LocationService;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.jsonwebtoken.lang.Collections;

import com.example.LKO_NN.dto.PatchRequest;
//import com.example.Kanpur_chainage.model.PatchResponse;

import com.example.LKO_NN.dto.GroupedPatchesResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;


import org.springframework.util.MultiValueMap;

import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;

import com.example.LKO_NN.entity.Patch;
import com.example.LKO_NN.service.PatchService;





@RestController
@RequestMapping("/KanpurChainage")

public class KanpurChainageController {

	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	
	
	
	 @Autowired
	    private RestTemplate restTemplate;   // ✅ ADD THIS

	private static final Logger logger = LoggerFactory.getLogger(KanpurChainageController.class);
	private static final String SCHEMA = "kanpur_nn"; // Lucknow

	 private final PatchService patchService;

	    public KanpurChainageController(PatchService patchService) {
	        this.patchService = patchService;
	    }


	@GetMapping("/checkapi")
	public String checkapi() {
		return "War Working !";
	}

	
	//---------------------------------------------------- ameneties ------------------------------------------------------------------------------------------//

	

	@CrossOrigin(origins = "*")
	@GetMapping("/chainage/{roadId}")
	public ResponseEntity<?> getChainage(@PathVariable String roadId) {
	    try {
	        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
	            "SELECT distance FROM kanpur_nn.interpolatedpoints WHERE road_id = ? ORDER BY distance",
	            roadId
	        );
	        return ResponseEntity.ok(rows); // [{distance:10}, ...]
	    } catch (Exception e) {
	        e.printStackTrace();
	        return ResponseEntity.status(500).body("DB error");
	    }
	}
	
	@CrossOrigin(origins = "*")  
	@PostMapping("/create-patch")
	public ResponseEntity<?> createPatch(@RequestBody PatchRequest req) {

	    if (req.getRoadId() == null ||
	        req.getStartPoint() == null ||
	        req.getEndPoint() == null 
//	        req.getProjectId() == null ||
//	        req.getUserId() == null ||
//	        req.getSessionId() == null
	        ) {

	        return ResponseEntity
	                .badRequest()
	                .body(Map.of("error", "Missing required fields"));
	    }

	    try {
	        return ResponseEntity.ok(patchService.createPatch(req));
	    } catch (Exception e) {
	        e.printStackTrace();
	        return ResponseEntity
	                .status(500)
	                .body(Map.of("error", e.getMessage()));
	    }
	}
	
	@CrossOrigin(origins = "*")  
	@PostMapping("/map-project-patches")
    public ResponseEntity<?> mapProjectPatches(@RequestBody PatchRequest patchRequest) {
        if (patchRequest.getProjectId() == null || patchRequest.getUserId() == null || patchRequest.getPatchIds() == null || patchRequest.getPatchIds().isEmpty()) {
            return ResponseEntity.badRequest().body("Missing required fields");
        }

        try {
            patchService.mapPatches(patchRequest.getProjectId(), patchRequest.getUserId(), patchRequest.getPatchIds());
            return ResponseEntity.ok().body("Patches mapped successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to map patches");
        }
    }
	
	
	@CrossOrigin(origins = "*")  
	@PostMapping("/grouped-patches-by-selection")
    public ResponseEntity<?> getGroupedPatches(@RequestBody PatchRequest request) {
        if (request.getProjectId() == null || request.getPatchIds() == null || request.getPatchIds().isEmpty()) {
            return ResponseEntity.badRequest().body("Missing project_id or patchIds");
        }          

        try {
            List< com.example.LKO_NN.entity.Patch
> patches = patchService.getGroupedPatches(request.getProjectId(), request.getPatchIds());
            return ResponseEntity.ok().body(new GroupedPatchesResponse(request.getProjectId(), patches.size(), patches));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
            	    .body(Map.of(
            	        "success", false,
            	        "message", "Failed to fetch grouped patches"
            	    ));

        }
    }
	@CrossOrigin(origins = "*")
	@GetMapping("/roads-by-zone")
	public List<Map<String, Object>> getRoadsByZone(
	        @RequestParam String zoneNo) {

	    String sql = """
	        SELECT road_id, ST_AsGeoJSON(geom) AS geom
	        FROM kanpur_nn.segmentszone2roads
	        WHERE zone_no = ?
	    """;

	    return jdbcTemplate.queryForList(sql, zoneNo);
	}



	//---------------
//	  @PostMapping("/create-patch")
//    public ResponseEntity<?> createPatch(@RequestBody PatchRequest req) throws Exception {
//
//        if (req.getRoadId() == null ||
//            req.getStartPoint() == null ||
//            req.getEndPoint() == null ||
//            req.getProjectId() == null ||
//            req.getUserId() == null) {
//
//            return ResponseEntity
//                    .badRequest()
//                    .body(Map.of("error", "Missing required fields"));
//        }
//
//        return ResponseEntity.ok(patchService.createPatch(req));
//   }

	@CrossOrigin(origins = "*")
	@GetMapping("/check-road-patch/{roadId}")
	public ResponseEntity<Map<String, Object>> checkRoadPatch(@PathVariable String roadId) {
	    try {
	        Integer result = jdbcTemplate.queryForObject(
	            "SELECT 1 FROM kanpur_nn.patch_table WHERE road_id = ? LIMIT 1",
	            Integer.class,
	            roadId
	        );
	        return ResponseEntity.ok(Map.of("exists", result != null));
	    } catch (Exception e) {
	        return ResponseEntity.ok(Map.of("exists", false));
	    }
	}
	@CrossOrigin(origins = "*")
	@GetMapping("/patch/exists/{roadId}")
	public ResponseEntity<Map<String, Object>> patchExists(@PathVariable String roadId) {
	    try {
	        Integer result = jdbcTemplate.queryForObject(
	            "SELECT 1 FROM kanpur_nn.patch_table WHERE road_id = ? LIMIT 1",
	            Integer.class,
	            roadId
	        );
	        return ResponseEntity.ok(Map.of("exists", result != null));
	    } catch (Exception e) {
	        return ResponseEntity.ok(Map.of("exists", false));
	    }
	}
//	@CrossOrigin(origins = "*")
//	@GetMapping("/patch/geometry/{roadId}")
//	public ResponseEntity<?> getPatchGeometry(@PathVariable String roadId) {
//	    try {
//	        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
//	            "SELECT segment_id, ST_AsGeoJSON(geom) AS geom FROM kanpur_nn.patch_table WHERE road_id = ?",
//	            roadId
//	        );
//
//	        ObjectMapper mapper = new ObjectMapper();
//	        List<Map<String, Object>> features = new ArrayList<>();
//
//	        for (Map<String, Object> row : rows) {
//	            Map<String, Object> feature = new HashMap<>();
//	            feature.put("type", "Feature");
//	            feature.put("geometry", mapper.readValue(row.get("geom").toString(), Map.class));
//	            feature.put("properties", Map.of("segment_id", row.get("segment_id")));
//	            features.add(feature);
//	        }
//
//	        return ResponseEntity.ok(
//	            Map.of(
//	                "type", "FeatureCollection",
//	                "features", features
//	            )
//	        );
//
//	    } catch (Exception e) {
//	        e.printStackTrace();
//	        return ResponseEntity.status(500).body("DB error");
//	    }
//	}
	
	@CrossOrigin(origins = "*")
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
	            feature.put(
	                "geometry",
	                mapper.readValue(r.get("geom").toString(), Map.class)
	            );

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

	
	@CrossOrigin(origins = "*")
	@GetMapping("/patches-by-road/{roadId}")
	public ResponseEntity<?> getPatchesByRoad(@PathVariable String roadId) {

	    try {
	        String sql = """
	            SELECT DISTINCT patch_id
	            FROM kanpur_nn.patch_table
	            WHERE road_id = ?
	            ORDER BY patch_id
	        """;

	        List<Map<String, Object>> rows =
	                jdbcTemplate.queryForList(sql, roadId);

	        return ResponseEntity.ok(rows);

	    } catch (Exception e) {
	        e.printStackTrace();
	        return ResponseEntity
	                .status(500)
	                .body("Failed to fetch patch IDs");
	    }
	}

	

	
	//-----new
	
	@CrossOrigin(origins = "*")
	@GetMapping("/segments-by-road/{roadId}")
	public ResponseEntity<?> getSegmentsByRoad(
	        @PathVariable String roadId,
	        @RequestParam(required = false) String patchId
	) {

	    try {

	        StringBuilder sql = new StringBuilder("""
	            SELECT s.road_id,
	                   s.zone_no,
	                   s.zone_name,
	                   s.ward_no,
	                   s.ward_name,
	                   s.road_name,
	                   s.condition,
	                   s.material,
	                   s.category,
	                   s.ownership,
	                   s.cus,
	                   s.yoc,
	                   s.row_meter,
	                   s.length_km,
	                   s.carriage_w,
	                   s.segment_id
	            FROM kanpur_nn.segmentszone2roads s
	            INNER JOIN kanpur_nn.patch_table p
	              ON s.segment_id = p.segment_id
	            WHERE p.road_id = ?
	        """);

	        List<Object> params = new ArrayList<>();
	        params.add(roadId);

	        if (patchId != null && !patchId.isBlank()) {

	            String[] patchIds = patchId.split(",");

	            sql.append(" AND p.patch_id = ANY(?::text[]) ");

	            params.add(patchIds);
	        }

	        sql.append("""
	            ORDER BY CAST(split_part(s.segment_id, 'S', 2) AS INTEGER)
	        """);

	        List<Map<String, Object>> rows =
	                jdbcTemplate.queryForList(sql.toString(), params.toArray());

	        return ResponseEntity.ok(rows);

	    } catch (Exception e) {
	        e.printStackTrace();
	        return ResponseEntity
	                .status(500)
	                .body("Failed to fetch patched segment data");
	    }
	}

//	@CrossOrigin(origins = "*")
//	@GetMapping("/segments-by-road/{roadId}")
//	public ResponseEntity<?> getSegmentsByRoad(
//	        @PathVariable String roadId,
//	        @RequestParam(required = false) String patchId
//	) {
//
//	    try {
//
//	        String sql = """
//	            SELECT s.road_id,s.zone_no,s.zone_name,s.ward_no, s.ward_name,s.road_name, s.condition, s.material, s.category, s.ownership, s.cus, s.yoc, s.row_meter, s.length_km,s.carriage_w,s.segment_id
//	            FROM kanpur_nn.segmentszone2roads s
//	            INNER JOIN kanpur_nn.patch_table p
//	              ON s.segment_id = p.segment_id
//	            WHERE p.road_id = ?
//	        """;
//
//	        List<Object> params = new ArrayList<>();
//	        params.add(roadId);
//
//	        if (patchId != null && !patchId.isEmpty()) {
//	            sql += " AND p.patch_id = ?";
//	            params.add(patchId);
//	        }
//
//	        sql += """
//	            ORDER BY CAST(split_part(s.segment_id, 'S', 2) AS INTEGER)
//	        """;
//
//	        List<Map<String, Object>> rows =
//	                jdbcTemplate.queryForList(sql, params.toArray());
//
//	        return ResponseEntity.ok(rows);
//
//	    } catch (Exception e) {
//	        e.printStackTrace();
//	        return ResponseEntity
//	                .status(500)
//	                .body("Failed to fetch patched segment data");
//	    }
//	}
	
	@CrossOrigin(origins = "*")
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
	            FROM kanpur_nn.patch_table p
	            INNER JOIN kanpur_nn.segmentszone2roads s
	                ON p.segment_id = s.segment_id
	            WHERE
	                p.patch_id = ?
	                AND p.road_id = ?
	            ORDER BY CAST(split_part(s.segment_id, 'S', 2) AS INTEGER)
	        """;

	        var rows = jdbcTemplate.queryForList(sql, patchId, roadId);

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

	
	



	@CrossOrigin(origins = "*")
	@GetMapping("/session-patches-grouped")
	public ResponseEntity<?> getSessionPatchesGrouped(
	        @RequestParam("project_id") Integer projectId,
	        @RequestParam("session_id") String sessionId) {

	    if (projectId == null || sessionId == null) {
	        return ResponseEntity.badRequest()
	                .body(Map.of("error", "project_id and session_id are required"));
	    }

	    try {
	        String sql = """
	            SELECT
	                patch_id,
	                road_id,
	                array_agg(
	                    segment_id
	                    ORDER BY CAST(split_part(segment_id, 'S', 2) AS INTEGER)
	                ) AS segments
	            FROM kanpur_nn.patch_table
	            WHERE project_id = ?
	              AND session_id = ?
	            GROUP BY patch_id, road_id
	            ORDER BY road_id, patch_id
	        """;

	        List<Map<String, Object>> result =
	                jdbcTemplate.queryForList(sql, projectId, sessionId);

	        // ✅ CONVERT PgArray → List<String>
	        for (Map<String, Object> row : result) {
	            Object segmentsObj = row.get("segments");

	            if (segmentsObj instanceof java.sql.Array) {
	                java.sql.Array sqlArray = (java.sql.Array) segmentsObj;
	                String[] segments = (String[]) sqlArray.getArray();
	                row.put("segments", Arrays.asList(segments));
	            }
	        }

	        return ResponseEntity.ok(Map.of(
	                "project_id", projectId,
	                "session_id", sessionId,
	                "total_patches", result.size(),
	                "patches", result
	        ));

	    } catch (Exception e) {
	        e.printStackTrace();
	        return ResponseEntity.status(500)
	                .body(Map.of("error", "Failed to fetch session patch data"));
	    }
	}


	
	
	
	
	
	
	
	@PostMapping("/debug-webhook")
	public ResponseEntity<?> debug(@RequestBody Map<String,Object> body) {
	    System.out.println(body);
	    return ResponseEntity.ok().build();
	}

	
	
	/*@CrossOrigin(origins = "*")
	@GetMapping("/patch/geometries-by-ids")
	public ResponseEntity<Map<String,Object>> getPatchGeometries(@RequestBody Map<String,Object> request) {

	    try {

	        List<String> patchIds = List.of("P101","P102");

	        String placeholders =
	                String.join(",", java.util.Collections.nCopies(patchIds.size(), "?"));

	        String sql =
	                "SELECT patch_id, ST_AsGeoJSON(geom) " +
	                "FROM kanpur_nn.patch_table " +
	                "WHERE TRIM(patch_id) IN (" + placeholders + ")";

	        List<Map<String,Object>> rows =
	                jdbcTemplate.queryForList(sql, patchIds.toArray());

	        return ResponseEntity.ok(Map.of("data", rows));

	    } catch(Exception e) {

	        return ResponseEntity.status(500)
	                .body(Map.of("error","Database query failed"));

	    }
	}*/
	
	
	@CrossOrigin(origins = "*")
	/*@PostMapping("/patch/geometries-by-ids")
	public ResponseEntity<Map<String,Object>> getPatchGeometries(
	        @RequestBody Map<String,Object> request) {

	    try {

	        List<String> patchIds = (List<String>) request.get("patch_ids");
	        
	        String placeholders =
	        	    String.join(",", java.util.Collections.nCopies(patchIds.size(), "?"));
	        String sql =
	                "SELECT patch_id, ST_AsGeoJSON(geom) AS geometry " +
	                "FROM kanpur_nn.patch_table " +
	                "WHERE TRIM(patch_id) IN (" + placeholders + ")";

	        List<Map<String,Object>> rows =
	                jdbcTemplate.queryForList(sql, patchIds.toArray());

	        return ResponseEntity.ok(Map.of("data", rows));

	    } catch(Exception e) {
	        e.printStackTrace();
	        return ResponseEntity.status(500)
	                .body(Map.of("error","Database query failed"));
	    }
	}
	*/
	@PostMapping("/api/patch/geometries-by-ids")
	public ResponseEntity<Map<String, Object>> getPatchGeometries(
	        @RequestBody Map<String, Object> request) {

	    try {

	        // 1. READ PATCH IDS
	        List<String> patchIds = (List<String>) request.get("patch_ids");

	        if (patchIds == null || patchIds.isEmpty()) {
	            return ResponseEntity.ok(Map.of(
	                    "type", "FeatureCollection",
	                    "features", List.of(),
	                    "tableData", List.of()
	            ));
	        }

	        // clean IDs
	        patchIds = patchIds.stream()
	                .map(p -> p.trim())
	                .toList();

	        System.out.println("Patch IDs: " + patchIds);

	        // prepare placeholders (?, ?, ?)
	        String placeholders = String.join(",", 
	                java.util.Collections.nCopies(patchIds.size(), "?"));

	        // 2. FETCH PATCH GEOMETRY
	        String patchSql = """
	            SELECT *,
	                   ST_AsGeoJSON(geom) AS geometry
	            FROM kanpur_nn.patch_table
	            WHERE TRIM(patch_id) IN (%s)
	        """.formatted(placeholders);

	        List<Map<String, Object>> patchRows =
	                jdbcTemplate.queryForList(patchSql, patchIds.toArray());

	        System.out.println("Patch rows: " + patchRows.size());

	        // 3. EXTRACT SEGMENT IDS
	        Set<String> segmentIds = new HashSet<>();

	        for (Map<String, Object> row : patchRows) {

	            Object segObj = row.get("segment_id");

	            if (segObj != null) {
	                String[] parts = segObj.toString().split(",");

	                for (String s : parts) {
	                    if (!s.trim().isEmpty()) {
	                        segmentIds.add(s.trim());
	                    }
	                }
	            }
	        }

	        System.out.println("Segment IDs: " + segmentIds.size());

	        // 4. FETCH SEGMENT DATA
	        List<Map<String, Object>> segmentData = new ArrayList<>();

	        if (!segmentIds.isEmpty()) {

	            String segPlaceholders = String.join(",",
	                    java.util.Collections.nCopies(segmentIds.size(), "?"));

	            String segmentSql = """
	                SELECT p.patch_id, s.*
	                FROM kanpur_nn.patch_table p
	                JOIN kanpur_nn.segmentszone2roads s
	                  ON TRIM(s.segment_id) = ANY(string_to_array(p.segment_id, ','))
	                WHERE TRIM(p.patch_id) IN (%s)
	            """.formatted(placeholders);

	            List<Map<String, Object>> rows =
	                    jdbcTemplate.queryForList(segmentSql, patchIds.toArray());

	            // remove unwanted columns
	            List<String> columnsToRemove = List.of(
	                    "geom", "rowcls", "own_class", "material_c",
	                    "start_lat", "start_long", "end_lat", "end_long",
	                    "footpath", "manhole", "median", "drain", "drain_type",
	                    "drain_mtrl", "transforme", "rmu", "electric_p",
	                    "strt_slr_l", "hp_well", "gov_office", "edu_instit",
	                    "bank_atm", "hospital", "stadium", "park",
	                    "reli_place", "graveyard", "transport", "remark", "fothpath"
	            );

	            for (Map<String, Object> row : rows) {
	                Map<String, Object> clean = new HashMap<>(row);
	                columnsToRemove.forEach(clean::remove);
	                segmentData.add(clean);
	            }
	        }

	        // 5. BUILD GEOJSON
	        List<Map<String, Object>> features = new ArrayList<>();

	        for (Map<String, Object> row : patchRows) {

	        	Object geomObj = row.get("geometry");

	        	Map<String, Object> geometry;

	        	if (geomObj instanceof Map) {
	        	    geometry = (Map<String, Object>) geomObj;
	        	} else {
	        	    // convert JSON string → Map
	        	    ObjectMapper mapper = new ObjectMapper();
	        	    geometry = mapper.readValue(geomObj.toString(), Map.class);
	        	}

	            Map<String, Object> props = new HashMap<>(row);
	            props.remove("geom");
	            props.remove("geometry");

	            Map<String, Object> feature = new HashMap<>();
	            feature.put("type", "Feature");
	            feature.put("geometry", geometry);
	            feature.put("properties", props);

	            features.add(feature);
	        }

	        // 6. FINAL RESPONSE
	        Map<String, Object> response = new HashMap<>();
	        response.put("type", "FeatureCollection");
	        response.put("features", features);
	        response.put("tableData", segmentData);

	        return ResponseEntity.ok(response);

	    } catch (Exception e) {
	        e.printStackTrace();
	        return ResponseEntity.status(500)
	                .body(Map.of("error", "Database query failed"));
	    }
	}
	

	
	
	
	
}
	