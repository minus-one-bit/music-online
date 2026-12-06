package com.musiconline.storage;

import com.musiconline.common.exception.BusinessException;
import com.musiconline.common.exception.ErrorCode;
import com.musiconline.config.StorageProperties;
import com.musiconline.storage.dto.UploadResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.storage.type", havingValue = "local", matchIfMissing = true)
public class LocalStorageService implements StorageService {

    private static final Set<String> AUDIO_EXTENSIONS = Set.of("mp3", "wav", "ogg", "m4a", "flac");
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    private final StorageProperties properties;
    private final Path root;

    public LocalStorageService(StorageProperties properties) {
        this.properties = properties;
        this.root = properties.root().toAbsolutePath().normalize();
    }

    @Override
    public UploadResponse storeAudio(MultipartFile file) {
        return store(file, "audio", AUDIO_EXTENSIONS, properties.maxAudioSize().toBytes(), "audio/");
    }

    @Override
    public UploadResponse storeImage(MultipartFile file) {
        return store(file, "image", IMAGE_EXTENSIONS, properties.maxImageSize().toBytes(), "image/");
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
        String contentType = file.getContentType();
        if (contentType != null && !contentType.startsWith(contentTypePrefix)
                && !"application/octet-stream".equals(contentType)) {
            throw BusinessException.badRequest("文件类型与扩展名不匹配");
        }

        String storedName = UUID.randomUUID() + "." + extension;
        Path directory = root.resolve(folder);
        try {
            Files.createDirectories(directory);
            try (InputStream input = file.getInputStream()) {
                Files.copy(input, directory.resolve(storedName), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            log.error("Failed to store file {}", originalName, ex);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "文件保存失败");
        }

        String url = properties.publicPrefix() + "/" + folder + "/" + storedName;
        return new UploadResponse(url, originalName, file.getSize());
    }

    private String extensionOf(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
