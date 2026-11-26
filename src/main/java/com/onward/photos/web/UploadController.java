package com.onward.photos.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.onward.photos.photo.InvalidPhotoException;
import com.onward.photos.photo.PhotoService;

@Controller
public class UploadController {

    private final PhotoService photoService;

    public UploadController(PhotoService photoService) {
        this.photoService = photoService;
    }

    @GetMapping("/upload")
    public String form() {
        return "upload";
    }

    @PostMapping("/upload")
    public String upload(@RequestParam("photo") MultipartFile photo,
                         @RequestParam(value = "title", required = false) String title,
                         @RequestParam(value = "description", required = false) String description,
                         @RequestParam(value = "deliveryReference", required = false) String deliveryReference,
                         @RequestParam(value = "uploadedBy", required = false) String uploadedBy,
                         Model model,
                         RedirectAttributes redirect) {
        try {
            photoService.upload(photo, title, description, deliveryReference, uploadedBy);
        } catch (InvalidPhotoException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("title", title);
            model.addAttribute("description", description);
            model.addAttribute("deliveryReference", deliveryReference);
            model.addAttribute("uploadedBy", uploadedBy);
            return "upload";
        }
        redirect.addFlashAttribute("message", "Photo uploaded.");
        return "redirect:/gallery";
    }
}