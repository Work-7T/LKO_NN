package com.example.LKO_NN.service;


import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.example.LKO_NN.dto.BoundaryRequest;
import com.example.LKO_NN.dto.BoundaryRequest.GeometryPoint;
import com.example.LKO_NN.dto.ZoneResponse;

@Service
public class DynamicDataService {

    @Autowired
    private JdbcTemplate jdbcTemplate;


    public ZoneResponse getDistinctZones(String nagarNigam) {

        List<String> zones = detectDistinctZones(nagarNigam);

        ZoneResponse response = new ZoneResponse();
        response.setZones(zones);
        response.setHasZone(!zones.isEmpty());

        return response;
    }
    
    public List<String> detectDistinctZones(String nagarNigam) {
        String city = nagarNigam.replace("_nn", "");
        String schema = nagarNigam.equalsIgnoreCase("lucknow_nn") ? "public" : nagarNigam;
        String table = city + "_road_net";

        // Function to check if column exists
        String columnExistsSQL =
                "SELECT COUNT(*) FROM information_schema.columns " +
                "WHERE table_schema = ? AND table_name = ? AND column_name = ?";

        boolean zoneNameExists =
                jdbcTemplate.queryForObject(columnExistsSQL, Integer.class, schema, table, "zone_name") > 0;

        boolean zoneNoExists =
                jdbcTemplate.queryForObject(columnExistsSQL, Integer.class, schema, table, "zone_no") > 0;

        String selectedColumn = null;

        // Step 1: Prefer zone_name if it exists and is useful
        if (zoneNameExists) {

            // Count total rows with zone_name populated
            String totalSQL = "SELECT COUNT(*) FROM " + schema + "." + table +
                    " WHERE zone_name IS NOT NULL";

            int total = jdbcTemplate.queryForObject(totalSQL, Integer.class);

            // Count how many are garbage (NA / empty / dash)
            String invalidSQL = "SELECT COUNT(*) FROM " + schema + "." + table +
                    " WHERE zone_name IN ('NA', '', '-', 'na', 'N/A')";

            int invalid = jdbcTemplate.queryForObject(invalidSQL, Integer.class);

            // If 50% or more are invalid → switch to zone_no
            if (total == 0 || (invalid * 1.0 / total) >= 0.5) {
                // zone_name is mostly useless → try zone_no
                if (zoneNoExists) {
                    selectedColumn = "zone_no";
                }
            } else {
                selectedColumn = "zone_name";  // zone_name is valid
            }
        }

        // Step 2: If no valid zone_name → fallback to zone_no
        if (selectedColumn == null && zoneNoExists) {
            selectedColumn = "zone_no";
        }

        // Step 3: If neither exists → no zones
        if (selectedColumn == null) {
            return List.of();
        }

        // Step 4: Fetch distinct valid values
        String sql = "SELECT DISTINCT " + selectedColumn +
                " FROM " + schema + "." + table +
                " WHERE " + selectedColumn + " IS NOT NULL " +
                " AND " + selectedColumn + " NOT IN ('NA', '', '-', 'na', 'N/A') " +
                " ORDER BY " + selectedColumn + " ASC";

        return jdbcTemplate.queryForList(sql, String.class);
    }
    
