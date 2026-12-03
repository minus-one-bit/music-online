package com.musiconline.storage;

import com.musiconline.storage.dto.UploadResponse;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    UploadResponse storeAudio(MultipartFile file);

    UploadResponse storeImage(MultipartFile file);
}
