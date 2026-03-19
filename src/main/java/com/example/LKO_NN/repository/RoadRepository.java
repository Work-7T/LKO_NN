package com.example.LKO_NN.repository;


import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.LKO_NN.model.KnnModel;


@Repository
public interface RoadRepository extends JpaRepository<KnnModel,Long>  {
	Optional<KnnModel> findByRoadId(String roadId);
	
//	List<KnnModel> findByIsConfirmedTrue();
	
	List<KnnModel> findByIsConfirmedTrueOrderByConfirmedAtDesc();



}

