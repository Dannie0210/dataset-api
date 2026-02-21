package com.example.datasetapi;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "dataset",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_dataset_identity",
            columnNames = {"category", "datasetName", "sampleSize", "runNumber"}
        )
    }
)
public class Dataset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 原始檔名（使用者上傳的檔名）
    private String originalFileName;

    // MinIO 物件的 key（你存到 MinIO 的路徑）
    @Column(nullable = false, unique = true)
    private String objectKey;

    private Long size;

    private LocalDateTime uploadedAt;

    // 你的資料集 metadata
    @Column(nullable = false)
    private String category;     // self_simulated

    @Column(nullable = false)
    private String datasetName;  // alarm

    @Column(nullable = false)
    private Integer sampleSize;  // 10000

    @Column(nullable = false)
    private Integer runNumber;   // 1

    public Dataset() {}

    public Dataset(
            String category,
            String datasetName,
            Integer sampleSize,
            Integer runNumber,
            String originalFileName,
            String objectKey,
            Long size
    ) {
        this.category = category;
        this.datasetName = datasetName;
        this.sampleSize = sampleSize;
        this.runNumber = runNumber;
        this.originalFileName = originalFileName;
        this.objectKey = objectKey;
        this.size = size;
        this.uploadedAt = LocalDateTime.now();
    }

    // getters
    public Long getId() { return id; }
    public String getOriginalFileName() { return originalFileName; }
    public String getObjectKey() { return objectKey; }
    public Long getSize() { return size; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }

    public String getCategory() { return category; }
    public String getDatasetName() { return datasetName; }
    public Integer getSampleSize() { return sampleSize; }
    public Integer getRunNumber() { return runNumber; }

    // setters（先留必要的）
    public void setId(Long id) { this.id = id; }
}
