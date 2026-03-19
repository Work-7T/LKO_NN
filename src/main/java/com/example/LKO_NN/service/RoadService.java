package com.example.LKO_NN.service;


import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.LKO_NN.model.KnnModel;
import com.example.LKO_NN.repository.RoadRepository;
import com.example.LKO_NN.repository.RoadRepositoryMobile;



@Service
public class RoadService {

    @Autowired
    private RoadRepository roadRepository;
    
  
    
    

    public Map<String, Object> confirmRoadSelection(String roadId) {
        Map<String, Object> result = new HashMap<>();

        Optional<KnnModel> optionalRoad = roadRepository.findByRoadId(roadId);

        if (optionalRoad.isEmpty()) {
            throw new NoSuchElementException("Road not found with ID: " + roadId);
        }

        KnnModel road = optionalRoad.get();

        if (Boolean.TRUE.equals(road.getIsConfirmed())) {
            result.put("alreadyConfirmed", true);
            result.put("confirmedAt", road.getConfirmedAt());
        } else {
            road.setIsConfirmed(true);
            road.setConfirmedAt(LocalDateTime.now());
            roadRepository.save(road);

            result.put("alreadyConfirmed", false);
            result.put("confirmedAt", road.getConfirmedAt());
        }

        result.put("roadId", roadId);
        return result;
    }
}

