package com.example.springthymeleaf.service;

import com.example.springthymeleaf.model.Director;
import com.example.springthymeleaf.repository.DirectorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DirectorService {
    
    @Autowired
    private DirectorRepository directorRepository;
    
    public Director findOrCreateDirector(String name, Integer tmdbId, String profilePath) {
        // Try to find by TMDB ID first
        if (tmdbId != null) {
            Director director = directorRepository.findByTmdbId(tmdbId).orElse(null);
            if (director != null) {
                return director;
            }
        }
        
        // Try to find by name
        Director director = directorRepository.findByName(name).orElse(null);
        if (director != null) {
            // Update TMDB info if missing
            if (director.getTmdbId() == null && tmdbId != null) {
                director.setTmdbId(tmdbId);
                director.setProfilePath(profilePath);
                return directorRepository.save(director);
            }
            return director;
        }
        
        // Create new director
        Director newDirector = new Director(name);
        newDirector.setTmdbId(tmdbId);
        newDirector.setProfilePath(profilePath);
        return directorRepository.save(newDirector);
    }
}
