package com.jacobo.cinekt.catalog.application.internal.queryservices;

import java.util.List;

import org.springframework.stereotype.Service;

import com.jacobo.cinekt.catalog.domain.model.aggregates.FormatPrice;
import com.jacobo.cinekt.catalog.domain.model.queries.GetFormatPricesByCinemaQuery;
import com.jacobo.cinekt.catalog.domain.services.FormatPriceQueryService;
import com.jacobo.cinekt.catalog.infrastructure.persistence.jpa.repositories.FormatPriceRepository;

@Service
public class FormatPriceQueryServiceImpl implements FormatPriceQueryService {

    private final FormatPriceRepository formatPriceRepository;

    public FormatPriceQueryServiceImpl(FormatPriceRepository formatPriceRepository) {
        this.formatPriceRepository = formatPriceRepository;
    }

    @Override
    public List<FormatPrice> handle(GetFormatPricesByCinemaQuery query) {
        return formatPriceRepository.findAllByCinemaIdOrderByFormatAsc(query.cinemaId());
    }
}
