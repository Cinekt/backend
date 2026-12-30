package com.jacobo.cinekt.catalog.application.internal.queryservices;

import java.util.List;

import org.springframework.stereotype.Service;

import com.jacobo.cinekt.catalog.domain.model.aggregates.SeatTypeSurcharge;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllSeatTypeSurchargesQuery;
import com.jacobo.cinekt.catalog.domain.services.SeatTypeSurchargeQueryService;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.SeatTypeSurchargeRepository;

@Service
public class SeatTypeSurchargeQueryServiceImpl implements SeatTypeSurchargeQueryService {

    private final SeatTypeSurchargeRepository seatTypeSurchargeRepository;

    public SeatTypeSurchargeQueryServiceImpl(SeatTypeSurchargeRepository seatTypeSurchargeRepository) {
        this.seatTypeSurchargeRepository = seatTypeSurchargeRepository;
    }

    @Override
    public List<SeatTypeSurcharge> handle(GetAllSeatTypeSurchargesQuery query) {
        return seatTypeSurchargeRepository.findAllByOrderBySeatTypeAsc();
    }
}
