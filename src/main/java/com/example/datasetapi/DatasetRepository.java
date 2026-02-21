package com.example.datasetapi;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

import java.util.List;

public interface DatasetRepository extends JpaRepository<Dataset, Long> {

    Optional<Dataset> findByCategoryAndDatasetNameAndSampleSizeAndRunNumber(
            String category, String datasetName, Integer sampleSize, Integer runNumber
    );
    
    @Query("""
        SELECT d FROM Dataset d
        WHERE (:category IS NULL OR d.category = :category)
        AND (:datasetName IS NULL OR d.datasetName = :datasetName)
        AND (:sampleSize IS NULL OR d.sampleSize = :sampleSize)
        AND (:runNumber IS NULL OR d.runNumber = :runNumber)
    """)
    List<Dataset> search(
            @Param("category") String category,
            @Param("datasetName") String datasetName,
            @Param("sampleSize") Integer sampleSize,
            @Param("runNumber") Integer runNumber
    );

}