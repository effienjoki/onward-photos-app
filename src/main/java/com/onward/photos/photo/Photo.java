package com.onward.photos.photo;

import java.time.OffsetDateTime;

public record Photo(
        Long id,
        String photoKey,
        String title,
        String description,
        String deliveryReference,
        String uploadedBy,
        String contentType,
        long sizeBytes,
        OffsetDateTime uploadedAt) {
}