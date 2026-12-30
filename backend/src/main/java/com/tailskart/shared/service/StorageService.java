package com.tailskart.shared.service;

import com.tailskart.shared.config.TailskartProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class StorageService {
    private final TailskartProperties props;

    public StorageService(TailskartProperties props) {
        this.props = props;
    }

    public record StoredFile(String key, String url) {}

    public StoredFile savePublic(MultipartFile file, String folder) throws IOException {
        String ext = getExt(file.getOriginalFilename());
        String key = folder + "/" + UUID.randomUUID() + ext;

        if ("s3".equalsIgnoreCase(props.getStorageDriver()) && !props.getS3Bucket().isBlank()) {
            try (S3Client s3 = S3Client.builder().region(Region.of(props.getAwsRegion())).build()) {
                s3.putObject(PutObjectRequest.builder()
                        .bucket(props.getS3Bucket())
                        .key(key)
                        .contentType(file.getContentType())
                        .build(), RequestBody.fromBytes(file.getBytes()));
            }
            String base = props.getMediaCdnUrl().replaceAll("/+$", "");
            return new StoredFile(key, base + "/" + key);
        }

        Path dest = Path.of("uploads", key);
        Files.createDirectories(dest.getParent());
        Files.write(dest, file.getBytes());
        String base = props.getPublicApiUrl().replaceAll("/+$", "");
        return new StoredFile(key, base + "/uploads/" + key);
    }

    public String savePrivate(MultipartFile file, String folder) throws IOException {
        String ext = getExt(file.getOriginalFilename());
        String key = folder + "/" + UUID.randomUUID() + ext;

        if ("s3".equalsIgnoreCase(props.getStorageDriver()) && !props.getPrivateS3Bucket().isBlank()) {
            try (S3Client s3 = S3Client.builder().region(Region.of(props.getAwsRegion())).build()) {
                s3.putObject(PutObjectRequest.builder()
                        .bucket(props.getPrivateS3Bucket())
                        .key(key)
                        .contentType(file.getContentType())
                        .build(), RequestBody.fromBytes(file.getBytes()));
            }
            return key;
        }

        Path dest = Path.of("uploads", "_private", key);
        Files.createDirectories(dest.getParent());
        Files.write(dest, file.getBytes());
        return key;
    }

    public byte[] readPrivate(String key) throws IOException {
        if ("s3".equalsIgnoreCase(props.getStorageDriver()) && !props.getPrivateS3Bucket().isBlank()) {
            try (S3Client s3 = S3Client.builder().region(Region.of(props.getAwsRegion())).build()) {
                return s3.getObjectAsBytes(b -> b.bucket(props.getPrivateS3Bucket()).key(key)).asByteArray();
            }
        }
        Path dest = Path.of("uploads", "_private", key);
        return Files.readAllBytes(dest);
    }

    private String getExt(String name) {
        if (name == null) return "";
        int idx = name.lastIndexOf('.');
        return idx >= 0 ? name.substring(idx) : "";
    }
}
