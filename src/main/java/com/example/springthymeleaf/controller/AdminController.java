package com.example.springthymeleaf.controller;

import com.example.springthymeleaf.model.Director;
import com.example.springthymeleaf.model.Movie;
import com.example.springthymeleaf.repository.MovieRepository;
import com.example.springthymeleaf.service.DirectorService;
import com.example.springthymeleaf.service.TmdbService;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
public class AdminController {
    
    @Autowired
    private MovieRepository movieRepository;
    
    @Autowired
    private TmdbService tmdbService;
    
    @Autowired
    private DirectorService directorService;
    
    @GetMapping("/admin/update-directors")
    @ResponseBody
    public String updateDirectors() {
        List<Movie> movies = movieRepository.findAll();
        int updated = 0;
        
        for (Movie movie : movies) {
            String currentDirectorName = movie.getDirector() != null ? movie.getDirector().getName() : null;
            if ("Various".equals(currentDirectorName) || "Unknown".equals(currentDirectorName) || currentDirectorName == null) {
                try {
                    // Search for the movie in TMDB
                    JsonObject movieData = tmdbService.searchMovie(movie.getTitle(), movie.getYear());
                    
                    if (movieData != null && movieData.has("id")) {
                        int movieId = movieData.get("id").getAsInt();
                        JsonObject directorInfo = tmdbService.getDirectorInfo(movieId);
                        
                        if (directorInfo != null && directorInfo.has("name")) {
                            String directorName = directorInfo.get("name").getAsString();
                            Integer tmdbId = directorInfo.has("id") ? directorInfo.get("id").getAsInt() : null;
                            String profilePath = null;
                            if (directorInfo.has("profile_path") && !directorInfo.get("profile_path").isJsonNull()) {
                                profilePath = directorInfo.get("profile_path").getAsString();
                            }
                            
                            Director director = directorService.findOrCreateDirector(directorName, tmdbId, profilePath);
                            movie.setDirector(director);
                            movieRepository.save(movie);
                            updated++;
                            
                            System.out.println("Updated: " + movie.getTitle() + " - Director: " + directorName);
                        }
                    }
                    
                    // Small delay to avoid rate limiting
                    Thread.sleep(250);
                } catch (Exception e) {
                    System.err.println("Error updating " + movie.getTitle() + ": " + e.getMessage());
                }
            }
        }
        
        return "Updated " + updated + " movies with director information. Check console for details.";
    }
}
