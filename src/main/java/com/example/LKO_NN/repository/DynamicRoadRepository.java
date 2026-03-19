package com.example.LKO_NN.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DynamicRoadRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // ✅ Fetch roads dynamically by schema & year & bounds
    public List<Map<String, Object>> findRoadsByYearWithinBounds(
            String nagarNigam,
            double minLon, double minLat, double maxLon, double maxLat,
            int year, String zoneName, String wardNo) {

        String schemaName = nagarNigam.equalsIgnoreCase("lucknow_nn") ? "public" : nagarNigam;
        String city = nagarNigam.replace("_nn", "");
        String tableName = city + "_road_net";

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT id, road_id, road_name, yoc, condition, zone_name, ward_no, ")
           .append("ST_AsGeoJSON(ST_Multi(ST_SimplifyPreserveTopology(geom, 0.0002))) AS geojson ")
           .append("FROM ").append(schemaName).append(".").append(tableName)
           .append(" WHERE CAST(yoc AS INTEGER) = ? ")
           .append("AND ST_Intersects(geom, ST_MakeEnvelope(?, ?, ?, ?, 4326)) ");

        List<Object> params = new ArrayList<>();
        params.add(year);
        params.add(minLon);
        params.add(minLat);
        params.add(maxLon);
        params.add(maxLat);

        if (zoneName != null && !zoneName.isEmpty()) {
            sql.append(" AND zone_name = ? ");
            params.add(zoneName);
        }

        if (wardNo != null && !wardNo.isEmpty()) {
            sql.append(" AND ward_no = ? ");
            params.add(wardNo);
        }

        return jdbcTemplate.queryForList(sql.toString(), params.toArray());
    }

    // ✅ Fetch years between range dynamically
    public List<Integer> findYearsBetween(String nagarNigam, int startYear, int endYear) {
        String schemaName = nagarNigam.equalsIgnoreCase("lucknow_nn") ? "public" : nagarNigam;
        String city = nagarNigam.replace("_nn", "");
        String tableName = city + "_road_net";

        String sql = "SELECT DISTINCT CAST(yoc AS INTEGER) " +
                     "FROM " + schemaName + "." + tableName +
                     " WHERE CAST(yoc AS INTEGER) BETWEEN ? AND ? ORDER BY yoc";

        return jdbcTemplate.queryForList(sql, Integer.class, startYear, endYear);
    }

    // ✅ Fetch years less than specific year dynamically
    public List<Integer> findYearsLessThan(String nagarNigam, int year) {
        String schemaName = nagarNigam.equalsIgnoreCase("lucknow_nn") ? "public" : nagarNigam;
        String city = nagarNigam.replace("_nn", "");
        String tableName = city + "_road_net";

        String sql = "SELECT DISTINCT CAST(yoc AS INTEGER) " +
                     "FROM " + schemaName + "." + tableName +
                     " WHERE CAST(yoc AS INTEGER) < ? ORDER BY yoc";

        return jdbcTemplate.queryForList(sql, Integer.class, year);
    }
}


