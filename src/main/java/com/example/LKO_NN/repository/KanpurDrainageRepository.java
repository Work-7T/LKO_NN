package com.example.LKO_NN.repository;

import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;


@Repository
public class KanpurDrainageRepository {
	
	
	@Autowired
	private JdbcTemplate jdbcTemplate;

	/*
	 * -------------------------------------------------- 1️⃣ FETCH DRAINS FOR MAP
	 * (gid + geometry) --------------------------------------------------
	 */
	public List<Map<String, Object>> getDrainsByZoneAndWard(String zoneName, String wardName, String wardNo

	) {
		String sql = """
				    SELECT
				        gid,
				        zone_name,
				        ward_name,
				        ward_no,
				COALESCE(is_updated, false) AS is_updated,   -- ✅ FIX
				        ST_AsGeoJSON(ST_Transform(geom, 4326)) AS geometry
				    FROM kanpur_nn.kanpur_drain
				    WHERE ward_no = ?
				      AND LOWER(TRIM(zone_name)) = LOWER(TRIM(?))
				      AND LOWER(TRIM(ward_name)) = LOWER(TRIM(?))
				      AND geom IS NOT NULL
				      AND ST_IsValid(geom);
				""";
		System.out.println("🔥 NEW DRAIN QUERY WITH GID IS RUNNING");

		return jdbcTemplate.queryForList(sql, wardNo, zoneName, wardName);
	}

	/*
	 * -------------------------------------------------- 2️⃣ FETCH SINGLE DRAIN
	 * (FORM PREFILL) --------------------------------------------------
	 */
	public Map<String, Object> getDrainByGid(Integer gid) {
		String sql = """
				    SELECT
				        gid,
				        zone_name,
				        ward_name,
				        ward_no,
				        zone_no,
				        material,
				        width,
				        depth,
				        condition,
				        const_year,
				        type,
				        ownership,
				        status,
				        length
				    FROM kanpur_nn.kanpur_drain
				    WHERE gid = ?;
				""";

		return jdbcTemplate.queryForMap(sql, gid);
	}

	/*-------------------------------------------------- 3️⃣ UPDATE DRAIN BY gid --------------------------------------------------*/
	public int updateDrain(Integer gid, Map<String, Object> payload, String updatedBy) {

		// 🔐 Ensure columns exist
		ensureUpdatedByColumn();
		ensureMobileLatLongColumns();
		ensureDrainSidesColumn();
		ensureRemarkColumn();   // ✅ ADD


		// ---------- SAFE PARSING ----------
		Double width = safeDouble(payload.get("width"));
		Double depth = safeDouble(payload.get("depth"));
		Double length = safeDouble(payload.get("length"));
		Integer constYear = safeInteger(payload.get("const_year"));
		Double mobLatitude = safeDouble(payload.get("mob_latitude"));
		Double mobLongitude = safeDouble(payload.get("mob_longitude"));

		// ✅ FIX: read correct key
		String drainSides = payload.get("drain_sides") == null ? null : payload.get("drain_sides").toString();
		String remark = payload.get("remark") == null ? null : payload.get("remark").toString().trim();

		if (updatedBy == null || updatedBy.isBlank()) {
			updatedBy = "mobile_unknown";
		}

		String sql = """
				    UPDATE kanpur_nn.kanpur_drain
				    SET
				        zone_name     = ?,
				        ward_name     = ?,
				        ward_no       = ?,
				        zone_no       = ?,
				        material      = ?,
				        width         = ?,
				        depth         = ?,
				        condition     = ?,
				        const_year    = ?,
				        type          = ?,
				        ownership     = ?,
				        status        = ?,
				        length        = ?,
				        drain_sides   = ?,   -- ✅ NOW SAVES
				        remark        = ?,   -- ✅ NEW
				        mob_latitude  = ?,
				        mob_longitude = ?,
				        is_updated    = TRUE,
				        updated_by    = ?,
				        updated_at    = now()
				    WHERE gid = ?;
				""";

		return jdbcTemplate.update(sql, payload.get("zone_name"), payload.get("ward_name"), payload.get("ward_no"),
				payload.get("zone_no"), payload.get("material"), width, depth, payload.get("condition"), constYear,
				payload.get("type"), payload.get("ownership"), payload.get("status"), length, drainSides, remark,

				mobLatitude, mobLongitude, updatedBy, gid);
	}

	private void ensureMobileLatLongColumns() {

		jdbcTemplate.execute("""
				    ALTER TABLE kanpur_nn.kanpur_drain
				    ADD COLUMN IF NOT EXISTS mob_latitude DOUBLE PRECISION;
				""");

		jdbcTemplate.execute("""
				    ALTER TABLE kanpur_nn.kanpur_drain
				    ADD COLUMN IF NOT EXISTS mob_longitude DOUBLE PRECISION;
				""");
	}

	private void ensureUpdatedByColumn() {

		String checkSql = """
				    SELECT EXISTS (
				        SELECT 1
				        FROM information_schema.columns
				        WHERE table_schema = 'kanpur_nn'
				          AND table_name   = 'kanpur_drain'
				          AND column_name  = 'updated_by'
				    );
				""";

		Boolean exists = jdbcTemplate.queryForObject(checkSql, Boolean.class);

		if (Boolean.FALSE.equals(exists)) {
			System.out.println("➕ Adding updated_by column to kanpur_nn.kanpur_drain");

			jdbcTemplate.execute("""
					    ALTER TABLE kanpur_nn.kanpur_drain
					    ADD COLUMN updated_by VARCHAR(100);
					""");
		}
	}

