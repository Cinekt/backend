package com.jacobo.cinekt.catalog.application.internal.commandservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jacobo.cinekt.catalog.domain.model.aggregates.SeatTypeSurcharge;
import com.jacobo.cinekt.catalog.domain.model.commands.SetSeatTypeSurchargeCommand;
import com.jacobo.cinekt.catalog.domain.services.SeatTypeSurchargeCommandService;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.SeatTypeSurchargeRepository;

@Service
public class SeatTypeSurchargeCommandServiceImpl implements SeatTypeSurchargeCommandService {

    private final SeatTypeSurchargeRepository seatTypeSurchargeRepository;

    public SeatTypeSurchargeCommandServiceImpl(SeatTypeSurchargeRepository seatTypeSurchargeRepository) {
        this.seatTypeSurchargeRepository = seatTypeSurchargeRepository;
    }

    @Override
    @Transactional
    public SeatTypeSurcharge handle(SetSeatTypeSurchargeCommand command) {
        var surcharge = seatTypeSurchargeRepository.findBySeatType(command.seatType())
                .map(existing -> {
                    existing.changeSurcharge(command.surcharge());
                    return existing;
                })
                .orElseGet(() -> new SeatTypeSurcharge(command.seatType(), command.surcharge()));
        return seatTypeSurchargeRepository.save(surcharge);
    }
}
