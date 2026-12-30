package com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jacobo.cinekt.catalog.domain.model.aggregates.SeatTypeSurcharge;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatType;

@Repository
public interface SeatTypeSurchargeRepository extends JpaRepository<SeatTypeSurcharge, Long> {

    Optional<SeatTypeSurcharge> findBySeatType(SeatType seatType);

    List<SeatTypeSurcharge> findAllByOrderBySeatTypeAsc();
}