	private void ensureDrainSidesColumn() {

		jdbcTemplate.execute("""
				    ALTER TABLE kanpur_nn.kanpur_drain
				    ADD COLUMN IF NOT EXISTS drain_sides VARCHAR(50);
				""");
	}

	private void ensureRemarkColumn() {

		jdbcTemplate.execute("""
				    ALTER TABLE kanpur_nn.kanpur_drain
				    ADD COLUMN IF NOT EXISTS remark TEXT;
				""");
	}

	private Double safeDouble(Object value) {
		if (value == null)
			return null;

		String s = value.toString().trim();
		if (s.isEmpty())
			return null;

		try {
			return Double.valueOf(s);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private Integer safeInteger(Object value) {
		if (value == null)
			return null;

		String s = value.toString().trim();
		if (s.isEmpty())
			return null;

		try {
			return Integer.valueOf(s);
		} catch (NumberFormatException e) {
			return null;
		}
	}
	
	//-------------------------------------------------------------- insert new Drain Data ----------------------------------------------------------------------------------------
	
	

	// 🔹 STEP 1: ensure table exists (safe to call every time)
	public void ensureMobileDrainTable() {

		// 1️⃣ Base table
		jdbcTemplate.execute("""
				    CREATE TABLE IF NOT EXISTS kanpur_nn.new_created_drain_table_mobile (
				        gid SERIAL PRIMARY KEY,

				        zone_no TEXT,
				        zone_name TEXT,
				        ward_no TEXT,
				        ward_name TEXT,

				        type TEXT,
				        material TEXT,
				        width DOUBLE PRECISION,
				        depth DOUBLE PRECISION,
				        length DOUBLE PRECISION,
				        condition TEXT,
				        const_year INTEGER,
				        ownership TEXT,
				        status TEXT,
				        remark TEXT,
				        mob_latitude DOUBLE PRECISION,
				        mob_longitude DOUBLE PRECISION,

				        geom geometry(MultiLineString, 4326),
				        created_at TIMESTAMP DEFAULT now()
				    );
				""");

		// 2️⃣ created_by
		jdbcTemplate.execute("""
				    ALTER TABLE kanpur_nn.new_created_drain_table_mobile
				    ADD COLUMN IF NOT EXISTS created_by VARCHAR(100);
				""");

		// 3️⃣ updated_by
		jdbcTemplate.execute("""
				    ALTER TABLE kanpur_nn.new_created_drain_table_mobile
				    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(100);
				""");

		// 4️⃣ updated_at
		jdbcTemplate.execute("""
				    ALTER TABLE kanpur_nn.new_created_drain_table_mobile
				    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;
				""");
		
		jdbcTemplate.execute("""
			    ALTER TABLE kanpur_nn.new_created_drain_table_mobile
			    ADD COLUMN IF NOT EXISTS mob_latitude DOUBLE PRECISION;
			""");

			jdbcTemplate.execute("""
			    ALTER TABLE kanpur_nn.new_created_drain_table_mobile
			    ADD COLUMN IF NOT EXISTS mob_longitude DOUBLE PRECISION;
			""");
			
			// 5️⃣ drain_sides
			jdbcTemplate.execute("""
			    ALTER TABLE kanpur_nn.new_created_drain_table_mobile
			    ADD COLUMN IF NOT EXISTS drain_sides TEXT;
			""");

	}

	// 🔹 STEP 2: insert drain
	public void insertMobileDrain(Map<String, Object> p, String username) {

		ensureMobileDrainTable(); // 🔒 always safe

		String insertSql = """
			    INSERT INTO kanpur_nn.new_created_drain_table_mobile (
			        zone_no,
			        zone_name,
			        ward_no,
			        ward_name,
			        type,
			        material,
			        width,
			        depth,
			        length,
			        condition,
			        const_year,
			        ownership,
			        status,
			        remark,
			        drain_sides, 
			        mob_latitude,
			        mob_longitude,
			        geom,
			        created_by,
			        updated_by,
			        updated_at
			    )
			    VALUES (
			        ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,
			        ?,
			        ?, ?,
			        ST_Multi(ST_SetSRID(ST_GeomFromText(?), 4326)),
			        ?, ?, now()
			    )
			""";
		
		Double lat = safeDouble(
			    p.get("latitude") != null ? p.get("latitude") : p.get("mob_latitude")
			);

			Double lng = safeDouble(
			    p.get("longitude") != null ? p.get("longitude") : p.get("mob_longitude")
			);
			
			Integer constYear = null;
			if (p.get("const_year") != null) {
			    try {
			        constYear = Integer.parseInt(p.get("const_year").toString());
			    } catch (Exception e) {
			        constYear = null;
			    }
			}




			jdbcTemplate.update(
				    insertSql,
				    p.get("zone_no"),
				    p.get("zone_name"),
				    p.get("ward_no"),
				    p.get("ward_name"),
				    p.get("type"),
				    p.get("material"),
				    safeDouble(p.get("width")),
				    safeDouble(p.get("depth")),
				    safeDouble(p.get("length")),
				    p.get("condition"),
				    constYear,                 // ✅ FIXED
				    p.get("ownership"),
				    p.get("status"),
				    p.get("remark"),
				    p.get("drain_sides"),      // ✅ NOW BINDS CORRECTLY
				    lat,
				    lng,
				    p.get("wkt_geom"),
				    username,
				    username
				);


	}

}
