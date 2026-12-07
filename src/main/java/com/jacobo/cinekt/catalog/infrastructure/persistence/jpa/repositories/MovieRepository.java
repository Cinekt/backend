package com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Movie;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findAllByActiveTrueOrderByReleaseDateDesc();

    List<Movie> findAllByActiveTrueAndFeaturedOrderByReleaseDateDesc(boolean featured);

    List<Movie> findAllByActiveTrueAndUpcomingTrueOrderByReleaseDateAsc();

    Optional<Movie> findBySlugAndActiveTrue(String slug);

    boolean existsBySlug(String slug);

    List<Movie> findAllByOrderByTitleAsc();

    List<Movie> findAllByActiveOrderByTitleAsc(boolean active);
}
