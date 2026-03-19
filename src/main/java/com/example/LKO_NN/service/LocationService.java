package com.example.LKO_NN.service;



import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;



@Service
public class LocationService  {

  @Autowired
  private JdbcTemplate jdbcTemplate;

//  public Map<String, Object> getLocationData(String tableName) {
//      Map<String, Object> response = new HashMap<>();
//      try {
//          String query = String.format(
//              "SELECT name, address, ST_AsText(geom) as geom_point, zone_no, ward_no, phone_no FROM %s", tableName
//          );
//          List<Map<String, Object>> data = jdbcTemplate.queryForList(query);
//
//          response.put("status", true);
//          response.put("message", "Data Found!");
//          response.put("data", data);
//          response.put("total_records", data.size());
//      } catch (Exception e) {
//          response.put("status", false);
//          response.put("message", "Error retrieving data: " + e.getMessage());
//      }
//      return response;
//  }
//}
  
  
  public Map<String, Object> getLocationData(String schemaName, String tableName) {
	    Map<String, Object> response = new HashMap<>();
	    try {
	        List<String> allowedSchemas = Arrays.asList("public","aligarh_nn","kanpur_nn","ayodhya_nn","shahjahanpur_nn","gorakhpur_nn","jhansi_nn","prayagraj_nn","agra_nn","ghaziabad_nn","bareilly_nn","meerut_nn","mathura_nn","saharanpur_nn","moradabad_nn","firozabad_nn","varanasi_nn");

	        if (!allowedSchemas.contains(schemaName)) {
	            throw new IllegalArgumentException("Invalid schema name: " + schemaName);
	        }

	        // Quote schema and table to prevent fallback
	        String fullTable = String.format("\"%s\".\"%s\"", schemaName, tableName);

	        String query = String.format(
	            "SELECT name, address, ST_AsText(geom) AS geom_point, zone_no, ward_no, phone_no FROM %s",
	            fullTable
	        );

	        List<Map<String, Object>> data = jdbcTemplate.queryForList(query);

	        response.put("status", true);
	        response.put("message", "Data Found!");
	        response.put("data", data);
	        response.put("total_records", data.size());
	    } catch (Exception e) {
	        response.put("status", false);
	        response.put("message", "Error retrieving data: " + e.getMessage());
	    }
	    return response;
	}
}




