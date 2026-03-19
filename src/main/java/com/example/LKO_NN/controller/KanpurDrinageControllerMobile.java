package com.example.LKO_NN.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.LKO_NN.service.KanpurDrainageService;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/drainage")
@CrossOrigin(origins = "*")
public class KanpurDrinageControllerMobile {
	
	
	 @Autowired
	    private KanpurDrainageService drainageService;
	    
	    @Autowired
		private JdbcTemplate jdbcTemplate;
	    
	    
	    @GetMapping("/ping")
	    public String ping() {
	        return "drainage alive";
	    }

	    /* --------------------------------
	     * MAP LOAD (used by Flutter)
	     * -------------------------------- */
	    @GetMapping("/kanpur")
	    public ResponseEntity<?> getDrainageByZoneWard(
	            @RequestParam String zoneName,
	            @RequestParam String wardName,
	            @RequestParam String wardNo
	    ) {
	        return ResponseEntity.ok(
	            drainageService.fetchDrainage(zoneName, wardName, wardNo)
	        );
	    }

	    /* --------------------------------
	     * FORM PREFILL (by gid)
	     * -------------------------------- */
	    @GetMapping("/drain/{gid}")
	    public ResponseEntity<?> getDrainByGid(
	            @PathVariable Integer gid
	    ) {
	        return ResponseEntity.ok(
	            drainageService.fetchDrainByGid(gid)
	        );
	    }

	    /* --------------------------------
	     * UPDATE DRAIN
	     * -------------------------------- */
	    @PostMapping("/drain/update/{gid}")
	    public ResponseEntity<?> updateDrain(
	            @PathVariable Integer gid,
	            @RequestBody Map<String, Object> payload,
	            @RequestHeader(value = "X-User", required = false) String username
	    ) {

	        if (username == null || username.isBlank()) {
	            username = "mobile_unknown";
	        }

	        drainageService.updateDrain(gid, payload, username);

	        return ResponseEntity.ok(
	            Map.of("success", true, "updatedBy", username)
	        );
	    }

	    
	    @PostMapping("/drain/create")
	    public ResponseEntity<?> createDrain(
	            @RequestBody Map<String, Object> payload,
	            @RequestHeader(value = "X-User", required = false) String username
	    ) {
	        drainageService.createDrain(payload, username);

	        return ResponseEntity.ok(
	            Map.of("success", true, "user", username)
	        );
	    }
	    
	    
	    //--------------------------------------------------reshape -----------------------------------------------------------------------------------------
	    
	 // --------------------------------------------------reshape -----------------------------------------------------------------------------------------
		private void ensureReshapeTable(String schema) {

		    String table = schema + ".kanpur_drain_reshape";

		    // 1️⃣ Base table
		    jdbcTemplate.execute("""
		        CREATE TABLE IF NOT EXISTS %s (
		            id SERIAL PRIMARY KEY,
		            gid INTEGER,
		            geom geometry(MULTILINESTRING, 4326),
		            reshaped_at TIMESTAMP DEFAULT now()
		        )
		    """.formatted(table));

		    // 2️⃣ Location
		    addColumn(table, "zone_no VARCHAR(20)");
		    addColumn(table, "zone_name VARCHAR(100)");
		    addColumn(table, "ward_no VARCHAR(20)");
		    addColumn(table, "ward_name VARCHAR(100)");

		    // 3️⃣ Measurements
		    addColumn(table, "width DOUBLE PRECISION");
		    addColumn(table, "depth DOUBLE PRECISION");
		    addColumn(table, "length DOUBLE PRECISION");

		    // 4️⃣ Attributes
		    addColumn(table, "material VARCHAR(50)");
		    addColumn(table, "condition VARCHAR(50)");
		    addColumn(table, "const_year INTEGER");
		    addColumn(table, "type VARCHAR(50)");
		    addColumn(table, "ownership VARCHAR(100)");
		    addColumn(table, "status VARCHAR(50)");

		    // ✅ FIXED COLUMN NAME
		    addColumn(table, "drain_sides VARCHAR(50)");

		    addColumn(table, "remark TEXT");

		    // 5️⃣ Audit
		    addColumn(table, "reshape_type VARCHAR(20)");
		    addColumn(table, "reshaped_by VARCHAR(100)");

		    addColumn(table, "mob_latitude DOUBLE PRECISION");
		    addColumn(table, "mob_longitude DOUBLE PRECISION");
		}

		private void addColumn(String table, String columnDef) {
		    jdbcTemplate.execute(
		        "ALTER TABLE " + table + " ADD COLUMN IF NOT EXISTS " + columnDef
		    );
		}


	//
//		// =========================
//		// HELPERS
//		// =========================
		private Double safeDouble(Object o) {
			if (o == null)
				return null;
			try {
				return Double.parseDouble(o.toString());
			} catch (Exception e) {
				return null;
			}
		}

