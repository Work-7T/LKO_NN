package com.example.LKO_NN.controller;

import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import com.example.LKO_NN.security.RequireAuth;

@RestController
@RequestMapping("/Lucknow_analysis")
public class LucknowAnalysisController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final Logger logger = LoggerFactory.getLogger(LucknowAnalysisController.class);

    @GetMapping("/checkapi")
    public String checkapi() {
        return "War Working !";
    }

    // --------------------------------------------------- Encroachment Data ---------------------------------------------------
    // @CrossOrigin(origins = "*")
@RequireAuth
    @Cacheable(value = "encroachmentCount")
    @GetMapping("/getLkoEncroachmentCount")
    public Map<String, Object> getLkoEncroachment() {
        Map<String, Object> map = new HashMap<>();
        try {
            List<Map<String, Object>> state = jdbcTemplate.queryForList(
                "SELECT SUM(total_roads) as Total_no_roads, " +
                "SUM(encroached_roads) as total_no_encroached_road, " +
                "SUM(percentage_encroached) as total_percentage_en, zone_no " +
                "FROM public.encroachment_ward_wise_summary_lnn " +
                "WHERE zone_no IN ('1','2','3','4','5','6','7','8') GROUP BY zone_no"
            );

            map.put("status", true);
            map.put("message", "Data Found!");
            map.put("data", state);
            map.put("total_records", state.size());
        } catch (Exception e) {
            map.put("status", false);
            map.put("message", "Error retrieving data: " + e.getMessage());
        }
        return map;
    }

    // @CrossOrigin(origins = "*")
@RequireAuth
    @Cacheable(value = "encroachmentGeom", key = "#zone_no")
    @GetMapping("/getLkoEncroachmentGeom")
    public Map<String, Object> getLkoEncroachmentGeom(@RequestParam String zone_no) {
        Map<String, Object> map = new HashMap<>();
        try {
            String sql = "SELECT *, ST_AsText(geom) AS geom_wkt FROM public.encroachment WHERE zone_no = ? AND \"encroachme\" > 0";
            List<Map<String, Object>> state = jdbcTemplate.queryForList(sql, zone_no);

            map.put("status", true);
            map.put("message", state.isEmpty() ? "No data found!" : "Data Found!");
            map.put("data", state);
            map.put("total_records", state.size());
        } catch (Exception e) {
            map.put("status", false);
            map.put("message", "Error retrieving data: " + e.getMessage());
        }
        return map;
    }

    // ------------------------------------------------ Under Development -----------------------------------------------------
    // @CrossOrigin(origins = "*")
@RequireAuth
    @Cacheable(value = "underDevelopmentCount")
    @GetMapping("/getLkoUnderdevelopmentCount")
    public Map<String, Object> getLkoUnderdevelopmentCount() {
        Map<String, Object> map = new HashMap<>();
        try {
            List<Map<String, Object>> state = jdbcTemplate.queryForList(
                "SELECT total_roads, developed_roads, underdeveloped_roads, zone_no, non_developed_roads " +
                "FROM public.zone_development_summary_lnn " +
                "WHERE zone_no IN ('1','2','3','4','5','6','7','8') " +
                "GROUP BY total_roads, developed_roads, underdeveloped_roads, non_developed_roads, zone_no"
            );

            map.put("status", true);
            map.put("message", "Data Found!");
            map.put("data", state);
            map.put("total_records", state.size());
        } catch (Exception e) {
            map.put("status", false);
            map.put("message", "Error retrieving data: " + e.getMessage());
        }
        return map;
    }

    // @CrossOrigin(origins = "*")
@RequireAuth
    @Cacheable(value = "underDevelopmentGeom", key = "#zone_no")
    @GetMapping("/getLkoUnderDevelopmentGeom")
    public Map<String, Object> getLkoUnderDevelopmentGeom(@RequestParam String zone_no) {
        Map<String, Object> map = new HashMap<>();
        try {
            List<Map<String, Object>> state = jdbcTemplate.queryForList(
                "SELECT *, ST_AsText(geom) AS geom_wkt, developed FROM public.lnn_data_dss " +
                "WHERE ownership = 'LNN' AND zone_no = ?", zone_no
            );

            map.put("status", true);
            map.put("message", "Data Found!");
            map.put("data", state);
            map.put("total_records", state.size());
        } catch (Exception e) {
            map.put("status", false);
            map.put("message", "Error retrieving data: " + e.getMessage());
        }
        return map;
    }

    // ------------------------------------------------ Road Maintenance ------------------------------------------------------
    // @CrossOrigin(origins = "*")
