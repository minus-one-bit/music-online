package com.musiconline.storage;

import com.musiconline.common.exception.BusinessException;
import com.musiconline.config.MinioProperties;
import com.musiconline.config.StorageProperties;
import com.musiconline.storage.dto.UploadResponse;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.SetBucketPolicyArgs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.util.unit.DataSize;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MinioStorageServiceTest {

    @Mock
    private MinioClient minioClient;

    private MinioStorageService service(long maxImageBytes) {
        StorageProperties storage = new StorageProperties(
                Path.of("unused"), "/media/uploads",
                DataSize.ofMegabytes(20), DataSize.ofBytes(maxImageBytes), "minio");
        MinioProperties minio = new MinioProperties(
                "http://minio:9000", "access", "secret",
                "music-online", "http://cdn.example");
        return new MinioStorageService(storage, minio, minioClient);
    }

    @Test
    @DisplayName("图片上传到 MinIO 并返回公开 URL")
    void uploadsImageAndReturnsUrl() throws Exception {
        when(minioClient.bucketExists(any(BucketExistsArgs.class))).thenReturn(true);
        when(minioClient.putObject(any(PutObjectArgs.class))).thenReturn(null);
        MockMultipartFile file = new MockMultipartFile(
                "file", "cover.png", "image/png", new byte[]{1, 2, 3});

        UploadResponse response = service(1024).storeImage(file);

        assertThat(response.url())
                .startsWith("http://cdn.example/music-online/image/")
                .endsWith(".png");
        ArgumentCaptor<SetBucketPolicyArgs> policyCaptor =
                ArgumentCaptor.forClass(SetBucketPolicyArgs.class);
        verify(minioClient).setBucketPolicy(policyCaptor.capture());
        assertThat(policyCaptor.getValue().bucket()).isEqualTo("music-online");
        verify(minioClient, never()).makeBucket(any(MakeBucketArgs.class));
        verify(minioClient).putObject(any(PutObjectArgs.class));
    }

    @Test
    @DisplayName("不支持的扩展名在上传前被拒绝")
    void rejectsUnsupportedExtension() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "script.sh", "text/plain", new byte[]{1});

        assertThatThrownBy(() -> service(1024).storeImage(file))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("不支持");
    }

    @Test
    @DisplayName("超过大小限制的文件被拒绝")
    void rejectsOversizedFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "big.png", "image/png", new byte[]{1, 2, 3});

        assertThatThrownBy(() -> service(2).storeImage(file))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("不能超过");
    }
}
