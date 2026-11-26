package com.onward.photos.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AboutController {

    private final String ownerName;
    private final String labName;

    public AboutController(@Value("${onward.owner-name}") String ownerName,
                           @Value("${onward.lab-name}") String labName) {
        this.ownerName = ownerName;
        this.labName = labName;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/gallery";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("ownerName", ownerName);
        model.addAttribute("labName", labName);
        return "about";
    }
}