package com.example.springthymeleaf.config;

import com.example.springthymeleaf.model.Director;
import com.example.springthymeleaf.model.Movie;
import com.example.springthymeleaf.repository.MovieRepository;
import com.example.springthymeleaf.service.DirectorService;
import com.example.springthymeleaf.service.TmdbService;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Random;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private MovieRepository movieRepository;
    
    @Autowired
    private TmdbService tmdbService;
    
    @Autowired
    private DirectorService directorService;
    
    @Value("${movie.init.movies-per-year:1}")
    private int moviesPerYear;
    
    @Value("${movie.init.start-year:1950}")
    private int startYear;
    
    private final Random random = new Random();
    
    @Override
    public void run(String... args) throws Exception {
        if (movieRepository.count() == 0) {
            System.out.println("Starting to fetch movies from TMDB...");
            System.out.println("Configuration: " + moviesPerYear + " movies per year, starting from " + startYear);
            
            int currentYear = LocalDate.now().getYear();
            
            for (int year = startYear; year <= currentYear; year++) {
                System.out.println("\nFetching movies for year: " + year);
                fetchMoviesForYear(year, moviesPerYear);
                
                // Small delay to avoid rate limiting
                Thread.sleep(250);
            }
            
            System.out.println("\nFinished loading movies. Total: " + movieRepository.count());
        }
    }
    
    private void fetchMoviesForYear(int year, int limit) {
        int added = 0;
        int page = 1;
        
        while (added < limit && page <= 5) { // Max 5 pages per year
            JsonArray movies = tmdbService.discoverMoviesByYear(year, page);
            
            if (movies.size() == 0) {
                break;
            }
            
            for (int i = 0; i < movies.size() && added < limit; i++) {
                JsonObject movieData = movies.get(i).getAsJsonObject();
                
                // Check if poster is available
                if (!movieData.has("poster_path") || movieData.get("poster_path").isJsonNull()) {
                    continue; // Skip movies without posters
                }
                
                String posterPath = movieData.get("poster_path").getAsString();
                String posterUrl = tmdbService.getPosterUrl(posterPath);
                
                if (posterUrl == null) {
                    continue; // Skip if poster URL is invalid
                }
                
                // Get movie details
                int movieId = movieData.get("id").getAsInt();
                JsonObject detailedMovie = tmdbService.getMovieDetailsById(movieId);
                
                if (detailedMovie != null) {
                    // Fetch director
                    JsonObject directorInfo = tmdbService.getDirectorInfo(movieId);
                    
                    Movie movie = createMovieFromTmdb(detailedMovie, posterUrl, directorInfo);
                    if (movie != null) {
                        movieRepository.save(movie);
                        added++;
                        String directorName = movie.getDirector() != null ? movie.getDirector().getName() : "Unknown";
                        System.out.println("  Added: " + movie.getTitle() + " (" + movie.getYear() + ") - Dir: " + directorName);
                    }
                }
            }
            
            page++;
        }
    }
    
    private Movie createMovieFromTmdb(JsonObject movieData, String posterUrl, JsonObject directorInfo) {
        try {
            Movie movie = new Movie();
            
            // Title
            if (movieData.has("title")) {
                movie.setTitle(movieData.get("title").getAsString());
            } else {
                return null;
            }
            
            // Year
            if (movieData.has("release_date") && !movieData.get("release_date").isJsonNull()) {
                String releaseDate = movieData.get("release_date").getAsString();
                if (releaseDate.length() >= 4) {
                    movie.setYear(Integer.parseInt(releaseDate.substring(0, 4)));
                }
            } else {
                return null;
            }
            
            // Description
            if (movieData.has("overview") && !movieData.get("overview").isJsonNull()) {
                movie.setDescription(movieData.get("overview").getAsString());
            } else {
                movie.setDescription("No description available.");
            }
            
            // Genre (get first genre)
            if (movieData.has("genres") && movieData.get("genres").isJsonArray()) {
                JsonArray genres = movieData.getAsJsonArray("genres");
                if (genres.size() > 0) {
                    JsonObject genre = genres.get(0).getAsJsonObject();
                    movie.setGenre(genre.get("name").getAsString());
                } else {
                    movie.setGenre("General");
                }
            } else {
                movie.setGenre("General");
            }
            
            // Director
            if (directorInfo != null && directorInfo.has("name")) {
                String directorName = directorInfo.get("name").getAsString();
                Integer tmdbId = directorInfo.has("id") ? directorInfo.get("id").getAsInt() : null;
                String profilePath = null;
                if (directorInfo.has("profile_path") && !directorInfo.get("profile_path").isJsonNull()) {
                    profilePath = directorInfo.get("profile_path").getAsString();
                }
                
                Director director = directorService.findOrCreateDirector(directorName, tmdbId, profilePath);
                movie.setDirector(director);
            }
            
            // Poster
            movie.setImageUrl(posterUrl);
            
            // Random number of copies (2-6)
            int copies = 2 + random.nextInt(5);
            movie.setTotalCopies(copies);
            movie.setAvailableCopies(copies);
            
            return movie;
        } catch (Exception e) {
            System.err.println("Error creating movie: " + e.getMessage());
            return null;
        }
    }
}
