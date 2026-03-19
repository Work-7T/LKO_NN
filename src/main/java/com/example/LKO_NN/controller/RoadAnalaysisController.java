package com.example.LKO_NN.controller;

import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/road_analysis")
@CrossOrigin(origins = "*")
public class RoadAnalaysisController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/checkapi")
    public String checkapi() {
        return "War Working !";
    }

    // ----------------------------------- ATM -----------------------------------

    @Cacheable(value = "roadsWithAtm", key = "#city")
    @GetMapping("/{city}/roads-with-atms")
    public ResponseEntity<?> getRoadsWithNearbyATMs(@PathVariable String city) {
        return fetchRoadData(city, "_roads_with_nearby_atms_bank_buffer");
    }

    // ----------------------------------- Hotel -----------------------------------

    @Cacheable(value = "roadsWithHotel", key = "#city")
    @GetMapping("/{city}/roads-with-hotel")
    public ResponseEntity<?> getRoadsWithNearbyHotel(@PathVariable String city) {
        return fetchRoadData(city, "_roads_with_nearby_hotel");
    }

    // ----------------------------------- Hospital -----------------------------------

    @Cacheable(value = "roadsWithHospital", key = "#city")
    @GetMapping("/{city}/roads-with-hospital")
    public ResponseEntity<?> getRoadsWithNearbyHospital(@PathVariable String city) {
        return fetchRoadData(city, "_roads_with_nearby_hospital");
    }

    // ----------------------------------- Education -----------------------------------

    @Cacheable(value = "roadsWithEducation", key = "#city")
    @GetMapping("/{city}/roads-with-education")
    public ResponseEntity<?> getRoadsWithNearbyEducation(@PathVariable String city) {
        return fetchRoadData(city, "_roads_with_nearby_education");
    }

    // ----------------------------------- Park -----------------------------------

    @Cacheable(value = "roadsWithPark", key = "#city")
    @GetMapping("/{city}/roads-with-park")
    public ResponseEntity<?> getRoadsWithNearbyPark(@PathVariable String city) {
        return fetchRoadData(city, "_roads_with_nearby_park");
    }

    // ----------------------------------- Shared method -----------------------------------

    private ResponseEntity<?> fetchRoadData(String city, String suffix) {
        try {
            city = city.trim().toLowerCase();
            String schema;

            switch (city) {
                case "aligarh":
                    schema = "aligarh_nn";
                    break;
                case "lucknow":
                    schema = "public";
                    break;
                case "kanpur":
                    schema = "kanpur_nn";
                    break;
                case "ayodhya":
                    schema = "ayodhya_nn";
                    break;
                case "shahjahanpur":
                    schema = "shahjahanpur_nn";
                    break; 
                case "gorakhpur":
                    schema = "gorakhpur_nn";
                    break; 
                case "jhansi":
                    schema = "jhansi_nn";
                    break; 
                case "prayagraj":
                    schema = "prayagraj_nn";
                    break; 
                case "agra":
                    schema = "agra_nn";
                    break; 
                case "ghaziabad":
                    schema = "ghaziabad_nn";
                    break; 
                case "bareilly":
                    schema = "bareilly_nn";
                    break;
                case "meerut":
                    schema = "meerut_nn";
                    break;
                case "mathura":
                    schema = "mathura_nn";
                    break;
                case "saharanpur":
                    schema = "saharanpur_nn";
                    break;
                case "moradabad":
                    schema = "moradabad_nn";
                    break;
                case "firozabad":
                    schema = "firozabad_nn";
                    break;
                case "varanasi":
                    schema = "varanasi_nn";
                    break;
                default:
                    return ResponseEntity.badRequest()
                            .body("❌ Unsupported city: " + city + ". Only 'lucknow' or 'aligarh' are supported.");
            }

            String tableName = city + suffix;

            String sql = "SELECT "
                    + "gid, road_id, zone_no, zone_name, rowcls,ward_no, ward_name, road_name, ownership, condition, "
                    + "category, material, carriage_w, cus, length_km, row_apr, row_meter, yoc, "
                    + "ST_AsText(geom) AS geom "
                    + "FROM " + schema + "." + tableName + ";";

            System.out.println("🚀 Fetching from database for: " + city + " | " + suffix);
            List<Map<String, Object>> roads = jdbcTemplate.queryForList(sql);

            if (roads.isEmpty()) {
                return ResponseEntity.status(404)
                        .body("⚠️ No records found in " + schema + "." + tableName);
            }

            Map<String, Object> meta = new HashMap<>();
            meta.put("count", roads.size());

            List<Object> response = new ArrayList<>();
            response.add(meta);
            response.addAll(roads);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body("❌ View not found or not created yet for " + city);
        }
    }

    // Optional: clear specific cache if data updates in DB
    @CacheEvict(value = {"roadsWithAtm", "roadsWithHotel", "roadsWithHospital", "roadsWithEducation", "roadsWithPark"}, key = "#city")
    @DeleteMapping("/{city}/clear-cache")
    public ResponseEntity<?> clearCache(@PathVariable String city) {
        return ResponseEntity.ok("🧹 Cache cleared for " + city);
    }
}
