package com.example.LKO_NN.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.LKO_NN.model.Road;

@Repository
public interface RoadRepositoryMobile extends JpaRepository<Road, Long> {
	

	Optional<Road> findByRoadId(String roadId);


	
	
	@Query(value = 
		       "SELECT id, road_id, name, yoc, condition, zone_name, ward_no, " +
		       "ST_AsGeoJSON(ST_Multi(ST_SimplifyPreserveTopology(geom, 0.0002))) AS geojson " +
		       "FROM kanpur_nn.kanpur_road_net " +
		       "WHERE CAST(yoc AS INTEGER) = :year " +
		       "AND ST_Intersects(geom, ST_MakeEnvelope(:minLon, :minLat, :maxLon, :maxLat, 4326)) " +
		       "AND (:zoneName IS NULL OR zone_name = :zoneName) " +
		       "AND (:wardNo IS NULL OR ward_no = :wardNo)",
		       nativeQuery = true)
		List<Map<String, Object>> findRoadsByYearWithinBounds(
		        @Param("minLon") double minLon,
		        @Param("minLat") double minLat,
		        @Param("maxLon") double maxLon,
		        @Param("maxLat") double maxLat,
		        @Param("year") int year,
		        @Param("zoneName") String zoneName,
		        @Param("wardNo") String wardNo);



	
	@Query(value = "SELECT DISTINCT CAST(yoc AS INTEGER) " +
            "FROM kanpur_nn.kanpur_road_net " +
            "WHERE CAST(yoc AS INTEGER) BETWEEN :startYear AND :endYear " +
            "ORDER BY yoc",
    nativeQuery = true)
List<Integer> findYearsBetween(@Param("startYear") int startYear, @Param("endYear") int endYear);



	
	@Query(value = "SELECT DISTINCT CAST(yoc AS INTEGER) " +
            "FROM kanpur_nn.kanpur_road_net " +
            "WHERE CAST(yoc AS INTEGER) < :year " +
            "ORDER BY yoc",
    nativeQuery = true)
List<Integer> findYearsLessThan(@Param("year") int year);



	
	@Query(value = "SELECT id, gid, road_id, gis_id, zone_no, zone_name, ward_no, ward_name, ownership, " +
            "road_name, row_meter, material, length_km, type, category, condition, yoc, cus " +
            "FROM kanpur_nn.kanpur_road_net " +
            "WHERE id = :id",
    nativeQuery = true)
Optional<Map<String, Object>> findRoadAttributesById(@Param("id") Long id);


	@Query("SELECT DISTINCT r.zoneName FROM Road r ORDER BY r.zoneName ASC")
	List<String> findAllDistinctZones();

	@Query("SELECT DISTINCT r.wardNo FROM Road r WHERE r.zoneName = :zoneName ORDER BY r.wardNo ASC")
	List<String> findWardsByZoneName(String zoneName);


	
	@Query(value = "SELECT gid, ST_AsGeoJSON(geom) AS geojson " +
            "FROM kanpur_ward_boundary",
    nativeQuery = true)
List<Map<String, Object>> getZoneWardBoundaries();
}