		private Integer safeInt(Object o) {
			if (o == null)
				return null;
			try {
				return Integer.parseInt(o.toString());
			} catch (Exception e) {
				return null;
			}
		}

		private String getString(Map<String, Object> req, String key) {
			Object v = req.get(key);
			return v == null ? null : v.toString();
		}

		private String getString(Map<String, Object> req, String key, String def) {
			Object v = req.get(key);
			return v == null ? def : v.toString();
		}
		
		@PostMapping("/reshape")
		public ResponseEntity<?> saveReshapedDrain(
		        @RequestBody Map<String, Object> req,
		        @RequestHeader(value = "X-User", required = false) String username) {

		    try {
		        String schema = "kanpur_nn";

		        // 1️⃣ Ensure table & columns
		        ensureReshapeTable(schema);

		        // 2️⃣ Required fields
		        if (req.get("gid") == null || req.get("geom") == null) {
		            throw new IllegalArgumentException("gid and geom are required");
		        }

		        Integer gid = Integer.parseInt(req.get("gid").toString());
		        String geomGeoJson = req.get("geom").toString();

		        // 3️⃣ Location
		        String zoneNo   = getString(req, "zone_no");
		        String zoneName = getString(req, "zone_name");
		        String wardNo   = getString(req, "ward_no");
		        String wardName = getString(req, "ward_name");

		        // 4️⃣ Measurements
		        Double width  = safeDouble(req.get("width"));
		        Double depth  = safeDouble(req.get("depth"));
		        Double length = safeDouble(req.get("length"));

		        // 5️⃣ Attributes
		        String material   = getString(req, "material");
		        String condition  = getString(req, "condition");
		        Integer constYear = safeInt(req.get("const_year"));
		        String type       = getString(req, "type");
		        String ownership  = getString(req, "ownership");
		        String status     = getString(req, "status");

		        // ✅ Correct key
		        String drainSides = getString(req, "drain_sides");
		        String remark     = getString(req, "remark");

		        // 6️⃣ Audit
		        String reshapeType = getString(req, "reshape_type", "manual");
		        Double lat = safeDouble(req.get("mob_latitude"));
		        Double lng = safeDouble(req.get("mob_longitude"));

		        if (username == null || username.isBlank()) {
		            username = "mobile_unknown";
		        }

		        // 7️⃣ INSERT
		        String sql = """
		            INSERT INTO %s.kanpur_drain_reshape (
		                gid,
		                zone_no, zone_name,
		                ward_no, ward_name,
		                geom,
		                width, depth, length,
		                material, condition, const_year,
		                type, drain_sides, ownership, status,
		                remark,
		                reshape_type, reshaped_by,
		                mob_latitude, mob_longitude
		            )
		            VALUES (
		                ?, ?, ?, ?, ?,
		                ST_Multi(ST_SetSRID(ST_GeomFromGeoJSON(?), 4326)),
		                ?, ?, ?,
		                ?, ?, ?,
		                ?, ?, ?, ?,
		                ?,
		                ?, ?,
		                ?, ?
		            )
		        """.formatted(schema);

		        jdbcTemplate.update(
		            sql,
		            gid,
		            zoneNo, zoneName,
		            wardNo, wardName,
		            geomGeoJson,
		            width, depth, length,
		            material, condition, constYear,
		            type, drainSides, ownership, status,
		            remark,
		            reshapeType, username,
		            lat, lng
		        );

		        return ResponseEntity.ok(
		            Map.of(
		                "status", true,
		                "message", "Drain reshape saved successfully",
		                "gid", gid
		            )
		        );

		    } catch (Exception e) {
		        e.printStackTrace();
		        return ResponseEntity.status(500).body(
		            Map.of("status", false, "error", e.getMessage())
		        );
		    }
		}
		
		
		
		@PostMapping("/mark-not-exist/{gid}")
		public ResponseEntity<?> markDrainNotExist(
		        @PathVariable Integer gid,
		        @RequestHeader(value = "X-User", required = false) String user) {

		    int rows = drainageService.markDrainNotExist(gid, user);

		    return ResponseEntity.ok(
		        Map.of(
		            "status", true,
		            "message", "Drain marked as NOT EXIST",
		            "gid", gid,
		            "rows", rows
		        )
		    );
		}
		
		
//		@GetMapping("/drain/new-created-list")
//		public Map<String, Object> getNewCreatedDrains() {
//
//		    List<Map<String, Object>> data =
//		            drainageService.fetchNewCreatedDrains();
//
//		    return Map.of(
//		        "count", data.size(),
//		        "data", data
//		    );
//		}

		
		@GetMapping("/drain/new-created-list")
		public Map<String, Object> getNewCreatedDrains(
		        @RequestParam String zoneNo,
		        @RequestParam String wardNo
		) {

		    List<Map<String, Object>> data =
		            drainageService.fetchNewCreatedDrains(zoneNo, wardNo);

		    return Map.of(
		        "count", data.size(),
		        "data", data
		    );
		}


}
