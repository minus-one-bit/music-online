package com.musiconline.storage;

import com.musiconline.common.exception.BusinessException;
import com.musiconline.common.exception.ErrorCode;
import com.musiconline.config.MinioProperties;
import com.musiconline.config.StorageProperties;
import com.musiconline.storage.dto.UploadResponse;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.SetBucketPolicyArgs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * MinIO 对象存储实现。桶在首次上传时自动创建，并设置只读公开策略，
 * 便于 &lt;img&gt; / &lt;audio&gt; 直接访问对象 URL。
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "app.storage.type", havingValue = "minio")
public class MinioStorageService implements StorageService {

    private static final Set<String> AUDIO_EXTENSIONS = Set.of("mp3", "wav", "ogg", "m4a", "flac");
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    private final StorageProperties storageProperties;
    private final MinioProperties minioProperties;
    private final MinioClient minioClient;
    private volatile boolean bucketReady = false;

    public MinioStorageService(StorageProperties storageProperties,
                               MinioProperties minioProperties,
                               MinioClient minioClient) {
        this.storageProperties = storageProperties;
        this.minioProperties = minioProperties;
        this.minioClient = minioClient;
    }

    @Override
    public UploadResponse storeAudio(MultipartFile file) {
        return store(file, "audio", AUDIO_EXTENSIONS,
                storageProperties.maxAudioSize().toBytes(), "audio/");
    }

    @Override
    public UploadResponse storeImage(MultipartFile file) {
        return store(file, "image", IMAGE_EXTENSIONS,
                storageProperties.maxImageSize().toBytes(), "image/");
    }

    private UploadResponse store(MultipartFile file, String folder, Set<String> allowedExtensions,
                                 long maxBytes, String contentTypePrefix) {
        if (file == null || file.isEmpty()) {
            throw BusinessException.badRequest("文件不能为空");
        }
        if (file.getSize() > maxBytes) {
            throw new BusinessException(ErrorCode.PAYLOAD_TOO_LARGE,
                    "文件大小不能超过 " + (maxBytes / 1024 / 1024) + "MB");
        }

        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "file" : file.getOriginalFilename());
        String extension = extensionOf(originalName);
        if (!allowedExtensions.contains(extension)) {
            throw BusinessException.badRequest("不支持的文件类型: " + extension);
        }

        String declaredType = file.getContentType();
        if (declaredType != null && !declaredType.startsWith(contentTypePrefix)
                && !"application/octet-stream".equals(declaredType)) {
            throw BusinessException.badRequest("文件类型与扩展名不匹配");
        }
        String contentType = declaredType != null && declaredType.startsWith(contentTypePrefix)
                ? declaredType
                : contentTypeOf(extension, contentTypePrefix);

        ensureBucket();

        String storedName = UUID.randomUUID() + "." + extension;
        String objectName = folder + "/" + storedName;
        try (InputStream input = file.getInputStream()) {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioProperties.bucket())
                    .object(objectName)
                    .stream(input, file.getSize(), -1)
                    .contentType(contentType)
                    .build());
        } catch (Exception ex) {
            log.error("Failed to upload {} to MinIO", originalName, ex);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "文件上传到 MinIO 失败");
        }

        String publicUrl = minioProperties.publicUrl().replaceAll("/+$", "");
        return new UploadResponse(
                publicUrl + "/" + minioProperties.bucket() + "/" + objectName,
                originalName,
                file.getSize());
    }

    private synchronized void ensureBucket() {
        if (bucketReady) {
            return;
        }
        String bucket = minioProperties.bucket();
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucket).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
            minioClient.setBucketPolicy(SetBucketPolicyArgs.builder()
                    .bucket(bucket)
                    .config(publicReadPolicy(bucket))
                    .build());
            bucketReady = true;
        } catch (Exception ex) {
            log.error("Failed to initialize MinIO bucket {}", bucket, ex);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR,
                    "MinIO 初始化失败，请检查 endpoint 与访问密钥");
        }
    }

    private String publicReadPolicy(String bucket) {
        return """
                {
                  "Version": "2012-10-17",
                  "Statement": [
                    {
                      "Effect": "Allow",
                      "Principal": {"AWS": ["*"]},
                      "Action": ["s3:GetObject"],
                      "Resource": ["arn:aws:s3:::%s/*"]
                    }
                  ]
                }
                """.formatted(bucket);
    }

    private String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        return dot >= 0 ? name.substring(dot + 1).toLowerCase(Locale.ROOT) : "";
    }

    private String contentTypeOf(String extension, String prefix) {
        return switch (extension) {
            case "mp3" -> "audio/mpeg";
            case "wav" -> "audio/wav";
            case "ogg" -> "audio/ogg";
            case "m4a" -> "audio/mp4";
            case "flac" -> "audio/flac";
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            case "gif" -> "image/gif";
            default -> prefix.equals("audio/") ? "audio/mpeg" : "application/octet-stream";
        };
    }
}
