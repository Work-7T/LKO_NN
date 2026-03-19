package com.example.LKO_NN.service;










import com.example.LKO_NN.dto.PatchRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.sql.Array;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;


import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCallback;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.LKO_NN.entity.Patch;



@Service
public class PatchService {



    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

 

    
    
    
    
 
  

    public void mapPatches(Long projectId, Long userId, List<String> patchIds) {

        if (patchIds == null || patchIds.isEmpty()) {
            return;
        }

        String placeholders = String.join(",",
                Collections.nCopies(patchIds.size(), "?"));

        String sql =
            "INSERT INTO kanpur_nn.project_table (project_id, user_id, road_id, patch_id, created_at) " +
            "SELECT ?, ?, p.road_id, p.patch_id, NOW() " +
            "FROM kanpur_nn.patch_table p " +
            "WHERE p.patch_id IN (" + placeholders + ") " +
            "GROUP BY p.road_id, p.patch_id";

        List<Object> params = new ArrayList<>();
        params.add(projectId);
        params.add(userId);
        params.addAll(patchIds);

        jdbcTemplate.update(sql, params.toArray());
    }


    
    
    public List<Patch> getGroupedPatches(Long projectId, List<String> patchIds) {

//        String sql = "SELECT p.patch_id, p.road_id, " +
//                     "array_agg(p.segment_id ORDER BY CAST(split_part(p.segment_id, 'S', 2) AS INTEGER)) AS segments " +
//                     "FROM patch_table p " +
//                     "INNER JOIN project_table pr ON pr.patch_id = p.patch_id " +
//                     "WHERE pr.project_id = ? AND p.patch_id = ANY(?) " +
//                     "GROUP BY p.patch_id, p.road_id " +
//                     "ORDER BY p.road_id, p.patch_id";
                                            
    	String sql =
    		    "SELECT seg.patch_id, seg.road_id, " +
    		    "array_agg(seg.segment_id ORDER BY CAST(split_part(seg.segment_id, 'S', 2) AS INTEGER)) AS segments " +
    		    "FROM (" +
    		    "   SELECT DISTINCT p.patch_id, p.road_id, p.segment_id " +
    		    "   FROM kanpur_nn.patch_table p " +
    		    "   INNER JOIN kanpur_nn.project_table pr ON pr.patch_id = p.patch_id " +
    		    "   WHERE pr.project_id = ? AND p.patch_id = ANY(?)" +
    		    ") seg " +
    		    "GROUP BY seg.patch_id, seg.road_id " +
    		    "ORDER BY seg.road_id, seg.patch_id";

        return jdbcTemplate.execute(connection -> {

            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setLong(1, projectId);

            // IMPORTANT: create SQL array
            Array sqlArray = connection.createArrayOf("varchar", patchIds.toArray());
            ps.setArray(2, sqlArray);

            return ps;

        }, (PreparedStatementCallback<List<Patch>>) ps -> {

            ResultSet rs = ps.executeQuery();
            List<Patch> patches = new ArrayList<>();

            while (rs.next()) {
                Patch patch = new Patch();
                patch.setPatchId(rs.getString("patch_id"));

                patch.setRoadId(rs.getString("road_id"));
//                patch.setSegments((String[]) rs.getArray("segments").getArray());
                Array sqlArray = rs.getArray("segments");

                if (sqlArray != null) {
                    Object[] rawArray = (Object[]) sqlArray.getArray();
                    String[] segments = Arrays.copyOf(rawArray, rawArray.length, String[].class);
                    patch.setSegments(segments);
                } else {
                    patch.setSegments(new String[0]);
                }

                patches.add(patch);
            }

            return patches;
        });
    }

