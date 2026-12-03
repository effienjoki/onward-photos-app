package com.onward.photos.web;

import java.time.Duration;

import org.springframework.context.annotation.Profile;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import com.onward.photos.photo.Photo;
import com.onward.photos.photo.PhotoRepository;
import com.onward.photos.storage.LocalPhotoStorage;

/**
 * Local development only. In AWS this endpoint does not exist:
 * photos are viewed through signed CloudFront links.
 */
@Controller
@Profile("local")
public class LocalImageController {

    private final PhotoRepository repository;
    private final LocalPhotoStorage storage;

    public LocalImageController(PhotoRepository repository, LocalPhotoStorage storage) {
        this.repository = repository;
        this.storage = storage;
    }

    @GetMapping("/photos/{id}/image")
    public ResponseEntity<InputStreamResource> image(@PathVariable long id) {
        Photo photo = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(photo.contentType()))
                .contentLength(photo.sizeBytes())
                .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePrivate())
                .header("X-Content-Type-Options", "nosniff")
                .body(new InputStreamResource(storage.load(photo.photoKey())));
    }
}
