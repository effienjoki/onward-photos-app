package com.onward.photos.web;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.onward.photos.delivery.PhotoLinks;
import com.onward.photos.photo.Photo;
import com.onward.photos.photo.PhotoRepository;

@Controller
public class GalleryController {

    private static final int GALLERY_SIZE = 50;

    private final PhotoRepository repository;
    private final PhotoLinks links;

    public GalleryController(PhotoRepository repository, PhotoLinks links) {
        this.repository = repository;
        this.links = links;
    }

    @GetMapping("/gallery")
    public String gallery(Model model) {
        List<Photo> photos = repository.findLatest(GALLERY_SIZE);
        Map<Long, String> imageUrls = new LinkedHashMap<>();
        for (Photo photo : photos) {
            imageUrls.put(photo.id(), links.linkFor(photo));
        }
        model.addAttribute("photos", photos);
        model.addAttribute("imageUrls", imageUrls);
        return "gallery";
    }
}
