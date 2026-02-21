package com.example.datasetapi;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DatasetRepository extends JpaRepository<Dataset, Long> {

    Optional<Dataset> findByCategoryAndDatasetNameAndSampleSizeAndRunNumber(
            String category, String datasetName, Integer sampleSize, Integer runNumber
    );
}