    public List<Map<String, Object>> getWardsByCity(String nagarNigam) {

        String city = nagarNigam.replace("_nn", "");
        String schema = nagarNigam.equalsIgnoreCase("lucknow_nn") ? "public" : nagarNigam;
        String table = city + "_road_net";

        String sql =
            "SELECT DISTINCT ward_no, ward_name " +
            "FROM " + schema + "." + table + " " +
            "WHERE ward_no IS NOT NULL " +
            "AND ward_name IS NOT NULL " +
            "AND ward_no NOT IN ('NA', '', '-') " +
            "AND ward_name NOT IN ('NA', '', '-') " +
            "ORDER BY ward_no ASC";

        System.out.println("🏗 WARD (NO ZONE) SQL: " + sql);

        return jdbcTemplate.queryForList(sql);
    }

    
   


    
    public List<Map<String, Object>> getWardsByZone(String nagarNigam, String zoneInput) {

        String city = nagarNigam.replace("_nn", "");
        String schema = nagarNigam.equalsIgnoreCase("lucknow_nn") ? "public" : nagarNigam;
        String table = city + "_road_net";

        // Step A — detect valid zone column
        String columnExistsSQL =
                "SELECT COUNT(*) FROM information_schema.columns " +
                "WHERE table_schema = ? AND table_name = ? AND column_name = ?";

        boolean zoneNameExists =
                jdbcTemplate.queryForObject(columnExistsSQL, Integer.class, schema, table, "zone_name") > 0;

        boolean zoneNoExists =
                jdbcTemplate.queryForObject(columnExistsSQL, Integer.class, schema, table, "zone_no") > 0;

        String zoneColumn = null;

        // Check if zone_name is usable
        if (zoneNameExists) {

            String totalSQL = "SELECT COUNT(*) FROM " + schema + "." + table +
                    " WHERE zone_name IS NOT NULL";
            int total = jdbcTemplate.queryForObject(totalSQL, Integer.class);

            String invalidSQL = "SELECT COUNT(*) FROM " + schema + "." + table +
                    " WHERE zone_name IN ('NA', '', '-', 'na', 'N/A')";
            int invalid = jdbcTemplate.queryForObject(invalidSQL, Integer.class);

            // Switch to zone_no if zone_name mostly garbage
            if (total == 0 || (invalid * 1.0 / total) >= 0.5) {
                if (zoneNoExists) zoneColumn = "zone_no";
            } else {
                zoneColumn = "zone_name";
            }
        }

        // Fallback
        if (zoneColumn == null && zoneNoExists) {
            zoneColumn = "zone_no";
        }

        // No zone column found
        if (zoneColumn == null) return List.of();

        // Step B — Normalize the input zone value
        zoneInput = zoneInput.trim();

        // Normalize numeric zone input (fix for Gorakhpur: "01" → "1")
        if (zoneColumn.equals("zone_no")) {
            try {
                zoneInput = String.valueOf(Integer.parseInt(zoneInput));
            } catch (Exception e) {
                // ignore, use raw string
            }
        }

        // Step C — Build SQL based on selected zone column
        String sql;

        if (zoneColumn.equals("zone_no")) {
            // Numeric-safe comparison
            sql = "SELECT DISTINCT ward_no, ward_name " +
                    "FROM " + schema + "." + table + " " +
                    "WHERE CAST(zone_no AS TEXT) = CAST(? AS TEXT) " +
                    "AND ward_no IS NOT NULL " +
                    "AND ward_name IS NOT NULL " +
                    "AND ward_no <> 'NA' AND ward_name <> 'NA' " +
                    "ORDER BY ward_no ASC";
        } else {
            // String comparison
            sql = "SELECT DISTINCT ward_no, ward_name " +
                    "FROM " + schema + "." + table + " " +
                    "WHERE LOWER(TRIM(zone_name)) = LOWER(TRIM(?)) " +
                    "AND ward_no IS NOT NULL " +
                    "AND ward_name IS NOT NULL " +
                    "AND ward_no <> 'NA' AND ward_name <> 'NA' " +
                    "ORDER BY ward_no ASC";
        }

        System.out.println("🏗 WARD SQL: " + sql + " | Param: " + zoneInput);

        return jdbcTemplate.queryForList(sql, new Object[]{zoneInput});
    }


    