    @Transactional
    public Map<String, Object> createPatch(PatchRequest req) throws DataAccessException, JsonProcessingException {

        // 1️⃣ Insert into project_table
//        jdbcTemplate.update(
//            """
//            INSERT INTO project_table (road_id, project_id, user_id)
//            VALUES (?, ?, ?)
//            ON CONFLICT (road_id, project_id, user_id) DO NOTHING
//            """,
//            req.getRoadId(),
//            req.getProjectId(),
//            req.getUserId()
//        );

        // 2️⃣ Patch metadata
        String patchId =
                req.getRoadId() + "P" + req.getStartPoint() + "T" + req.getEndPoint();

        int startDistance = req.getStartPoint() + 10;
        int endDistance = req.getEndPoint();

        // 3️⃣ Fetch segments
        List<Map<String, Object>> segments = jdbcTemplate.queryForList(
            """
            SELECT *
            FROM kanpur_nn.segmentszone2roads
            WHERE road_id = ?
              AND CAST(split_part(segment_id, 'S', 2) AS INTEGER)
                  BETWEEN ? AND ?
            ORDER BY CAST(split_part(segment_id, 'S', 2) AS INTEGER)
            """,
            req.getRoadId(),
            startDistance,
            endDistance
        );

        if (segments.isEmpty()) {
            throw new RuntimeException("No segments found for given range");
        }

        // 4️⃣ Insert patch rows
        for (Map<String, Object> row : segments) {
            jdbcTemplate.update(
                """
                INSERT INTO kanpur_nn.patch_table (
                    patch_id,
                    segment_id,
                    road_id,
                
                    geom,
                    attributes
                  
                )
                VALUES (?, ?, ?,  ?, ?::jsonb)
                """,
                patchId,
                row.get("segment_id"),
                row.get("road_id"),
               
                row.get("geom"),
                objectMapper.writeValueAsString(row)
               
            );
        }

        return Map.of(
            "success", true,
            "patch_id", patchId,
            "segments_inserted", segments.size()
        );
    }
}
//
////@Service
////public class PatchService {
////
////    private final JdbcTemplate jdbcTemplate;
////    private final ObjectMapper mapper = new ObjectMapper();
////
////    public PatchService(JdbcTemplate jdbcTemplate) {
////        this.jdbcTemplate = jdbcTemplate;
////    }
////
////    @Transactional
////    public Map<String, Object> createPatch(PatchRequest req) throws Exception {
////
////        // validate
////        if (req.getRoadId() == null || req.getStartPoint() == null || req.getEndPoint() == null
////                || req.getProjectId() == null || req.getUserId() == null) {
////            return Map.of("success", false, "error", "Missing required fields");
////        }
////
////        // 1) project_table insert (no duplication)
////        jdbcTemplate.update("""
////            INSERT INTO project_table (road_id, project_id, user_id)
////            VALUES (?, ?, ?)
////            ON CONFLICT (road_id, project_id, user_id)
////            DO NOTHING
////        """, req.getRoadId(), req.getProjectId(), req.getUserId());
////
////        // 2) patchId
////        String patchId = req.getRoadId() + "P" + req.getStartPoint() + "T" + req.getEndPoint();
////
////        int startDistance = req.getStartPoint() + 10;
////        int endDistance = req.getEndPoint();
////
////        // 3) fetch segments
////        List<Map<String, Object>> segments = jdbcTemplate.queryForList("""
////            SELECT *
////            FROM segmentszone2roads
////            WHERE road_id = ?
////              AND CAST(split_part(segment_id, 'S', 2) AS INTEGER) BETWEEN ? AND ?
////            ORDER BY CAST(split_part(segment_id, 'S', 2) AS INTEGER)
////        """, req.getRoadId(), startDistance, endDistance);
////
////        if (segments.isEmpty()) {
////            throw new RuntimeException("No segments found for given range");
////        }
////
////        // 4) insert patch_table rows
////        for (Map<String, Object> row : segments) {
////            jdbcTemplate.update("""
////                INSERT INTO patch_table (
////                  patch_id, segment_id, road_id, project_id, geom, attributes
////                )
////                VALUES (?, ?, ?, ?, ?, ?::jsonb)
////            """,
////                patchId,
////                row.get("segment_id"),
////                row.get("road_id"),
////                req.getProjectId(),
////                row.get("geom"),
////                mapper.writeValueAsString(row)
////            );
////        }
////
////        // 5) store metadata (project/user/zone/road)
////        jdbcTemplate.update("""
////            INSERT INTO patch_metadata (patch_id, road_id, project_id, user_id, zone_title)
////            VALUES (?, ?, ?, ?, ?)
////        """, patchId, req.getRoadId(), req.getProjectId(), req.getUserId(), req.getZoneTitle());
////
////        List<String> segmentIds = segments.stream()
////                .map(r -> String.valueOf(r.get("segment_id")))
////                .collect(Collectors.toList());
////
////        return Map.of(
////            "success", true,
////            "road_id", req.getRoadId(),
////            "patch_id", patchId,
////            "segments_inserted", segments.size(),
////            "segment_ids", segmentIds
////        );
////    }
////}
