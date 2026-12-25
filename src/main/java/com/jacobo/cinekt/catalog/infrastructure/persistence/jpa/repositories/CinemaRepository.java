package com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Cinema;

@Repository
public interface CinemaRepository extends JpaRepository<Cinema, Long> {

    List<Cinema> findAllByActiveTrueOrderByNameAsc();

    List<Cinema> findAllByOrderByNameAsc();

    List<Cinema> findAllByActiveOrderByNameAsc(boolean active);

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);
}
