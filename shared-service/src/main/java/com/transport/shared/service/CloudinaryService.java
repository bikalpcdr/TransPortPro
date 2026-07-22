package com.transport.shared.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.transport.shared.dto.response.CloudinaryUploadResponse;
import com.transport.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;
    private final RetryTemplate cloudinaryRetryTemplate;

    public CloudinaryUploadResponse uploadImage(MultipartFile file) {
        try {
            Map<?, ?> uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap("folder", "transport-pro/images")
            );

            return new CloudinaryUploadResponse(
                    uploadResult.get("secure_url").toString(),
                    uploadResult.get("public_id").toString()
            );

        } catch (IOException e) {
            log.error("Cloudinary upload failed for file: {}", file.getOriginalFilename(), e);
            throw new BusinessException("Cloudinary upload failed", "FAILED_TO_UPLOAD_IN_CLOUDINARY", 500);
        }
    }

    @Async("cloudinaryExecutor")
    public CompletableFuture<CloudinaryUploadResponse> uploadImageAsync(MultipartFile file) {
        log.info("Starting async Cloudinary upload with retry for file: {}", file.getOriginalFilename());

        try {
            CloudinaryUploadResponse response = cloudinaryRetryTemplate.execute(context -> {
                log.info("Attempt {} for Cloudinary upload: {}", context.getRetryCount() + 1, file.getOriginalFilename());
                return uploadImage(file);
            });

            log.info("Successfully completed async Cloudinary upload with retry for file: {}", file.getOriginalFilename());
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            log.error("Async Cloudinary upload with retry failed for file: {}", file.getOriginalFilename(), e);
            return CompletableFuture.failedFuture(e);
        }
    }

    public void deleteImage(String publicId) {
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            log.info("Successfully deleted image with publicId: {}", publicId);
        } catch (Exception e) {
            log.error("Cloudinary delete failed for publicId: {}", publicId, e);
            throw new BusinessException("Cloudinary delete failed","FAILED_TO_DELTE_IMAGE_FROM_CLOUDINARY");
        }
    }

    @Async("cloudinaryExecutor")
    public CompletableFuture<Void> deleteImageAsync(String publicId) {
        log.info("Starting async Cloudinary delete with retry for publicId: {}", publicId);

        try {
            cloudinaryRetryTemplate.execute(context -> {
                log.info("Attempt {} for Cloudinary delete: {}", context.getRetryCount() + 1, publicId);
                deleteImage(publicId);
                return null;
            });

            log.info("Successfully completed async Cloudinary delete with retry for publicId: {}", publicId);
            return CompletableFuture.completedFuture(null);
        } catch (Exception e) {
            log.error("Async Cloudinary delete with retry failed for publicId: {}", publicId, e);
            return CompletableFuture.failedFuture(e);
        }
    }
}
