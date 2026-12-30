package com.jacobo.cinekt.catalog.application.internal.commandservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jacobo.cinekt.catalog.domain.model.aggregates.FormatPrice;
import com.jacobo.cinekt.catalog.domain.model.commands.SetFormatPriceCommand;
import com.jacobo.cinekt.catalog.domain.services.FormatPriceCommandService;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.CinemaRepository;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.FormatPriceRepository;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceNotFoundException;

@Service
public class FormatPriceCommandServiceImpl implements FormatPriceCommandService {

    private final FormatPriceRepository formatPriceRepository;
    private final CinemaRepository cinemaRepository;

    public FormatPriceCommandServiceImpl(FormatPriceRepository formatPriceRepository,
            CinemaRepository cinemaRepository) {
        this.formatPriceRepository = formatPriceRepository;
        this.cinemaRepository = cinemaRepository;
    }

    @Override
    @Transactional
    public FormatPrice handle(SetFormatPriceCommand command) {
        var cinema = cinemaRepository.findById(command.cinemaId())
                .orElseThrow(() -> new ResourceNotFoundException("Cinema " + command.cinemaId() + " was not found"));
        var formatPrice = formatPriceRepository.findByCinemaIdAndFormat(command.cinemaId(), command.format())
                .map(existing -> {
                    existing.changePrice(command.price());
                    return existing;
                })
                .orElseGet(() -> new FormatPrice(cinema, command.format(), command.price()));
        return formatPriceRepository.save(formatPrice);
    }
}