@RequireAuth
    @Cacheable(value = "roadMaintenanceCount", key = "#zoneNo")
    @GetMapping("/getLkoRoadMaintenanceCount")
    public Map<String, Object> getLkoRoadMaintenanceCount(@RequestParam("zone_no") String zoneNo) {
        Map<String, Object> map = new HashMap<>();
        try {
            List<Map<String, Object>> zoneWiseCount = jdbcTemplate.queryForList(
                "SELECT zone_no, COUNT(*) AS road_count FROM public.lko_data_dss GROUP BY zone_no ORDER BY zone_no"
            );

            Integer zoneCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM public.lko_data_dss WHERE zone_no::TEXT = ? AND ownership = 'LNN'", 
                Integer.class, zoneNo
            );

            List<Map<String, Object>> maintenanceData = jdbcTemplate.queryForList(
                "SELECT zone_no, " +
                "COUNT(CASE WHEN maintainance > 5 THEN 1 END) AS critical_count, " +
                "COUNT(CASE WHEN maintainance BETWEEN 3 AND 5 THEN 1 END) AS moderate_count, " +
                "COUNT(CASE WHEN maintainance < 3 THEN 1 END) AS low_count " +
                "FROM public.lko_data_dss WHERE ownership = 'LNN' and (2025 - YOC) >= 5 " +
                "GROUP BY zone_no ORDER BY zone_no"
            );

            Map<String, Integer> criticalMap = new HashMap<>();
            Map<String, Integer> moderateMap = new HashMap<>();
            Map<String, Integer> lowMap = new HashMap<>();

            for (Map<String, Object> row : maintenanceData) {
                String zone = row.get("zone_no").toString();
                criticalMap.put(zone, row.get("critical_count") != null ? Integer.parseInt(row.get("critical_count").toString()) : 0);
                moderateMap.put(zone, row.get("moderate_count") != null ? Integer.parseInt(row.get("moderate_count").toString()) : 0);
                lowMap.put(zone, row.get("low_count") != null ? Integer.parseInt(row.get("low_count").toString()) : 0);
            }

            map.put("status", true);
            map.put("message", "Data Found!");
            map.put("data", zoneWiseCount);
            map.put("zoneCount", zoneCount);
            map.put("criticalMaintenance", criticalMap);
            map.put("moderateMaintenance", moderateMap);
            map.put("lowMaintenance", lowMap);
            map.put("total_records", zoneWiseCount.size());
        } catch (Exception e) {
            map.put("status", false);
            map.put("message", "Error retrieving data: " + e.getMessage());
        }
        return map;
    }

    // @CrossOrigin(origins = "*")
@RequireAuth
    @Cacheable(value = "roadMaintenanceGeom", key = "#zoneNo")
    @GetMapping("/getLkoDataDssMaintenance")
    public Map<String, Object> getLkoDataDssMaintenance(@RequestParam(value = "zone_no", required = false) Integer zoneNo) {
        Map<String, Object> map = new HashMap<>();
        try {
            StringBuilder baseQuery = new StringBuilder("""
                SELECT ST_AsText(geom) AS geom_wkt, zone_no, road_id, yoc, ward_no, ward_name, road_name, 
                       row_meter, row_as_per, length_km, condition, carriage_m, ownership, type, 
                       amenities, hospital_p, bank_point, maintainance
                FROM public.lko_data_dss
                WHERE (EXTRACT(YEAR FROM CURRENT_DATE) - yoc) > 5
            """);

            List<Object> params = new ArrayList<>();
            if (zoneNo != null) {
                baseQuery.append(" AND zone_no::TEXT = ?");
                params.add(zoneNo.toString());
            }
            baseQuery.append(" ORDER BY yoc ASC, maintainance DESC LIMIT 10000");

            List<Map<String, Object>> result = params.isEmpty()
                    ? jdbcTemplate.queryForList(baseQuery.toString())
                    : jdbcTemplate.queryForList(baseQuery.toString(), params.toArray());

            map.put("status", true);
            map.put("message", "Data Found!");
            map.put("data", result);
            map.put("total_records", result.size());
        } catch (Exception e) {
            map.put("status", false);
            map.put("message", "Error retrieving data: " + e.getMessage());
        }
        return map;
    }

    // ------------------------------------------------ Street Light ------------------------------------------------------
    // @CrossOrigin(origins = "*")
@RequireAuth
    @Cacheable(value = "allStreetLights")
    @PostMapping("/getALLLkoStreetLight")
    public Map<String, Object> getALLLkoStreetLight() {
        Map<String, Object> map = new HashMap<>();
        try {
            List<Map<String, Object>> lights = jdbcTemplate.queryForList(
                "SELECT *, ST_AsText(geom) AS geom_wkt FROM public.street_light"
            );
            map.put("status", true);
            map.put("message", lights.isEmpty() ? "Data not available!" : "Data Found!");
            map.put("data", lights);
            map.put("total_records", lights.size());
        } catch (Exception e) {
            map.put("status", false);
            map.put("message", "Error retrieving data: " + e.getMessage());
        }
        return map;
    }

    // @CrossOrigin(origins = "*")
@RequireAuth
    @Cacheable(value = "streetLightByType", key = "#street_sol")
    @PostMapping("/getLkoStreetLight")
    public Map<String, Object> getLkoStreetLight(@RequestParam String street_sol) {
        Map<String, Object> map = new HashMap<>();
        try {
            List<Map<String, Object>> lights = jdbcTemplate.queryForList(
                "SELECT *, ST_AsText(geom) AS geom_wkt FROM public.street_light WHERE street_sol = ?", street_sol
            );
            map.put("status", true);
            map.put("message", lights.isEmpty() ? "Data not available!" : "Data Found!");
            map.put("data", lights);
            map.put("total_records", lights.size());
        } catch (Exception e) {
            map.put("status", false);
            map.put("message", "Error retrieving data: " + e.getMessage());
        }
        return map;
    }

    // ------------------------------------------------ Cache Reset ------------------------------------------------------
    @CacheEvict(value = {
        "encroachmentCount", "encroachmentGeom", "underDevelopmentCount", "underDevelopmentGeom",
        "roadMaintenanceCount", "roadMaintenanceGeom", "allStreetLights", "streetLightByType"
    }, allEntries = true)
    @DeleteMapping("/clearAnalysisCache")
    public String clearCache() {
        return "🧹 Lucknow Analysis cache cleared successfully!";
    }
}

