package com.example.springthymeleaf.controller;

import com.example.springthymeleaf.model.Movie;
import com.example.springthymeleaf.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private MovieService movieService;

    @GetMapping("/")
    public String index(@RequestParam(required = false) String genre,
                       @RequestParam(required = false) String search,
                       Model model) {
        List<Movie> movies;
        
        if (search != null && !search.isEmpty()) {
            movies = movieService.searchMovies(search);
        } else if (genre != null && !genre.isEmpty()) {
            movies = movieService.getMoviesByGenre(genre);
        } else {
            movies = movieService.getAllMovies();
        }
        
        // Debug: Check if directors are loaded
        if (!movies.isEmpty()) {
            Movie firstMovie = movies.get(0);
            System.out.println("First movie: " + firstMovie.getTitle());
            System.out.println("Director: " + (firstMovie.getDirector() != null ? firstMovie.getDirector().getName() : "NULL"));
        }
        
        model.addAttribute("movies", movies);
        model.addAttribute("selectedGenre", genre);
        model.addAttribute("searchQuery", search);
        
        
        return "index";
    }
    
    @GetMapping("/movie/{id}")
    public String movieDetails(@PathVariable Long id, Model model) {
        // Hot reload test - if you see this comment in your IDE, hot reload is working!
        Movie movie = movieService.getMovieById(id);
        if (movie == null) {
            return "redirect:/";
        }
        model.addAttribute("movie", movie);
        return "movie-details";
    }
}
