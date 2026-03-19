package com.example.LKO_NN.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.example.LKO_NN.model.Road;
import com.example.LKO_NN.repository.kanpurRoadRepository;

@Service
public class kanpurRoadMobileService {
	
	@Autowired
	private kanpurRoadRepository roadRepositorymobile;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	public Map<String, Object> confirmRoadSelection(String roadId) {
		Map<String, Object> result = new HashMap<>();

		Optional<Road> optionalRoad = roadRepositorymobile.findByRoadId(roadId);

		if (optionalRoad.isEmpty()) {
			throw new NoSuchElementException("Road not found with ID: " + roadId);
		}

		Road road = optionalRoad.get();

		if (Boolean.TRUE.equals(road.getIsConfirmed())) {
			result.put("alreadyConfirmed", true);
			result.put("confirmedAt", road.getConfirmedAt());
		} else {
			road.setIsConfirmed(true);
			road.setConfirmedAt(LocalDateTime.now());
			roadRepositorymobile.save(road);

			result.put("alreadyConfirmed", false);
			result.put("confirmedAt", road.getConfirmedAt());
		}

		result.put("roadId", roadId);
		return result;
	}
	
	

	private void ensureArchiveTable(String schema, String city) {

	    String mainTable    = city + "_road_net";
	    String archiveTable = city + "_road_net_archive";

	    // ✅ FIRST: ensure columns on MAIN table
	    ensureMobileLocationColumns(schema, mainTable);

	    String checkTable = """
	        SELECT EXISTS (
	            SELECT 1 FROM information_schema.tables
	            WHERE table_schema = ? AND table_name = ?
	        )
	    """;

	    Boolean exists = jdbc.queryForObject(checkTable, Boolean.class, schema, archiveTable);

	    if (!exists) {
	        System.out.println("📦 Creating archive table: " + schema + "." + archiveTable);

	        jdbc.execute(
	            "CREATE TABLE " + schema + "." + archiveTable +
	            " AS TABLE " + schema + "." + mainTable + " WITH NO DATA"
	        );

	        jdbc.execute(
	            "ALTER TABLE " + schema + "." + archiveTable +
	            " ADD COLUMN archived_at TIMESTAMP DEFAULT NOW()," +
	            " ADD COLUMN archived_by TEXT"
	        );
	    }

	    // ✅ SECOND: enforce columns on ARCHIVE table
	    ensureMobileLocationColumns(schema, archiveTable);

	    // archived_at safety
	    String checkCol = """
	        SELECT EXISTS (
	            SELECT 1 FROM information_schema.columns
	            WHERE table_schema = ? AND table_name = ?
	              AND column_name = 'archived_at'
	        )
	    """;

	    Boolean hasCol = jdbc.queryForObject(checkCol, Boolean.class, schema, archiveTable);

	    if (!hasCol) {
	        jdbc.execute(
	            "ALTER TABLE " + schema + "." + archiveTable +
	            " ADD COLUMN archived_at TIMESTAMP," +
	            " ADD COLUMN archived_by TEXT"
	        );
	    }
	}


