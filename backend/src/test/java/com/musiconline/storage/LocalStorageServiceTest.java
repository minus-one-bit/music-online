package com.musiconline.storage;

import com.musiconline.common.exception.BusinessException;
import com.musiconline.config.StorageProperties;
import com.musiconline.storage.dto.UploadResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.util.unit.DataSize;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LocalStorageServiceTest {

    @TempDir
    Path tempDir;

    private LocalStorageService service(long maxImageBytes) {
        StorageProperties properties = new StorageProperties(
                tempDir, "/media/uploads",
                DataSize.ofMegabytes(20), DataSize.ofBytes(maxImageBytes), "local");
        return new LocalStorageService(properties);
    }

    @Test
    @DisplayName("图片保存到磁盘并返回可访问 URL")
    void storeImageWritesFile() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "cover.png", "image/png", new byte[]{1, 2, 3, 4});

        UploadResponse response = service(1024).storeImage(file);

        assertThat(response.url()).startsWith("/media/uploads/image/");
        assertThat(response.url()).endsWith(".png");
        String storedName = response.url().substring(response.url().lastIndexOf('/') + 1);
        assertThat(Files.exists(tempDir.resolve("image").resolve(storedName))).isTrue();
    }

    @Test
    @DisplayName("不允许的扩展名被拒绝")
    void unsupportedExtensionIsRejected() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "shell.txt", "text/plain", new byte[]{1});

        assertThatThrownBy(() -> service(1024).storeImage(file))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("不支持");
    }

    @Test
    @DisplayName("超过大小限制的文件被拒绝")
    void oversizedFileIsRejected() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "big.png", "image/png", new byte[]{1, 2, 3});

        assertThatThrownBy(() -> service(2).storeImage(file))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("不能超过");
    }
}
