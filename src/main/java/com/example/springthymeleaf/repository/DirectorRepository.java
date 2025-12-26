package com.example.springthymeleaf.repository;

import com.example.springthymeleaf.model.Director;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DirectorRepository extends JpaRepository<Director, Long> {
    Optional<Director> findByName(String name);
    Optional<Director> findByTmdbId(Integer tmdbId);
}
