package com.example.springthymeleaf.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "directors")
public class Director {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String name;
    
    @Column(name = "tmdb_id")
    private Integer tmdbId;
    
    @Column(name = "profile_path")
    private String profilePath;
    
    @OneToMany(mappedBy = "director", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Movie> movies = new ArrayList<>();
    
    public Director() {}
    
    public Director(String name) {
        this.name = name;
    }
    
    // Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public Integer getTmdbId() {
        return tmdbId;
    }
    
    public void setTmdbId(Integer tmdbId) {
        this.tmdbId = tmdbId;
    }
    
    public String getProfilePath() {
        return profilePath;
    }
    
    public void setProfilePath(String profilePath) {
        this.profilePath = profilePath;
    }
    
    public List<Movie> getMovies() {
        return movies;
    }
    
    public void setMovies(List<Movie> movies) {
        this.movies = movies;
    }
}
