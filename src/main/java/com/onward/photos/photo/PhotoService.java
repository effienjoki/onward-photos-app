package com.onward.photos.photo;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.onward.photos.storage.PhotoStorage;

@Service
public class PhotoService {

    private static final long MAX_SIZE_BYTES = 10L * 1024 * 1024;

    private final PhotoStorage storage;
    private final PhotoRepository repository;

    public PhotoService(PhotoStorage storage, PhotoRepository repository) {
        this.storage = storage;
        this.repository = repository;
    }

    public long upload(MultipartFile file, String title, String description,
                       String deliveryReference, String uploadedBy) {
        if (file == null || file.isEmpty()) {
            throw new InvalidPhotoException("Please choose a photo to upload.");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new InvalidPhotoException("The photo must be 10 MB or smaller.");
        }
        String cleanTitle = required(title, "Title", 150);
        String cleanDescription = optional(description, "Description", 1000);
        String cleanReference = optional(deliveryReference, "Delivery reference", 50);
        String cleanUploadedBy = optional(uploadedBy, "Uploaded by", 100);

        ImageType type = detectType(file);
        String key = "photos/" + UUID.randomUUID() + type.extension();

        try (InputStream content = file.getInputStream()) {
            storage.save(key, content, file.getSize(), type.contentType());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read the uploaded photo", e);
        }

        return repository.save(key, cleanTitle, cleanDescription, cleanReference,
                cleanUploadedBy, type.contentType(), file.getSize());
    }

    private ImageType detectType(MultipartFile file) {
        byte[] header;
        try (InputStream in = file.getInputStream()) {
            header = in.readNBytes(12);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read the uploaded photo", e);
        }
        if (header.length >= 3
                && (header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF) {
            return ImageType.JPEG;
        }
        if (header.length >= 4
                && (header[0] & 0xFF) == 0x89 && header[1] == 'P' && header[2] == 'N' && header[3] == 'G') {
            return ImageType.PNG;
        }
        if (header.length >= 12
                && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P') {
            return ImageType.WEBP;
        }
        throw new InvalidPhotoException("Only JPEG, PNG or WebP photos are accepted.");
    }

    private static String required(String value, String label, int maxLength) {
        String cleaned = optional(value, label, maxLength);
        if (cleaned == null) {
            throw new InvalidPhotoException(label + " is required.");
        }
        return cleaned;
    }

    private static String optional(String value, String label, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String cleaned = value.strip();
        if (cleaned.length() > maxLength) {
            throw new InvalidPhotoException(label + " must be " + maxLength + " characters or fewer.");
        }
        return cleaned;
    }

    enum ImageType {
        JPEG("image/jpeg", ".jpg"),
        PNG("image/png", ".png"),
        WEBP("image/webp", ".webp");

        private final String contentType;
        private final String extension;

        ImageType(String contentType, String extension) {
            this.contentType = contentType;
            this.extension = extension;
        }

        String contentType() {
            return contentType;
        }

        String extension() {
            return extension;
        }
    }
}