package com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Screen;

@Repository
public interface ScreenRepository extends JpaRepository<Screen, Long> {

    boolean existsByCinemaIdAndName(Long cinemaId, String name);

    boolean existsByCinemaIdAndNameAndIdNot(Long cinemaId, String name, Long id);

    List<Screen> findAllByCinemaIdOrderByNameAsc(Long cinemaId);

    List<Screen> findAllByCinemaIdAndActiveOrderByNameAsc(Long cinemaId, boolean active);

    @EntityGraph(attributePaths = "seats")
    Optional<Screen> findWithSeatsById(Long id);
}
