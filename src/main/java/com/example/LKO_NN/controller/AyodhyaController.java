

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


import com.example.LKO_NN.service.LocationService;
import com.example.LKO_NN.security.RequireAuth;

	
	
	@RestController
	@RequestMapping("/Ayodhya")
	public class AyodhyaController {

		@Autowired
		private JdbcTemplate jdbcTemplate;

		
		@Autowired
		private LocationService locationservice;


		private static final Logger logger = LoggerFactory.getLogger(AyodhyaController.class);

		@GetMapping("/checkapi")
		public String checkapi() {
			return "War Working !";
		}

		



//
//		//	@CrossOrigin(origins = "*")
//	@RequireAuth
//	    @PostMapping("/getPriorityName")
//	    public Map<String, Object> getPriorityName(String priority) {
//	        Map<String, Object> map = new HashMap<String, Object>();
//	        List<Map<String, Object>> survey_num_list = jdbcTemplate.queryForList(
//	                "SELECT * , ST_AsText(geom) as geom_wkt from ayodhya_nn.ann_240824_scores WHERE priority = '" + priority + "'");
//	        try {
//	            if (survey_num_list == null || survey_num_list.size() == 0) {
//	                map.put("status", true);
//	                map.put("message", "Data not available !");
//	                map.put("data", survey_num_list);
//	                map.put("total_records", survey_num_list.size());
//	            } else {
//	                map.put("status", true);
//	                map.put("message", "Data Found !");
//	                map.put("data", survey_num_list);
//	                map.put("total_records", survey_num_list.size());
//	            }
//	        } catch (Exception e) {
//	            map.put("status", false);
//	            map.put("message", e.getLocalizedMessage());
//	        }
//	        return map;
//	    }
//		
		
				
			//---------------------------------------------------- Amenities ------------------------------------------------------------------------------------------//
					


	//	//	//	@CrossOrigin(origins = "*")
	@RequireAuth
//	@RequireAuth
		@GetMapping("/getLocationData")
		public Map<String, Object> getLocationData(@RequestParam("type") String type) {
		    // Decide which table to query based on the requested type
		    String tableName = getTableNameByType(type);

		    if (tableName != null) {
		   
		        return locationservice.getLocationData("ayodhya_nn", tableName);
		    } else {
		        // Handle invalid type requests gracefully
		        Map<String, Object> errorResponse = new HashMap<>();
		        errorResponse.put("status", false);
		        errorResponse.put("message", "Invalid location type requested");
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
			case "charging":
				return "car_charging";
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
//	            case "police":
//	                return "police_station";
			default:
				return null; // If type is invalid, return null
			}
		}
					
					
					//	@CrossOrigin(origins = "*")
	@RequireAuth
					@GetMapping("/getPark_newName")
					public Map<String, Object> getPark_newName() {
						Map<String, Object> map = new HashMap<>();
						try {
							List<Map<String, Object>> state = jdbcTemplate
									.queryForList("SELECT name, ST_AsText(ST_Transform(geom, 4326)) AS geom_point FROM ayodhya_nn.park;");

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
					
					
					// -------------------------------------------------Kanpur road-----------------------------------------------------------------------------------------------------------------//
							//	@CrossOrigin(origins = "*")
	@RequireAuth
							@PostMapping("/getData")
							public ResponseEntity<Map<String, Object>> getData(@RequestParam String column, @RequestParam String value) {

							    Map<String, Object> response = new HashMap<>();

							    try {
							        List<String> allowedColumns = Arrays.asList("condition", "category", "material", "ownership",
							                "ward_no", "cus");

							        if (!allowedColumns.contains(column)) {
							            response.put("status", false);
							            response.put("message", "Invalid column name.");
							            response.put("data", new ArrayList<>());
							            return ResponseEntity.badRequest().body(response);
							        }

							        List<Map<String, Object>> roadData;

							        if (column.equals("ward_no") || column.equals("material")) {
							            // Multi-value match logic
							            String sql = "SELECT *, ST_AsText(geom) AS geom_wkt " +
							                         "FROM ayodhya_nn.ayodhya_road_net " +
							                         "WHERE " + column + " = ? " +
							                         "OR " + column + " ILIKE ? " +
							                         "OR " + column + " ILIKE ? " +
							                         "OR " + column + " ILIKE ? " +
							                         "OR " + column + " ILIKE ?";

							            roadData = jdbcTemplate.queryForList(sql, value, "%/" + value, value + "/%", "%/" + value + "/%", value);

							        } else {
							            String sql = "SELECT *, ST_AsText(geom) AS geom_wkt FROM ayodhya_nn.ayodhya_road_net WHERE " + column + " = ?";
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


							//	@CrossOrigin(origins = "*")
	@RequireAuth
							@PostMapping("/getDataByZoneAndFilter")
							public ResponseEntity<Map<String, Object>> getDataByZoneAndFilter(@RequestParam String zone_no,
									@RequestParam String column, @RequestParam String value) {
				
								Map<String, Object> response = new HashMap<>();
				
								try {
									List<String> validColumns = Arrays.asList("zone_no", "condition", "category", "material", "ownership",
											"cus");
				
									if (!validColumns.contains(column.toLowerCase())) {
										response.put("status", false);
										response.put("message", "Invalid column name!");
										response.put("data", new ArrayList<>());
										return ResponseEntity.badRequest().body(response);
									}
				
									List<Map<String, Object>> roadData;
				
									if (Arrays.asList("condition", "Category", "material", "ownership").contains(column)) {
										// ✅ Smart match for multi-value columns (Java 8 compatible)
										String query = "SELECT *, ST_AsText(geom) AS geom_wkt " + "FROM ayodhya_nn.ayodhya_road_net " + "WHERE zone_no = ? "
												+ "AND (" + column + " = ? " + "OR " + column + " ILIKE ? " + "OR " + column + " ILIKE ? "
												+ "OR " + column + " ILIKE ? " + "OR " + column + " ILIKE ?" + ")";
				
										roadData = jdbcTemplate.queryForList(query, zone_no, value, "%/" + value, value + "/%",
												"%/" + value + "/%", value);
									} else {
										// ✅ Simple query for exact match
										String query = "SELECT *, ST_AsText(geom) AS geom_wkt FROM ayodhya_nn.ayodhya_road_net WHERE zone_no = ? AND "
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

							//	@CrossOrigin(origins = "*")
	@RequireAuth
							@PostMapping("/getDataByWardAndFilter")
							public ResponseEntity<Map<String, Object>> getDataByWardAndFilter(@RequestParam String ward_no,
									@RequestParam String column, @RequestParam String value) {

								Map<String, Object> response = new HashMap<>();

								try {
									List<String> validColumns = Arrays.asList("ward_no", "condition", "material", "ownership", "category",
											"cus");

									if (!validColumns.contains(column.toLowerCase())) {
										response.put("status", false);
										response.put("message", "Invalid column name!");
										response.put("data", new ArrayList<>());
										return ResponseEntity.badRequest().body(response);
									}

									List<Map<String, Object>> roadData;

									if (column.equalsIgnoreCase("ward_no")) {
										// ✅ Smart match for ward_no field where ward_no can be 'ward21/44/53'
										String query = "SELECT *, ST_AsText(geom) AS geom_wkt " + "FROM ayodhya_nn.ayodhya_road_net " + "WHERE ( "
												+ "ward_no = ? " + "OR ward_no ILIKE ? " + "OR ward_no ILIKE ? " + "OR ward_no ILIKE ? "
												+ "OR ward_no ILIKE ? " + ")";

										roadData = jdbcTemplate.queryForList(query, ward_no, "%/" + ward_no, ward_no + "/%",
												"%/" + ward_no + "/%", ward_no);
									} else if (Arrays.asList("condition", "type", "material", "ownership").contains(column.toLowerCase())) {
										// ✅ Smart match for multi-value material/condition/type
										String query = "SELECT *, ST_AsText(geom) AS geom_wkt " + "FROM ayodhya_road_net " + "WHERE ( "
												+ "ward_no = ? " + "OR ward_no ILIKE ? " + "OR ward_no ILIKE ? " + "OR ward_no ILIKE ? "
												+ "OR ward_no ILIKE ? " + ") " + "AND ( " + column + " = ? " + "OR " + column + " ILIKE ? "
												+ "OR " + column + " ILIKE ? " + "OR " + column + " ILIKE ? " + "OR " + column + " ILIKE ? "
												+ ")";

										roadData = jdbcTemplate.queryForList(query, ward_no, "%/" + ward_no, ward_no + "/%",
												"%/" + ward_no + "/%", ward_no, value, "%/" + value, value + "/%", "%/" + value + "/%", value);
									} else {
										// ✅ Simple fallback (exact match for both ward_no and column)
										String query = "SELECT *, ST_AsText(geom) AS geom_wkt FROM ayodhya_nn.ayodhya_road_net WHERE ward_no = ? AND "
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
							
							
							//	@CrossOrigin(origins = "*")
	@RequireAuth
							@PostMapping("/getAlltypeName")
							public Map<String, Object> getAlltypeName() {
								Map<String, Object> map = new HashMap<>();
								List<Map<String, Object>> surveyNumList;
								try {
									// Fetch all records without filtering by priority
									surveyNumList = jdbcTemplate
											.queryForList("Select *,ST_AsText(geom) AS geom_wkt FROM  ayodhya_nn.ayodhya_road_net "
//						            "SELECT t1.*, t2.*, ST_AsText(t1.geom) AS geom_wkt FROM zone4_road_query1 t1 " +
//						            "INNER JOIN zonenew t2 ON t1.gis_road_i = t2.gis_road_i"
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

					// ---------------------------------------------------- get all Summary data for jhansi ------------------------------------------------------------------

							//	@CrossOrigin(origins = "*")
	@RequireAuth
							@GetMapping("/getTotalZone")
							public Map<String, Object> getTotalZone() {
								Map<String, Object> response = new HashMap<>();
								try {
									String sql = "SELECT " + " COUNT(DISTINCT zone_no) AS zone_count, "
											+ " COUNT(DISTINCT ward_no) AS ayo_ward, " + " SUM(length_km) AS total_length_km, "
											+ " COUNT(*) AS total_length_count, "
											
											+ " COUNT(CASE WHEN condition = 'Poor' THEN 1 END) AS condition_count_red, "
											+ " COUNT(CASE WHEN condition = 'Good' THEN 1 END) AS condition_count_green, "
											+ " COUNT(CASE WHEN condition = 'Moderate' THEN 1 END) AS condition_count_yellow, "
										//	+ " COUNT(CASE WHEN condition = 'NA' THEN 1 END) AS condition_count_na, "
											
											
											//+ " COUNT(CASE WHEN material = 'NA' THEN 1 END) AS count_NA, "
											+ " COUNT(CASE WHEN material = 'CC' THEN 1 END) AS count_cc, "
											+ " COUNT(CASE WHEN material = 'BOE' THEN 1 END) AS count_boe, "
											+ " COUNT(CASE WHEN material = 'Interlocking' THEN 1 END) AS count_interlocking, "
											+ " COUNT(CASE WHEN material = 'Kachcha' THEN 1 END) AS count_kachcha, "
											+ " COUNT(CASE WHEN material = 'Bitumen' THEN 1 END) AS count_bitumen, "
											
											+ " COUNT(CASE WHEN ownership = 'ANN' THEN 1 END) AS count_ann, "
											+ " COUNT(CASE WHEN ownership = 'PWD' THEN 1 END) AS count_pwd, "
											+ " COUNT(CASE WHEN ownership = 'Railway' THEN 1 END) AS count_railway, "
											+ " COUNT(CASE WHEN ownership = 'Private Road' THEN 1 END) AS count_pvt, "
											+ " COUNT(CASE WHEN ownership = 'Department Roads' THEN 1 END) AS count_department, "
											+ " COUNT(CASE WHEN ownership = 'UPSBC Ltd.' THEN 1 END) AS count_grid, "
										//	+ " COUNT(CASE WHEN ownership = 'Institutional Roads' THEN 1 END) AS count_Institutional_Roads, "
											+ " COUNT(CASE WHEN ownership = 'NHAI' THEN 1 END) AS count_NHAI, "
																	
//											+ " COUNT(CASE WHEN cus = 'Nagar Palika' THEN 1 END) AS count_nagar_palika, "
										//	+ " COUNT(CASE WHEN cus = 'PWD' THEN 1 END) AS count_cus_pwd, "
										//	+ " COUNT(CASE WHEN cus = 'Nagar Nigam Nidhi' THEN 1 END) AS count_cus_nnn, "
//											+ " COUNT(CASE WHEN cus = 'Vidhayak Nidhi' THEN 1 END) AS count_cus_vidhayak , "
//											+ " COUNT(CASE WHEN cus = 'NHAI' THEN 1 END) AS count_cus_NHAI, "
										//	+ " COUNT(CASE WHEN cus = 'SFC' THEN 1 END) AS count_cus_SFC, "
//											+ " COUNT(CASE WHEN cus = 'Jila Panchayat' THEN 1 END) AS count_cus_Jila_Panchayat, "
										//	+ " COUNT(CASE WHEN cus = 'ADA' THEN 1 END) AS count_cus_ADA, "
//											+ " COUNT(CASE WHEN cus = 'UPSLDA' THEN 1 END) AS count_cus_UPSLDA, "
											+ " COUNT(CASE WHEN cus = 'NA' THEN 1 END) AS count_cus_na, "
										//	+ " COUNT(CASE WHEN cus NOT IN('SFC','ADA','PWD','NA','Nagar Nigam Nidhi') THEN 1 END) AS count_cus_others," 
											
											+ " COUNT(CASE WHEN category = 'Local Street' THEN 1 END) AS count_local_street, "
											+ " COUNT(CASE WHEN category = 'Collector' THEN 1 END) AS count_collector, "
											//+ " COUNT(CASE WHEN category = 'NA' THEN 1 END) AS count_expressway, "
											+ " COUNT(CASE WHEN category = 'Arterial' THEN 1 END) AS count_arterial, "
											+ " COUNT(CASE WHEN category = 'Sub Arterial' THEN 1 END) AS count_subarterial "
											+ "FROM ayodhya_nn.ayodhya_road_net where ward_no not like '%,%' and ward_no not like '%.%'";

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

							//	@CrossOrigin(origins = "*")
	@RequireAuth
							@GetMapping("/getZoneData")
							public Map<String, Object> getZoneData(@RequestParam String zone_no) {
								Map<String, Object> response = new HashMap<>();
								try {
									String sql = "SELECT "
								//+ "   COUNT(CASE WHEN type = 'Major City Road' THEN 1 END) AS total_major_sum, "
										//	+ "   COUNT(CASE WHEN type = 'Minor City Road' THEN 1 END) AS total_minor_sum, "
											+ "   COUNT(length_km) AS total_no_of_roads, " + "   COALESCE(SUM(length_km), 0) AS length_km, "
											+ "   COUNT(CASE WHEN condition = 'Good' THEN 1 END) AS count_green, "
											+ "   COUNT(CASE WHEN condition = 'Poor' THEN 1 END) AS count_red, "
											+ "   COUNT(CASE WHEN condition = 'Moderate' THEN 1 END) AS count_yellow, "
										//	+ "   COUNT(CASE WHEN condition = 'NA' THEN 1 END) AS count_na, "
											
											+ "   COUNT(CASE WHEN material = 'BOE' THEN 1 END) AS BOE, "
											+ "   COUNT(CASE WHEN material = 'CC' THEN 1 END) AS CC, "
											+ "   COUNT(CASE WHEN material = 'Interlocking' THEN 1 END) AS Interlocking, "
											+ "   COUNT(CASE WHEN material = 'Bitumen' THEN 1 END) AS Bitumen, "
											+ "   COUNT(CASE WHEN material = 'Kachcha' THEN 1 END) AS Kachcha, "
										//	+ "   COUNT(CASE WHEN material = 'NA' THEN 1 END) AS count_na, "
											
											+ " COUNT(CASE WHEN ownership = 'ANN' THEN 1 END) AS count_ann, "
											+ " COUNT(CASE WHEN ownership = 'PWD' THEN 1 END) AS count_pwd, "
											+ " COUNT(CASE WHEN ownership = 'Railway' THEN 1 END) AS count_railway, "
											+ " COUNT(CASE WHEN ownership = 'Private Road' THEN 1 END) AS count_pvt, "
										//	+ " COUNT(CASE WHEN ownership = 'Department Roads' THEN 1 END) AS count_Department_Roads, "
											+ " COUNT(CASE WHEN ownership = 'UPSBC Ltd.' THEN 1 END) AS count_grid, "
										//	+ " COUNT(CASE WHEN ownership = 'Institutional Roads' THEN 1 END) AS count_Institutional_Roads, "
											+ " COUNT(CASE WHEN ownership = 'NHAI' THEN 1 END) AS count_NHAI, "
																	
										//	+ " COUNT(CASE WHEN cus = 'P.W.D' THEN 1 END) AS count_cus_pwd, "
										//	+ " COUNT(CASE WHEN cus = 'Nagar Nigam Nidhi' THEN 1 END) AS count_cus_nnn, "
//											+ " COUNT(CASE WHEN cus = 'Vidhayak Nidhi' THEN 1 END) AS count_cus_vidhayak , "
//											+ " COUNT(CASE WHEN cus = 'NHAI' THEN 1 END) AS count_cus_NHAI, "
										//	+ " COUNT(CASE WHEN cus = 'SFC' THEN 1 END) AS count_cus_SFC, "
//											+ " COUNT(CASE WHEN cus = 'Jila Panchayat' THEN 1 END) AS count_cus_Jila_Panchayat, "
//											+ " COUNT(CASE WHEN cus = 'RES' THEN 1 END) AS count_cus_RES, "
		                                //    + " COUNT(CASE WHEN cus = 'ADA' THEN 1 END) AS count_cus_ADA, "

//											+ " COUNT(CASE WHEN cus = 'UPSLDA' THEN 1 END) AS count_cus_UPSLDA, "
											+ " COUNT(CASE WHEN cus = 'NA' THEN 1 END) AS count_cus_na, "
										//	+ " COUNT(CASE WHEN cus NOT IN('SFC','ADA','PWD','NA','Nagar Nigam Nidhi') THEN 1 END) AS count_cus_others," 
											
											+ " COUNT(CASE WHEN category = 'Local Street' THEN 1 END) AS count_local_street, "
											+ " COUNT(CASE WHEN category = 'Collector' THEN 1 END) AS count_collector, "
											//+ " COUNT(CASE WHEN category = 'NA' THEN 1 END) AS count_expressway, "
											+ " COUNT(CASE WHEN category = 'Arterial' THEN 1 END) AS count_arterial, "
											+ " COUNT(CASE WHEN category = 'Sub Arterial' THEN 1 END) AS count_subarterial "
											+ "FROM ayodhya_nn.ayodhya_road_net " + "WHERE zone_no = ?";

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

							//	@CrossOrigin(origins = "*")
	@RequireAuth
							@GetMapping("/getZoneWardData")
							public Map<String, Object> getZoneWardData(@RequestParam String zone_no, @RequestParam String ward_no) {
								Map<String, Object> response = new HashMap<>();
								try {
									String sql = "SELECT "
											+ "   COUNT(length_km) AS total_no_of_roads, " + "   COALESCE(SUM(length_km), 0) AS length_km, "
											
											+ "   COUNT(CASE WHEN condition = 'Good' THEN 1 END) AS count_green, "
											+ "   COUNT(CASE WHEN condition = 'Poor' THEN 1 END) AS count_red, "
											+ "   COUNT(CASE WHEN condition = 'Moderate' THEN 1 END) AS count_yellow, "
										//	+ "   COUNT(CASE WHEN condition = 'NA' THEN 1 END) AS count_na, "
											
											+ "   COUNT(CASE WHEN material = 'BOE' THEN 1 END) AS count_boe, "
											+ "   COUNT(CASE WHEN material = 'CC' THEN 1 END) AS count_cc, "
											+ "   COUNT(CASE WHEN material = 'Interlocking' THEN 1 END) AS count_interlocking, "
											+ "   COUNT(CASE WHEN material = 'Kachcha' THEN 1 END) AS count_kachcha, "
											+ "   COUNT(CASE WHEN material = 'Bitumen' THEN 1 END) AS count_bitumen, "
																
											+ "   COUNT(CASE WHEN ownership = 'ANN' THEN 1 END) AS count_ann, "
											+ "   COUNT(CASE WHEN ownership = 'PWD' THEN 1 END) AS count_pwd, "
											+ "   COUNT(CASE WHEN ownership = 'Railway' THEN 1 END) AS count_railway, "
											+ "   COUNT(CASE WHEN ownership = 'Private Road' THEN 1 END) AS count_pvt, "
											+ "   COUNT(CASE WHEN ownership = 'NHAI' THEN 1 END) AS count_nhai, "
										//	+ "   COUNT(CASE WHEN ownership = 'Development Authority' THEN 1 END) AS count_lda, "
										//	+ "   COUNT(CASE WHEN ownership = 'Defence' THEN 1 END) AS count_defence, "
											+ "   COUNT(CASE WHEN ownership = 'UPSBC Ltd.' THEN 1 END) AS count_grid, "
											
									
										//	+ "   COUNT(CASE WHEN cus = '14th Finance' THEN 1 END) AS count_14th, "
										//	+ "   COUNT(CASE WHEN cus = '15th Finance' THEN 1 END) AS count_15th, "
										//	+ "   COUNT(CASE WHEN cus = 'Nagar Nigam Nidhi' THEN 1 END) AS count_nnn, "
//											+ "   COUNT(CASE WHEN cus = 'Parshad Kota' THEN 1 END) AS count_parshad  , "
//											+ "   COUNT(CASE WHEN cus = 'Samgarah Vikas Nidhi' THEN 1 END) AS count_samgarah, "
										//	+ "   COUNT(CASE WHEN cus = 'PWD' THEN 1 END) AS count_cus_pwd, "
										//	+ "   COUNT(CASE WHEN cus = 'Private' THEN 1 END) AS count_cus_pvt, "
										//	+ "   COUNT(CASE WHEN cus = 'Duda' THEN 1 END) AS count_cus_duda, "
										//	+ "   COUNT(CASE WHEN cus = 'LDA' THEN 1 END) AS count_cus_lda, "
//											+ "   COUNT(CASE WHEN cus = 'RES' THEN 1 END) AS count_cus_res, "
//											+ "   COUNT(CASE WHEN cus = 'FFC' THEN 1 END) AS count_cus_ffc, "
											+ "   COUNT(CASE WHEN cus = 'NA' THEN 1 END) AS count_cus_na, "
//											+ "   COUNT(CASE WHEN cus = 'Awas Vikas Parishad' THEN 1 END) AS count_cus_awas, "
										//	+ "   COUNT(CASE WHEN cus = 'Railway' THEN 1 END) AS count_cus_railway, "
										//	+ " COUNT(CASE WHEN cus NOT IN('DUDA','LDA','PWD','NA','Nagar Nigam Nidhi','15th Finance','14th Finance','Railway') THEN 1 END) AS count_cus_others, "
											
											+ "   COUNT(CASE WHEN category = 'Local Street' THEN 1 END) AS count_local_street, "
											+ "   COUNT(CASE WHEN category = 'Collector' THEN 1 END) AS count_collector, "
											//+ "   COUNT(CASE WHEN category = 'NA' THEN 1 END) AS count_expressway, "
											+ "   COUNT(CASE WHEN category = 'Arterial' THEN 1 END) AS count_arterial, "
											+ "   COUNT(CASE WHEN category = 'Sub Arterial' THEN 1 END) AS count_subarterial "
											
											+ "FROM ayodhya_nn.ayodhya_road_net " + "WHERE zone_no = ? AND ward_no = ?";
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

//							@CrossOrigin(origins = "*")
//							@GetMapping("/getWards")
//							public Map<String, Object> getWards() {
//							    Map<String, Object> map = new HashMap<>();
//							    List<Map<String, Object>> ward_list;
//							    try {
//							        // Query to fetch all wards without relying on zone_no
//							        String sql = "SELECT DISTINCT ward_no FROM ayodhya_road_net"; // Adjust this query to suit your needs
//							        // Execute the query
//							        ward_list = jdbcTemplate.queryForList(sql);
//							        
//							        // Check if the wards list is empty
//							        if (ward_list == null || ward_list.isEmpty()) {
//							            map.put("status", true);
//							            map.put("message", "No wards found!");
//							            map.put("data", ward_list);
//							        } else {
//							            map.put("status", true);
//							            map.put("message", "Wards found!");
//							            map.put("data", ward_list);
//							        }
//							    } catch (Exception e) {
//							        // Log the exception and return error message
//							        map.put("status", false);
//							        map.put("message", "Error occurred: " + e.getLocalizedMessage());
//							        e.printStackTrace();
//							    }
//							    return map;
//							}
							
							
							//	@CrossOrigin(origins = "*")
	@RequireAuth
							@GetMapping("/getWards")
							public Map<String, Object> getWards() {
							    Map<String, Object> map = new HashMap<>();
							    List<Map<String, Object>> ward_list;
							    try {
							        // Query to fetch all wards without relying on zone_no
							        // Ensure the query treats 'ward_no' as a string (no numeric conversion)
							        String sql = "SELECT DISTINCT ward_no FROM ayodhya_nn.ayodhya_road_net ORDER BY ward_no ASC";  // This should work for both numeric and alphanumeric ward_no
							        
							        // Execute the query
							        ward_list = jdbcTemplate.queryForList(sql);
							        
							        // Check if the wards list is empty
							        if (ward_list == null || ward_list.isEmpty()) {
							            map.put("status", true);
							            map.put("message", "No wards found!");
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


							//	@CrossOrigin(origins = "*")
	@RequireAuth
							@GetMapping("/getZones")
							public Map<String, Object> getZones() {
								Map<String, Object> response = new HashMap<>();
								List<Map<String, Object>> zones;
								try {
									// Query to fetch all zones
									String sql = "SELECT DISTINCT zone_no FROM ayodhya_nn.ayodhya_road_net ORDER BY zone_no ASC"; // Assuming "zones"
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
							
							//	@CrossOrigin(origins = "*")
	@RequireAuth
							@GetMapping("/getWardsForZone")
							public Map<String, Object> getWardsForZone(@RequestParam String zone_no) {
								Map<String, Object> map = new HashMap<>();
								List<Map<String, Object>> ward_list;
								try {
									// Query to fetch wards based on zone_no
									String sql = "SELECT DISTINCT ward_no FROM ayodhya_nn.ayodhya_road_net WHERE zone_no = ?";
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

				// ---------------------------------------------------------- ZoneBoundary --------------------------------------------------------------------------------------------------------

							//	@CrossOrigin(origins = "*")
	@RequireAuth
							@GetMapping("/getZoneBoundary")
							public ResponseEntity<Map<String, Object>> getZoneBoundary(@RequestParam String zone_no) {
								Map<String, Object> response = new HashMap<>();
								try {
									String sql = "SELECT ST_AsGeoJSON(geom) AS geometry FROM ayodhya_nn.ayodhya_zone_boundary WHERE zone_no = ?";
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

							//	@CrossOrigin(origins = "*")
	@RequireAuth
							@GetMapping("/getWardBoundary")
							public ResponseEntity<Map<String, Object>> getWardBoundary(@RequestParam String ward_no) {
								Map<String, Object> response = new HashMap<>();
								try {
									String sql = "SELECT ST_AsGeoJSON(geom) AS geometry FROM ayodhya_nn.ayodhya_ward_boundary WHERE ward_no = ?";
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

							
	//--------------------------------------------------slum data-----------------------------------------------------------------------
							
							
							
							//	@CrossOrigin(origins = "*")
	@RequireAuth
							@PostMapping("/getSlumRoad")
							public Map<String, Object> getSlumRoad() {
							    Map<String, Object> map = new HashMap<>();
							    List<Map<String, Object>> surveyNumList;
							    try {
							        // Fetch all records without filtering by priority
							        surveyNumList = jdbcTemplate.queryForList(
							        		"SELECT * , ST_AsText(geom) as geom_wkt from ayodhya_nn.ann_slum_roads"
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
						   
							//	@CrossOrigin(origins = "*")
	@RequireAuth
							@PostMapping("/getSlumBoundry")
							public Map<String, Object>getSlumBoundry() {
							    Map<String, Object> map = new HashMap<>();
							    List<Map<String, Object>> surveyNumList;
							    try {
							        // Fetch all records without filtering by priority
							        surveyNumList = jdbcTemplate.queryForList(
							        		"SELECT * , ST_AsText(geom) as geom_point from ayodhya_nn.ann_slum_boundary"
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
							
							
							
							
							//	@CrossOrigin(origins = "*")
	@RequireAuth
							@PostMapping("/getAllDrainName")
							public Map<String, Object> getAllDrainName() {
							    Map<String, Object> map = new HashMap<>();
							    List<Map<String, Object>> surveyNumList;
							    try {
							        // Fetch all records without filtering by priority
							        surveyNumList = jdbcTemplate.queryForList(
							        		"Select * ,ST_AsText(geom) AS geom_wkt FROM ayodhya_nn.ann_drain"
//							          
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
							
							
							
//-------------------------------------------------------------------   Drain  filter -------------------------------------------------------------------------------------------------------//
							
						//	@CrossOrigin(origins = "*")
	@RequireAuth
						@PostMapping("/getDataDrain")
						public ResponseEntity<Map<String, Object>> getDataDrain(
						        @RequestParam(required = false) String column,
						        @RequestParam(required = false) String value) {

						    System.out.println("Column: " + column);
						    System.out.println("Value: " + value);

						       Map<String, Object> response = new HashMap<>();
						       try {
						           // :white_check_mark: Correct allowed columns list
						           List<String> allowedColumns = Arrays.asList("condition", "type", "material", "status","zone_no","ward_no");
						           if (!allowedColumns.contains(column)) {
						               response.put("status", false);
						               response.put("message", "Invalid column name.");
						               response.put("data", new ArrayList<>()); // :white_check_mark: Return empty array if invalid column
						               return ResponseEntity.badRequest().body(response);
						           }
						           // :white_check_mark: Secure SQL Query
						           String query = "SELECT *, ST_AsText(geom) AS geom_wkt FROM ayodhya_nn.ann_drain WHERE " + column + " = ?";
						           List<Map<String, Object>> roadData = jdbcTemplate.queryForList(query, value);
						           response.put("status", true);
						           response.put("message", roadData.isEmpty() ? "Data not available!" : "Data Found!");
						           response.put("data", roadData); // :white_check_mark: Ensure `data` key always exists
						           response.put("total_records", roadData.size());
						           return ResponseEntity.ok(response);
						       } catch (Exception e) {
						           response.put("status", false);
						           response.put("message", "Error: " + e.getMessage());
						           response.put("data", new ArrayList<>()); // :white_check_mark: Always return an array
						           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
						       }
						   }
							
							
							
							//	@CrossOrigin(origins = "*")
	@RequireAuth
							@PostMapping("/getDataByZoneAndFilter_Drain")
						   public ResponseEntity<Map<String, Object>> getDataByZoneAndFilter_Drain(
						           @RequestParam String zone_no,
						           @RequestParam String column,
						           @RequestParam String value) {
						       Map<String, Object> response = new HashMap<>();
						       try {
						           // :white_check_mark: Validate that only allowed columns are used to prevent SQL Injection
						           List<String> validColumns = Arrays.asList("zone_no","condition", "type", "material", "status");
						           if (!validColumns.contains(column.toLowerCase())) {
						               response.put("status", false);
						               response.put("message", "Invalid column name!");
						               return ResponseEntity.badRequest().body(response);
						           }
						           // :white_check_mark: Use a parameterized query for security
						           String query = "SELECT *, ST_AsText(geom) AS geom_wkt FROM ayodhya_nn.ann_drain " +
						                          "WHERE zone_no = ? AND " + column + " = ?";
						           List<Map<String, Object>> roadData = jdbcTemplate.queryForList(query, zone_no, value);
						           if (roadData.isEmpty()) {
						               response.put("status", true);
						               response.put("message", "No data found for the given Zone and Filter!");
						           } else {
						               response.put("status", true);
						               response.put("message", "Data found!");
						           }
						           response.put("data", roadData);
						           response.put("total_records", roadData.size());
						           return ResponseEntity.ok(response);
						       } catch (Exception e) {
						           response.put("status", false);
						           response.put("message", "Error: " + e.getMessage());
						           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
						       }
						   }
							
							
//						
							
							
							
							
				// --------------------------------------------------------- Road with Bank and ATM -----------------------------------------------------------------------------------------------

//							@CrossOrigin(origins = "*")
//							@PostMapping("/roads-with-atms")
//							public ResponseEntity<?> getRoadsWithNearbyATMs() {
//								try {
//									String fetchDataSQL = "SELECT "
//											+ "gid,ward_no,ward_name,road_name,ownership,condition,"
//											+ "category,material,cus,carriage_w,length_km,row_apr,row_meter,yoc,"
//											+ "ST_AsText(geom) AS geom " + 
//											"FROM ayodhya_nn.roads_with_nearby_atms_bank_buffer;";
		//
//									List<Map<String, Object>> roads = jdbcTemplate.queryForList(fetchDataSQL);
		//
//									List<Object> response = new ArrayList<>();
//									Map<String, Object> meta = new HashMap<>();
//									meta.put("count", roads.size());
//									response.add(meta);
//									response.addAll(roads);
		//
//									return ResponseEntity.ok(response);
		//
//								} catch (Exception e) {
//									return ResponseEntity.status(500).body(
//											"❌ View `roads_with_nearby_atms_bank_buffer` not found or not created yet. Please check logs.");
//								}
//							}

				// ----------------------------------------------------------- Road with hotel -------------------------------------------------------------------------------------------------------
							
			/*				@CrossOrigin(origins = "*")
							@PostMapping("/roads-with-hotel")
							public ResponseEntity<?> getRoadsWithNearbyHotel() {
								try {
									String fetchDataSQL = "SELECT "
											+ "gid,ward_no,ward_name,road_name,ownership,condition,"
											+ "category,material,carriage_w,cus,length_km,row_apr,row_meter,yoc,"
											+ "ST_AsText(geom) AS geom " + "FROM ayodhya_nn.roads_with_nearby_hotel;";

									List<Map<String, Object>> roads = jdbcTemplate.queryForList(fetchDataSQL);

									List<Object> response = new ArrayList<>();
									Map<String, Object> meta = new HashMap<>();
									meta.put("count", roads.size());
									response.add(meta);
									response.addAll(roads);

									return ResponseEntity.ok(response);

								} catch (Exception e) {
									return ResponseEntity.status(500)
											.body("❌ View `roads_with_nearby_hotel` not found or not created yet. Please check logs.");
								}
							}

				// -------------------------------------------------------------- Road With Hospital -----------------------------------------------------------------------------------------------
							@CrossOrigin(origins = "*")
							@PostMapping("/roads_with_hospital")
							public ResponseEntity<?> getRoadsWithNearbyHospital() {
								try {
									String fetchDataSQL = "SELECT "
											+ "gid,ward_no,ward_name,road_name,ownership,condition,"
											+ "category,material,carriage_w,cus,length_km,row_apr,row_meter,yoc,"
											+ "ST_AsText(geom) AS geom " + "FROM ayodhya_nn.roads_with_nearby_hospital;";

									List<Map<String, Object>> roads = jdbcTemplate.queryForList(fetchDataSQL);

									List<Object> response = new ArrayList<>();
									Map<String, Object> meta = new HashMap<>();
									meta.put("count", roads.size());
									response.add(meta);
									response.addAll(roads);

									return ResponseEntity.ok(response);

								} catch (Exception e) {
									return ResponseEntity.status(500)
											.body("❌ View `roads_with_nearby_hospital` not found or not created yet. Please check logs.");
								}
							}

				// ------------------------------------------------------------ Road With Education ---------------------------------------------------------------------------------------------------
							@CrossOrigin(origins = "*")
							@PostMapping("/roads-with-Education")
							public ResponseEntity<?> getRoadsWithNearbyEducation() {
								try {
									String fetchDataSQL = "SELECT "
											+ "gid,ward_no,ward_name,road_name,ownership,condition,"
											+ "category,material,carriage_w,cus,length_km,row_apr,row_meter,yoc,"
											+ "ST_AsText(geom) AS geom " + "FROM ayodhya_nn.roads_with_nearby_Education;";

									List<Map<String, Object>> roads = jdbcTemplate.queryForList(fetchDataSQL);

									List<Object> response = new ArrayList<>();
									Map<String, Object> meta = new HashMap<>();
									meta.put("count", roads.size());
									response.add(meta);
									response.addAll(roads);

									return ResponseEntity.ok(response);

								} catch (Exception e) {
									return ResponseEntity.status(500)
											.body("❌ View `roads_with_nearby_Education` not found or not created yet. Please check logs.");
								}
							}

				// ----------------------------------------------------------- Park with Road ----------------------------------------------------------------------------------------------------------

							@CrossOrigin(origins = "*")
							@PostMapping("/roads-with-Park")
							public ResponseEntity<?> getRoadsWithNearbyPark() {
								try {
									String fetchDataSQL = "SELECT "
											+ "gid,ward_no,ward_name,road_name,ownership,condition,"
											+ "category,material,carriage_w,cus,length_km,row_apr,row_meter,yoc,"
											+ "ST_AsText(geom) AS geom " + "FROM ayodhya_nn.roads_with_nearby_Park;";

									List<Map<String, Object>> roads = jdbcTemplate.queryForList(fetchDataSQL);

									List<Object> response = new ArrayList<>();
									Map<String, Object> meta = new HashMap<>();
									meta.put("count", roads.size());
									response.add(meta);
									response.addAll(roads);

									return ResponseEntity.ok(response);

								} catch (Exception e) {
									return ResponseEntity.status(500)
											.body("❌ View `roads_with_nearby_Park` not found or not created yet. Please check logs.");
								}
							}
					*/
							
							
							
	}			
							
	
	
	
	
	
	
	
	
	
	
	
	
	
	
							
							
							
			