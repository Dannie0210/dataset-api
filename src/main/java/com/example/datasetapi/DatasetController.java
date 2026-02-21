package com.example.datasetapi;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/datasets")
public class DatasetController {

    private final MinioClient minioClient;
    private final DatasetRepository repository;

    @Value("${minio.bucket}")
    private String bucket;

    public DatasetController(MinioClient minioClient, DatasetRepository repository) {
        this.minioClient = minioClient;
        this.repository = repository;
    }

    @GetMapping
    public java.util.List<Dataset> list() {
        return repository.findAll();
    }

    @PostMapping
    public Dataset upload(
            @RequestParam("category") String category,
            @RequestParam("datasetName") String datasetName,
            @RequestParam("sampleSize") Integer sampleSize,
            @RequestParam("runNumber") Integer runNumber,
            @RequestParam("file") MultipartFile file
    ) throws Exception {

        // 1) 檢查同一組 metadata 是否已存在（避免 DB unique constraint 直接噴錯）
        repository.findByCategoryAndDatasetNameAndSampleSizeAndRunNumber(
                category, datasetName, sampleSize, runNumber
        ).ifPresent(d -> {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Dataset already exists for: " + category + "/" + datasetName + "/" + sampleSize + "/" + runNumber
            );
        });

        // 2) 組 objectKey：category/datasetName/10000_samples/1/<uuid>-<original>
        String original = file.getOriginalFilename();
        if (original == null || original.isBlank()) original = "file";

        // Windows/瀏覽器有時候會帶路徑，保險：只留最後的檔名
        original = original.replace("\\", "/");
        if (original.contains("/")) {
            original = original.substring(original.lastIndexOf("/") + 1);
        }

        String objectKey = String.format(
                "%s/%s/%d_samples/%d/%s-%s",
                category,
                datasetName,
                sampleSize,
                runNumber,
                UUID.randomUUID(),
                original
        );

        // 3) 上傳到 MinIO
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectKey)
                        .stream(file.getInputStream(), file.getSize(), -1)
                        .contentType(file.getContentType())
                        .build()
        );

        // 4) 寫入 DB
        Dataset dataset = new Dataset(
                category,
                datasetName,
                sampleSize,
                runNumber,
                original,
                objectKey,
                file.getSize()
        );

        return repository.save(dataset);
    }

    @GetMapping("/{id}/download")
    public void download(@PathVariable Long id, HttpServletResponse response) throws Exception {

        Dataset dataset = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dataset not found: " + id));

        String encodedFileName = URLEncoder
                .encode(dataset.getOriginalFileName(), StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");

        response.setHeader("Content-Disposition",
                "attachment; filename*=UTF-8''" + encodedFileName);
        response.setContentType("application/octet-stream");

        try (var stream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucket)
                        .object(dataset.getObjectKey())
                        .build()
        )) {
            stream.transferTo(response.getOutputStream());
        }
    }
}

