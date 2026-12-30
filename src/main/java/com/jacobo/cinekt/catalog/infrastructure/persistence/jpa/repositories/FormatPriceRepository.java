package com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jacobo.cinekt.catalog.domain.model.aggregates.FormatPrice;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreeningFormat;

@Repository
public interface FormatPriceRepository extends JpaRepository<FormatPrice, Long> {

    Optional<FormatPrice> findByCinemaIdAndFormat(Long cinemaId, ScreeningFormat format);

    boolean existsByCinemaIdAndFormat(Long cinemaId, ScreeningFormat format);

    List<FormatPrice> findAllByCinemaIdOrderByFormatAsc(Long cinemaId);
}
