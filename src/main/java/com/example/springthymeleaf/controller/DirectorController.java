package com.example.springthymeleaf.controller;

import com.example.springthymeleaf.model.Director;
import com.example.springthymeleaf.repository.DirectorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class DirectorController {
    
    @Autowired
    private DirectorRepository directorRepository;
    
    @GetMapping("/director/{id}")
    public String directorDetails(@PathVariable Long id, Model model) {
        Director director = directorRepository.findById(id).orElse(null);
        if (director == null) {
            return "redirect:/";
        }
        model.addAttribute("director", director);
        return "director-details";
    }
}
