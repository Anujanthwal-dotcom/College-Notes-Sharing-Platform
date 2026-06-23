package com.notesbuddy.service;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectsRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.ObjectIdentifier;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class StorageService {

    @Value("${notesbuddy.storage.endpoint}")
    private String endpoint;

    @Value("${notesbuddy.storage.access-key}")
    private String accessKey;

    @Value("${notesbuddy.storage.secret-key}")
    private String secretKey;

    @Value("${notesbuddy.storage.bucket}")
    private String bucketName;

    @Value("${notesbuddy.storage.region}")
    private String region;

    private S3Client s3Client;

    @PostConstruct
    void init() {
        s3Client = S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)))
                .forcePathStyle(true)
                .build();
    }

    public String upload(MultipartFile file, Long userId) {
        String fileKey = userId + "/" + System.currentTimeMillis() + "-" + file.getOriginalFilename();
        try {
            s3Client.putObject(PutObjectRequest.builder()
                            .bucket(bucketName)
                            .key(fileKey)
                            .contentType(file.getContentType())
                            .build(),
                    RequestBody.fromBytes(file.getBytes()));
            log.info("Uploaded: {}", fileKey);
            return fileKey;
        } catch (Exception e) {
            log.error("MinIO upload error", e);
            throw new RuntimeException("Failed to upload file to storage");
        }
    }

    public InputStream getFileStream(String fileKey) {
        try {
            return s3Client.getObject(GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileKey)
                    .build());
        } catch (Exception e) {
            log.error("Error fetching file: {}", fileKey, e);
            throw new RuntimeException("Could not retrieve file from storage");
        }
    }

    public void emptyBucket() {
        try {
            boolean isTruncated = true;
            String continuationToken = null;

            while (isTruncated) {
                ListObjectsV2Request.Builder listBuilder = ListObjectsV2Request.builder()
                        .bucket(bucketName);

                if (continuationToken != null) {
                    listBuilder.continuationToken(continuationToken);
                }

                ListObjectsV2Response listResponse = s3Client.listObjectsV2(listBuilder.build());

                if (listResponse.contents() == null || listResponse.contents().isEmpty()) {
                    log.info("Bucket '{}' is already empty.", bucketName);
                    return;
                }

                List<ObjectIdentifier> objectsToDelete = listResponse.contents().stream()
                        .map(obj -> ObjectIdentifier.builder().key(obj.key()).build())
                        .collect(Collectors.toList());

                s3Client.deleteObjects(DeleteObjectsRequest.builder()
                        .bucket(bucketName)
                        .delete(d -> d.objects(objectsToDelete).quiet(true))
                        .build());

                log.info("Deleted a batch of {} objects.", objectsToDelete.size());
                isTruncated = listResponse.isTruncated();
                continuationToken = listResponse.nextContinuationToken();
            }

            log.info("Bucket '{}' successfully emptied.", bucketName);
        } catch (Exception e) {
            log.error("Error emptying bucket '{}'", bucketName, e);
            throw new RuntimeException("Could not empty the storage bucket");
        }
    }
}
