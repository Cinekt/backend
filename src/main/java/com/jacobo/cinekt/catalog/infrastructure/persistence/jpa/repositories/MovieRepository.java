package com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Movie;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    @Query("""
            select m from Movie m
            where m.active = true
              and (:featured is null or m.featured = :featured)
              and exists (
                  select 1 from Screening s
                  join s.screen sc
                  join sc.cinema c
                  where s.movie = m
                    and s.startTime > :now
                    and sc.active = true
                    and c.active = true
                    and (:cinemaId is null or c.id = :cinemaId))
            order by m.releaseDate desc
            """)
    List<Movie> findNowShowing(@Param("now") Instant now, @Param("cinemaId") Long cinemaId,
            @Param("featured") Boolean featured);

    List<Movie> findAllByActiveTrueAndUpcomingTrueOrderByReleaseDateAsc();

    Optional<Movie> findBySlugAndActiveTrue(String slug);

    boolean existsBySlug(String slug);

    List<Movie> findAllByOrderByTitleAsc();

    List<Movie> findAllByActiveOrderByTitleAsc(boolean active);
}