	private void ensureLogTable() {

		String checkTableSql = "SELECT EXISTS (" + "SELECT FROM information_schema.tables "
				+ "WHERE table_schema = 'public' AND table_name = 'road_update_log'" + ")";

		Boolean exists = jdbc.queryForObject(checkTableSql, Boolean.class);

		if (!exists) {
			System.out.println("📝 Creating log table dynamically: public.road_update_log");

			jdbc.execute("CREATE TABLE public.road_update_log (" + " log_id SERIAL PRIMARY KEY,"
					+ " road_id VARCHAR(100)," + " field_name TEXT," + " old_value TEXT," + " new_value TEXT,"
					+ " updated_by TEXT," + " updated_at TIMESTAMP DEFAULT NOW()," + " nagar_nigam TEXT)");
			return;
		}

		String colExists = "SELECT EXISTS (" + "SELECT FROM information_schema.columns "
				+ "WHERE table_schema = 'public' AND table_name = 'road_update_log' "
				+ "AND column_name = 'nagar_nigam')";

		Boolean colFound = jdbc.queryForObject(colExists, Boolean.class);

		if (!colFound) {
			jdbc.execute("ALTER TABLE public.road_update_log ADD COLUMN nagar_nigam TEXT");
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



	private static final Set<String> NUMERIC_COLUMNS = Set.of("yoc", "length_met", "row_meter", "row_apr",
			"carriage_w",  "mob_latitude",
	        "mob_longitude");

	public void updateRoadData(String nagarNigam, String roadId, Map<String, Object> updatedData, String user) {

		String schema = nagarNigam.equalsIgnoreCase("lucknow_nn") ? "public" : nagarNigam;
		String city = nagarNigam.replace("_nn", "");
		String table = city + "_road_net";

		ensureArchiveTable(schema, city);
		ensureLogTable();

		String archiveTable = city + "_road_net_archive";

		// Get previous values for logging
		Map<String, Object> oldData = jdbc.queryForMap("SELECT * FROM " + schema + "." + table + " WHERE road_id = ?",
				roadId);

		// --------------------------- ARCHIVE INSERT ------------------------------
		String archiveSql =
		        "INSERT INTO " + schema + "." + archiveTable + " ("
		                + "road_id, road_name, category, condition, yoc, major_land,"
		                + "zone_no, zone_name, ward_no, ward_name,"
		                + "ownership, own_class, material, length_met, material_c, cus,"
		                + "row_meter, row_apr, carriage_w, drain, drain_type, drain_mtrl,"
		                + "foothpath, manhole, median, transforme, rmu, electric_p,"
		                + "strt_slr_l, hp_well, gov_office, edu_instit, bank_atm,"
		                + "hospital, stadium, park, reli_place, graveyard, transport,"
		                + "water_body, park_name, park_ownership,"
		                + "mob_latitude, mob_longitude,"
		                + "geom, archive_date, updated_by"
		                + ") SELECT "
		                + "road_id, road_name, category, condition, yoc, major_land,"
		                + "zone_no, zone_name, ward_no, ward_name,"
		                + "ownership, own_class, material,"
		                + "CASE WHEN length_met IS NOT NULL THEN length_met::numeric ELSE NULL END,"
		                + "material_c, cus,"
		                + "CASE WHEN row_meter IS NOT NULL THEN row_meter::numeric ELSE NULL END,"
		                + "row_apr, carriage_w, drain, drain_type, drain_mtrl,"
		                + "foothpath, manhole, median, transforme, rmu, electric_p,"
		                + "strt_slr_l, hp_well, gov_office, edu_instit, bank_atm,"
		                + "hospital, stadium, park, reli_place, graveyard, transport,"
		                + "water_body, park_name, park_ownership,"
		                + "mob_latitude, mob_longitude,"
		                + "geom, NOW(), ?"
		                + " FROM " + schema + "." + table
		                + " WHERE road_id = ?";


		jdbc.update(archiveSql, user, roadId);
		
		

		// --------------------------- LOG UPDATES --------------------------------
		List<Object[]> logBatch = new ArrayList<>();

		for (String key : updatedData.keySet()) {
			Object newVal = updatedData.get(key);
			Object oldVal = oldData.get(key);

			if (newVal != null && !newVal.toString().equals(Objects.toString(oldVal, ""))) {
				logBatch.add(new Object[] { roadId, key, Objects.toString(oldVal, ""), Objects.toString(newVal, ""),
						user, nagarNigam });
			}
		}

		if (!logBatch.isEmpty()) {
			jdbc.batchUpdate("INSERT INTO public.road_update_log "
					+ "(road_id, field_name, old_value, new_value, updated_by, nagar_nigam) " + "VALUES (?,?,?,?,?,?)",
					logBatch);
		}

		// ---------------------------- FINAL UPDATE ------------------------------
		StringBuilder sql = new StringBuilder("UPDATE " + schema + "." + table + " SET ");
		List<Object> params = new ArrayList<>();

		for (Map.Entry<String, Object> entry : updatedData.entrySet()) {
			String field = entry.getKey();
			Object value = entry.getValue();

			if (NUMERIC_COLUMNS.contains(field)) {

				if (value == null || value.toString().trim().isEmpty()) {
					sql.append(field).append(" = NULL, ");
				} else {
					try {
						sql.append(field).append(" = ?, ");
						params.add(Double.parseDouble(value.toString()));
					} catch (Exception e) {
						sql.append(field).append(" = NULL, ");
					}
				}

			} else {

				if (value == null || value.toString().trim().isEmpty()) {
					sql.append(field).append(" = NULL, ");
				} else {
					sql.append(field).append(" = ?, ");
					params.add(value);
				}
			}
		}

		sql.setLength(sql.length() - 2);
		sql.append(" WHERE road_id = ?");
		params.add(roadId);

		jdbc.update(sql.toString(), params.toArray());
	}


}
