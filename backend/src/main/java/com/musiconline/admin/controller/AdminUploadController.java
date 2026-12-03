package com.musiconline.admin.controller;

import com.musiconline.common.api.ApiResponse;
import com.musiconline.storage.StorageService;
import com.musiconline.storage.dto.UploadResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/uploads")
@RequiredArgsConstructor
public class AdminUploadController {

    private final StorageService storageService;

    @PostMapping("/audio")
    public ApiResponse<UploadResponse> uploadAudio(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok("上传成功", storageService.storeAudio(file));
    }

    @PostMapping("/image")
    public ApiResponse<UploadResponse> uploadImage(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok("上传成功", storageService.storeImage(file));
    }
}
