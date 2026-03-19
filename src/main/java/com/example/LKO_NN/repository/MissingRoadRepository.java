package com.example.LKO_NN.repository;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class MissingRoadRepository {
	
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> fetchMissingRoads(
            String zoneName,
            String wardNo
    ) {

        String sql = """
            SELECT *,
                   ST_AsText(geom) AS wkt_geom
            FROM kanpur_nn.kanpur_missing_road
            WHERE zone_name = ?
              AND ward_no = ?
        """;

        List<Map<String, Object>> rows =
                jdbcTemplate.queryForList(sql, zoneName, wardNo);

        // remove unwanted columns
        rows.forEach(row -> {
            row.remove("gid");
            row.remove("__gid");
            row.remove("objectid");
            row.remove("gis_id");
        });

        return rows;
    }

}
