package com.example.LKO_NN.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.concurrent.TimeUnit;

import com.github.benmanes.caffeine.cache.Caffeine;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();

        // ✅ Register all cache names used across your controllers
        cacheManager.setCacheNames(List.of(

                // ----------------------------------------------------------------
                // 🟢 Existing caches (from RoadAnalysis and other controllers)
                // ----------------------------------------------------------------
                "encroachmentCount",
                "encroachmentGeom",
                "underDevelopmentCount",
                "underDevelopmentGeom",
                "roadMaintenanceCount",
                "roadMaintenanceGeom",
                "allStreetLights",
                "streetLightByType",
                "dataByColumn",
                "getZoneBoundary",
                "getPriorityLko",
                "getZoneData",
                "getZoneWardData",
                "getTotalZone",
                "getWardsForZone",
                "getZones",

                // ----------------------------------------------------------------
                // 🟢 RoadAnalaysisController caches
                // ----------------------------------------------------------------
                "roadsWithAtm",
                "roadsWithHotel",
                "roadsWithHospital",
                "roadsWithEducation",
                "roadsWithPark",

                // ----------------------------------------------------------------
                // 🟢 AligarhController caches
                // ----------------------------------------------------------------
                "aligarhLocationData",
                "aligarhTotalZone", 
                "aligarhPark",
                "aligarhRoadData",
                "aligarhDataByZoneAndFilter",
                "aligarhDataByWardAndFilter",
                "aligarhZoneData",
                "aligarhZoneWardData",
                "aligarhWards",
                "aligarhZones",
                "aligarhWardsForZone",
                "aligarhZoneBoundary",
                "aligarhWardBoundary",
                "aligarhAllTypeName",
                
                //---------------------------------------------- LucknowController caches ------------------------------------------------------------
                "parks",
                "location",
                "dataByColumn",
                "zoneFilterData",
                "wardFilterData",
                "allTypeName",
                "zoneData",
                "zoneWardData",
                "wardList",
                "zoneList",
                "zoneBoundaries",
                "boundaries",
                "priorityData",
                "totalZoneData"
            ));

        // ✅ Configure Caffeine behavior: max entries + expiry
        cacheManager.setCaffeine(
            Caffeine.newBuilder()
                    .expireAfterWrite(30, TimeUnit.MINUTES) // expire entries after 30 mins
                    .maximumSize(500) // limit memory footprint
        );

        return cacheManager;
    }
}