 // -----------------------------------------------------------
    // 1️⃣ CREATE TABLE IF NOT EXISTS — IN CORRECT SCHEMA (_nn)
    // -----------------------------------------------------------
    public void createWardBoundaryTableIfNotExists(String nagarNigamRaw) {

        // ❗ EXPECTED: nagarNigamRaw = "ayodhya_nn"
        String schema = nagarNigamRaw.toLowerCase().trim();    // ayodhya_nn
        String city = schema.replace("_nn", "");                // ayodhya
        String table = city + "_ward_boundary_mobile";          // ayodhya_ward_boundary_mobile

        System.out.println("➡ Creating table inside schema: " + schema);
        System.out.println("➡ Table name: " + table);

        // Ensure schema exists
        jdbcTemplate.execute("CREATE SCHEMA IF NOT EXISTS " + schema);

        // Enable PostGIS
        jdbcTemplate.execute("CREATE EXTENSION IF NOT EXISTS postgis");

        // Create table (if not exists)
        String ddl =
            "CREATE TABLE IF NOT EXISTS " + schema + "." + table + " (" +
            "id SERIAL PRIMARY KEY," +
            "zone_no VARCHAR(10)," +
            "zone_name VARCHAR(100)," +
            "ward_no VARCHAR(10)," +
            "ward_name VARCHAR(150)," +
            "created_by VARCHAR(50) DEFAULT 'mobile_app'," +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
            "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
            "geom GEOMETRY(POLYGON, 4326)" +
            ");";

        jdbcTemplate.execute(ddl);

        System.out.println("✔ Table verified: " + schema + "." + table);
    }



    // -----------------------------------------------------------
    // 2️⃣ SAVE POLYGON BOUNDARY INTO CORRECT TABLE
    // -----------------------------------------------------------
    public void saveBoundary(String nagarNigamRaw, BoundaryRequest req) {

        // ❗ MUST BE: "ayodhya_nn"
        String schema = nagarNigamRaw.toLowerCase().trim();   // ayodhya_nn
        String city = schema.replace("_nn", "");               // ayodhya
        String table = city + "_ward_boundary_mobile";

        // Ensure table exists inside correct schema
        createWardBoundaryTableIfNotExists(nagarNigamRaw);

        System.out.println("➡ Saving boundary into: " + schema + "." + table);

        // Insert SQL
        String sql =
            "INSERT INTO " + schema + "." + table +
            " (zone_no, zone_name, ward_no, ward_name, geom, created_by) " +
            "VALUES (?, ?, ?, ?, ST_GeomFromGeoJSON(?), 'mobile_app')";

        jdbcTemplate.update(sql,
            req.getZoneNo(),
            req.getZoneName(),
            req.getWardNo(),
            req.getWardName(),
            convertToGeoJSON(req.getGeometry())
        );

        System.out.println("✔ Boundary inserted successfully.");
    }



