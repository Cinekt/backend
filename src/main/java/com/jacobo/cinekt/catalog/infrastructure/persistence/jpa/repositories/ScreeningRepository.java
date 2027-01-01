package com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Screening;
import com.jacobo.cinekt.catalog.domain.model.entities.Seat;

@Repository
public interface ScreeningRepository extends JpaRepository<Screening, Long> {

    @Query("""
            select s from Screening s
            where s.screen.id = :screenId
              and s.startTime < :end
              and s.endTime > :start
            order by s.startTime
            """)
    List<Screening> findOverlappingScreenings(@Param("screenId") Long screenId, @Param("start") Instant start,
            @Param("end") Instant end);

    boolean existsByScreenId(Long screenId);

    @Query("""
            select s from Screening s
            join fetch s.movie
            join fetch s.screen sc
            join fetch sc.cinema
            where s.id = :screeningId
            """)
    Optional<Screening> findWithMovieScreenAndCinemaById(@Param("screeningId") Long screeningId);

    @Query("""
            select seat from Screening s
            join s.screen sc
            join sc.seats seat
            where s.id = :screeningId
              and seat.id = :seatId
            """)
    Optional<Seat> findSeatOfScreening(@Param("screeningId") Long screeningId, @Param("seatId") Long seatId);

    @Query("""
            select s from Screening s
            join fetch s.screen sc
            join fetch sc.cinema c
            where s.movie.id = :movieId
              and s.movie.active = true
              and sc.active = true
              and c.active = true
              and s.startTime >= :from
              and s.startTime < :to
            order by c.name, s.startTime
            """)
    List<Screening> findPublicScreeningsOfMovieBetween(@Param("movieId") Long movieId, @Param("from") Instant from,
            @Param("to") Instant to);
}
