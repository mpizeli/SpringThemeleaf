package com.example.springthymeleaf.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class TmdbService {
    
    @Value("${tmdb.api.key}")
    private String apiKey;
    
    @Value("${tmdb.api.base-url}")
    private String baseUrl;
    
    @Value("${tmdb.image.base-url}")
    private String imageBaseUrl;
    
    private final OkHttpClient client = new OkHttpClient();
    
    public JsonObject searchMovie(String title, Integer year) {
        try {
            String url = baseUrl + "/search/movie?api_key=" + apiKey + 
                        "&query=" + title.replace(" ", "%20");
            
            if (year != null) {
                url += "&year=" + year;
            }
            
            Request request = new Request.Builder()
                    .url(url)
                    .build();
            
            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String jsonData = response.body().string();
                    JsonObject jsonObject = JsonParser.parseString(jsonData).getAsJsonObject();
                    JsonArray results = jsonObject.getAsJsonArray("results");
                    
                    if (results.size() > 0) {
                        return results.get(0).getAsJsonObject();
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error fetching movie from TMDB: " + e.getMessage());
        }
        return null;
    }
    
    public String getMovieDetails(String title, Integer year) {
        JsonObject movie = searchMovie(title, year);
        if (movie != null && movie.has("poster_path") && !movie.get("poster_path").isJsonNull()) {
            return imageBaseUrl + movie.get("poster_path").getAsString();
        }
        return null;
    }
    
    public String getDescription(String title, Integer year) {
        JsonObject movie = searchMovie(title, year);
        if (movie != null && movie.has("overview")) {
            return movie.get("overview").getAsString();
        }
        return null;
    }
    
    public JsonArray discoverMoviesByYear(int year, int page) {
        try {
            String url = baseUrl + "/discover/movie?api_key=" + apiKey + 
                        "&primary_release_year=" + year +
                        "&sort_by=popularity.desc" +
                        "&page=" + page +
                        "&vote_count.gte=50";
            
            Request request = new Request.Builder()
                    .url(url)
                    .build();
            
            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String jsonData = response.body().string();
                    JsonObject jsonObject = JsonParser.parseString(jsonData).getAsJsonObject();
                    return jsonObject.getAsJsonArray("results");
                }
            }
        } catch (IOException e) {
            System.err.println("Error discovering movies from TMDB: " + e.getMessage());
        }
        return new JsonArray();
    }
    
    public JsonObject getMovieDetailsById(int movieId) {
        try {
            String url = baseUrl + "/movie/" + movieId + "?api_key=" + apiKey;
            
            Request request = new Request.Builder()
                    .url(url)
                    .build();
            
            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String jsonData = response.body().string();
                    return JsonParser.parseString(jsonData).getAsJsonObject();
                }
            }
        } catch (IOException e) {
            System.err.println("Error fetching movie details from TMDB: " + e.getMessage());
        }
        return null;
    }
    
    public String getPosterUrl(String posterPath) {
        if (posterPath != null && !posterPath.isEmpty()) {
            return imageBaseUrl + posterPath;
        }
        return null;
    }
    
    public String getDirector(int movieId) {
        JsonObject directorInfo = getDirectorInfo(movieId);
        if (directorInfo != null && directorInfo.has("name")) {
            return directorInfo.get("name").getAsString();
        }
        return "Unknown";
    }
    
    public JsonObject getDirectorInfo(int movieId) {
        try {
            String url = baseUrl + "/movie/" + movieId + "/credits?api_key=" + apiKey;
            
            Request request = new Request.Builder()
                    .url(url)
                    .build();
            
            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String jsonData = response.body().string();
                    JsonObject jsonObject = JsonParser.parseString(jsonData).getAsJsonObject();
                    
                    if (jsonObject.has("crew")) {
                        JsonArray crew = jsonObject.getAsJsonArray("crew");
                        for (int i = 0; i < crew.size(); i++) {
                            JsonObject member = crew.get(i).getAsJsonObject();
                            if (member.has("job") && "Director".equals(member.get("job").getAsString())) {
                                return member;
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error fetching credits from TMDB: " + e.getMessage());
        }
        return null;
    }
}
