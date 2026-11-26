package com.onward.photos.photo;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class PhotoRepository {

    private final JdbcClient jdbc;

    public PhotoRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public long save(String photoKey, String title, String description,
                     String deliveryReference, String uploadedBy,
                     String contentType, long sizeBytes) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.sql("""
                INSERT INTO photos (photo_key, title, description, delivery_reference,
                                    uploaded_by, content_type, size_bytes)
                VALUES (:photoKey, :title, :description, :deliveryReference,
                        :uploadedBy, :contentType, :sizeBytes)
                """)
                .param("photoKey", photoKey)
                .param("title", title)
                .param("description", description)
                .param("deliveryReference", deliveryReference)
                .param("uploadedBy", uploadedBy)
                .param("contentType", contentType)
                .param("sizeBytes", sizeBytes)
                .update(keys, "id");
        return keys.getKeyAs(Long.class);
    }

    public List<Photo> findLatest(int limit) {
        return jdbc.sql("SELECT * FROM photos ORDER BY uploaded_at DESC LIMIT :limit")
                .param("limit", limit)
                .query(Photo.class)
                .list();
    }

    public Optional<Photo> findById(long id) {
        return jdbc.sql("SELECT * FROM photos WHERE id = :id")
                .param("id", id)
                .query(Photo.class)
                .optional();
    }
}