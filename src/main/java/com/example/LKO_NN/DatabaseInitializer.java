
package com.example.LKO_NN;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        System.out.println("🚀 DatabaseInitializer running for multiple cities...");

        // Lucknow → public schema
        initializeCityViews("public", "lucknow", "lucknow_road_net");

        // Aligarh → alg_nn schema
        initializeCityViews("aligarh_nn", "aligarh", "aligarh_road_net");
        
     // Kanpur → kanpur schema
        initializeCityViews("kanpur_nn", "kanpur", "kanpur_road_net");

        // You can easily add more cities later like this:
         initializeCityViews("ayodhya_nn", "ayodhya", "ayodhya_road_net");
         
         initializeCityViews("shahjahanpur_nn", "shahjahanpur", "shahjahanpur_road_net");
         
         initializeCityViews("jhansi_nn", "jhansi", "jhansi_road_net");
         
         initializeCityViews("gorakhpur_nn", "gorakhpur", "gorakhpur_road_net");
         
         initializeCityViews("prayagraj_nn", "prayagraj", "prayagraj_road_net");
         
         initializeCityViews("agra_nn", "agra", "agra_road_net");
         initializeCityViews("ghaziabad_nn", "ghaziabad", "ghaziabad_road_net");

         initializeCityViews("bareilly_nn", "bareilly", "bareilly_road_net");
         
         initializeCityViews("meerut_nn", "meerut", "meerut_road_net");
         
         initializeCityViews("mathura_nn", "mathura", "mathura_road_net");
         
         initializeCityViews("saharanpur_nn", "saharanpur", "saharanpur_road_net");
         
         initializeCityViews("moradabad_nn", "moradabad", "moradabad_road_net");
         
         initializeCityViews("firozabad_nn", "firozabad", "firozabad_road_net");
         
         initializeCityViews("varanasi_nn", "varanasi", "varanasi_road_net");








    }

    // ----------------------------- Initialize Materialized Views -----------------------------

    
    private void initializeCityViews(String schema, String city, String roadTableName) {
        System.out.printf("🏙️  Initializing materialized views for %s (%s schema)%n", city, schema);

        // Prefix views with city name
        createMaterializedViewIfNotExists(schema, city, roadTableName, city + "_roads_with_nearby_atms_bank_buffer", "atm_bank");
        createMaterializedViewIfNotExists(schema, city, roadTableName, city + "_roads_with_nearby_hotel", "hotel");
        createMaterializedViewIfNotExists(schema, city, roadTableName, city + "_roads_with_nearby_hospital", "hospital");
        createMaterializedViewIfNotExists(schema, city, roadTableName, city + "_roads_with_nearby_education", "education");
        createMaterializedViewIfNotExists(schema, city, roadTableName, city + "_roads_with_nearby_park", "park");
    }


    // ----------------------------- Create Materialized View -----------------------------

    private void createMaterializedViewIfNotExists(String schema, String city, String roadTableName, String viewName, String pointTable) {
        try {
            // Step 1: Check if road table exists
            String checkTableSQL = "SELECT EXISTS (" +
                    "SELECT 1 FROM information_schema.tables " +
                    "WHERE table_schema = ? AND table_name = ?" +
                    ")";
            Boolean tableExists = jdbcTemplate.queryForObject(checkTableSQL, new Object[]{schema, roadTableName}, Boolean.class);
            if (!Boolean.TRUE.equals(tableExists)) {
                System.out.printf("⚠️ [%s] Skipping — table %s not found.%n", schema, roadTableName);
                return;
            }
                      
            // Step 2: Check if the materialized view already exists
            String checkSQL = "SELECT EXISTS (" +
                    "SELECT 1 FROM pg_matviews " +
                    "WHERE LOWER(schemaname) = LOWER(?) " +
                    "AND LOWER(matviewname) = LOWER(?)" +
                    ")";
            Boolean exists = jdbcTemplate.queryForObject(checkSQL, new Object[]{schema, viewName}, Boolean.class);
            
            if (Boolean.TRUE.equals(exists)) {
                System.out.printf("✅ [%s] Materialized view '%s' already exists — skipping creation.%n", schema, viewName);
                return;
            }

            // Step 3: Validate view structure (not just existence)
            boolean isBroken = false;
            if (Boolean.TRUE.equals(exists)) {
                try {
                    String colCheck = "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = ? AND table_name = ?";
                    Integer colCount = jdbcTemplate.queryForObject(colCheck, new Object[]{schema, viewName}, Integer.class);
                    if (colCount == null || colCount == 0) {
                        isBroken = true;
                        System.out.printf("⚠️ [%s] View '%s' exists but has no columns — will be recreated.%n", schema, viewName);
                        jdbcTemplate.execute("DROP MATERIALIZED VIEW IF EXISTS " + schema + "." + viewName);
                    }
                } catch (Exception inner) {
                    isBroken = true;
                    System.out.printf("⚠️ [%s] View '%s' could not be validated — forcing recreation.%n", schema, viewName);
                    jdbcTemplate.execute("DROP MATERIALIZED VIEW IF EXISTS " + schema + "." + viewName);
                }
            }

            if (Boolean.TRUE.equals(exists) && !isBroken) {
                System.out.printf("✅ [%s] Materialized view '%s' already exists.%n", schema, viewName);
                return;
            }

            // Step 4: Build fully qualified names safely
            String quotedSchema = "\"" + schema + "\"";
            String roadTableFull = quotedSchema + "." + roadTableName;
            String pointTableFull = quotedSchema + "." + pointTable;
            String viewFull = quotedSchema + "." + viewName;

            // Step 5: Create materialized view
            String createViewSQL =
                    "CREATE MATERIALIZED VIEW " + viewFull + " AS " +
                            "SELECT DISTINCT " +
                            "r.gid,r.road_id,r.zone_no,r.zone_name, r.ward_no,r.rowcls, r.ward_name, r.road_name, r.ownership, r.condition, " +
                            "r.category, r.material, r.carriage_w, r.cus, r.length_km, r.row_apr, r.row_meter, r.yoc, " +
                            "ST_Transform(r.geom, 4326) AS geom " +
                            "FROM ( " +
                            "  SELECT gid,road_id,zone_no,zone_name,ward_no, ward_name, rowcls,road_name, ownership, condition, category, material, carriage_w, cus, " +
                            "  length_km, row_apr, row_meter, yoc, ST_Transform(ST_SetSRID(ST_Force2D(geom), 4326), 32644) AS geom " +
                            "  FROM " + roadTableFull +
                            ") r " +
                            "JOIN ( " +
                            "  SELECT gid, ST_Transform(ST_SetSRID(ST_Force2D(geom), 4326), 32644) AS geom " +
                            "  FROM " + pointTableFull +
                            ") p ON ST_DWithin(r.geom, p.geom, 10);";

            jdbcTemplate.execute(createViewSQL);
            System.out.printf("✅ [%s] Created materialized view: %s%n", schema, viewName);

            // Step 6: Create spatial index
            String indexSQL = "CREATE INDEX IF NOT EXISTS idx_" + viewName + "_geom ON " +
                    viewFull + " USING GIST (geom);";
            jdbcTemplate.execute(indexSQL);
            System.out.printf("✅ [%s] Spatial index created on: %s%n", schema, viewName);

        } catch (Exception e) {
            System.out.printf("❌ [%s] Error creating materialized view: %s%n", schema, viewName);
            e.printStackTrace();
        }
    }

}