    // -----------------------------------------------------------
    // 3️⃣ CONVERT POINT LIST → GEOJSON POLYGON
    // -----------------------------------------------------------
    private String convertToGeoJSON(List<BoundaryRequest.GeometryPoint> list) {

        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException("Geometry list is empty");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("{\"type\":\"Polygon\",\"coordinates\":[[");

        for (int i = 0; i < list.size(); i++) {
            BoundaryRequest.GeometryPoint p = list.get(i);
            sb.append("[").append(p.getLng()).append(",").append(p.getLat()).append("]");
            if (i < list.size() - 1) sb.append(",");
        }

        // Auto-close polygon
        BoundaryRequest.GeometryPoint first = list.get(0);
        BoundaryRequest.GeometryPoint last = list.get(list.size() - 1);

        if (first.getLat() != last.getLat() || first.getLng() != last.getLng()) {
            sb.append(",[").append(first.getLng()).append(",").append(first.getLat()).append("]");
        }

        sb.append("]]}");
        return sb.toString();
    }
    
    
    public void saveOrUpdateMissingRoad(String nagarNigam, Map<String, Object> d) {

    	String base = nagarNigam.endsWith("_nn")
    	        ? nagarNigam.replace("_nn", "")
    	        : nagarNigam;

    	String schema = base + "_nn";
    	String table  = base + "_missing_road";


	    ensureMissingRoadAuditColumns(schema, table);


        String roadId = d.get("road_id") != null
                ? d.get("road_id").toString().trim()
                : null;

        try {

            // =====================================================
            // UPDATE (when road_id exists)
            // =====================================================
            if (roadId != null && !roadId.isEmpty()) {

                String updateSql = """
                    UPDATE %s.%s
                    SET
                        geom = ST_SetSRID(ST_GeomFromText(?), 4326),
                        road_name = ?,
                        zone_no = ?,
                        zone_name = ?,
                        ward_no = ?,
                        ward_name = ?,
                        category = ?,
                        condition = ?,
                        yoc = ?,
                        major_land = ?,
                        ownership = ?,
                        own_class = ?,
                        material = ?,
                        material_c = ?,
                        cus = ?,
                        row_meter = ?,
                        row_apr = ?,
                        carriage_w = ?,
                        length_met = ?,
                        drain = ?,
                        drain_type = ?,
                        drain_mtrl = ?,
                        drain_sides = ?,
                        drain_width = ?,
                        park_name = ?,
                        park_ownership = ?,
                        manhole = ?,
                        manhole_type = ?,
                        foothpath = ?,
                        median = ?,
                        transforme = ?,
                        rmu = ?,
                        electric_p = ?,
                        strt_slr_l = ?,
                        hp_well = ?,
                        gov_office = ?,
                        edu_instit = ?,
                        bank_atm = ?,
                        hospital = ?,
                        stadium = ?,
                        reli_place = ?,
                        graveyard = ?,
                        transport = ?,
                        water_body = ?,
                        remark = ?,
                        is_updated = TRUE,
                        updated_at = NOW()
                    WHERE road_id = ?
                """.formatted(schema, table);

                int updated = jdbcTemplate.update(
                    updateSql,
                    d.get("geomWKT"),
                    d.get("road_name"),
                    d.get("zone_no"),
                    d.get("zone_name"),
                    d.get("ward_no"),
                    d.get("ward_name"),
                    d.get("category"),
                    d.get("condition"),
                    d.get("yoc"),
                    d.get("major_land"),
                    d.get("ownership"),
                    d.get("own_class"),
                    d.get("material"),
                    d.get("material_c"),
                    d.get("cus"),
                    d.get("row_meter"),
                    d.get("row_apr"),
                    d.get("carriage_w"),
                    d.get("length_met"),
                    d.get("drain"),
                    d.get("drain_type"),
                    d.get("drain_mtrl"),
                    d.get("drain_sides"),
                    d.get("drain_width"),
                    d.get("park_name"),
                    d.get("park_ownership"),
                    d.get("manhole"),
                    d.get("manhole_type"),
                    d.get("foothpath"),
                    d.get("median"),
                    d.get("transforme"),
                    d.get("rmu"),
                    d.get("electric_p"),
                    d.get("strt_slr_l"),
                    d.get("hp_well"),
                    d.get("gov_office"),
                    d.get("edu_instit"),
                    d.get("bank_atm"),
                    d.get("hospital"),
                    d.get("stadium"),
                    d.get("reli_place"),
                    d.get("graveyard"),
                    d.get("transport"),
                    d.get("water_body"),
                    d.get("remark"),
                    roadId
                );

                if (updated == 0) {
                    throw new RuntimeException(
                        "No missing road found with road_id = " + roadId
                    );
                }

            }
            // =====================================================
            // INSERT (new missing road)
            // =====================================================
            else {

                String insertSql = """
                    INSERT INTO %s.%s (
                        geom,
                        road_name,
                        zone_no,
                        zone_name,
                        ward_no,
                        ward_name,
                        category,
                        condition,
                        yoc,
                        major_land,
                        ownership,
                        own_class,
                        material,
                        material_c,
                        cus,
                        row_meter,
                        row_apr,
                        carriage_w,
                        length_met,
                        drain,
                        drain_type,
                        drain_mtrl,
                        drain_sides,
                        drain_width,
                        park_name,
                        park_ownership,
                        manhole,
                        manhole_type,
                        foothpath,
                        median,
                        transforme,
                        rmu,
                        electric_p,
                        strt_slr_l,
                        hp_well,
                        gov_office,
                        edu_instit,
                        bank_atm,
                        hospital,
                        stadium,
                        reli_place,
                        graveyard,
                        transport,
                        water_body,
                        remark,
                        created_at
                    ) VALUES (
                        ST_SetSRID(ST_GeomFromText(?), 4326),
                        ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?, NOW()
                    )
                """.formatted(schema, table);

                jdbcTemplate.update(
                    insertSql,
                    d.get("geomWKT"),
                    d.get("road_name"),
                    d.get("zone_no"),
                    d.get("zone_name"),
                    d.get("ward_no"),
                    d.get("ward_name"),
                    d.get("category"),
                    d.get("condition"),
                    d.get("yoc"),
                    d.get("major_land"),
                    d.get("ownership"),
                    d.get("own_class"),
                    d.get("material"),
                    d.get("material_c"),
                    d.get("cus"),
                    d.get("row_meter"),
                    d.get("row_apr"),
                    d.get("carriage_w"),
                    d.get("length_met"),
                    d.get("drain"),
                    d.get("drain_type"),
                    d.get("drain_mtrl"),
                    d.get("drain_sides"),
                    d.get("drain_width"),
                    d.get("park_name"),
                    d.get("park_ownership"),
                    d.get("manhole"),
                    d.get("manhole_type"),
                    d.get("foothpath"),
                    d.get("median"),
                    d.get("transforme"),
                    d.get("rmu"),
                    d.get("electric_p"),
                    d.get("strt_slr_l"),
                    d.get("hp_well"),
                    d.get("gov_office"),
                    d.get("edu_instit"),
                    d.get("bank_atm"),
                    d.get("hospital"),
                    d.get("stadium"),
                    d.get("reli_place"),
                    d.get("graveyard"),
                    d.get("transport"),
                    d.get("water_body"),
                    d.get("remark")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();   // 🔴 MUST HAVE
            throw e;
        }
    }

    private void ensureMissingRoadAuditColumns(String schema, String table) {

	    jdbcTemplate.execute(String.format("""
	        ALTER TABLE %s.%s
	        ADD COLUMN IF NOT EXISTS created_by VARCHAR(100);
	    """, schema, table));

	    jdbcTemplate.execute(String.format("""
	        ALTER TABLE %s.%s
	        ADD COLUMN IF NOT EXISTS updated_by VARCHAR(100);
	    """, schema, table));

	    jdbcTemplate.execute(String.format("""
	        ALTER TABLE %s.%s
	        ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;
	    """, schema, table));

	    jdbcTemplate.execute(String.format("""
	        ALTER TABLE %s.%s
	        ADD COLUMN IF NOT EXISTS mob_latitude DOUBLE PRECISION;
	    """, schema, table));

	    jdbcTemplate.execute(String.format("""
	        ALTER TABLE %s.%s
	        ADD COLUMN IF NOT EXISTS mob_longitude DOUBLE PRECISION;
	    """, schema, table));
	}




//------------------------------------ saving missing road remark No ----------------------------------------------------------------------
	public void saveRemarkForMissingRoad(
	        String nagarNigam,
	        String roadId,
	        String username) {

	    String base = nagarNigam.endsWith("_nn")
	            ? nagarNigam.replace("_nn", "")
	            : nagarNigam;

	    String schema = base + "_nn";
	    String table  = base + "_missing_road";

	    String sql = """
	        UPDATE %s.%s
	        SET remark = 'Does not exist',
	            updated_by = ?,
	            updated_at = NOW(),
	            is_updated = TRUE
	            
	        WHERE road_id = ?
	    """.formatted(schema, table);

	    int updated = jdbcTemplate.update(sql, username, roadId);

	    if (updated == 0) {
	        throw new RuntimeException("No missing road found with road_id = " + roadId);
	    }
	}

}

