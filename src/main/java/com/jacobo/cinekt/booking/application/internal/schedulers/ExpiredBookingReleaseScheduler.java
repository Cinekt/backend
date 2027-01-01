package com.jacobo.cinekt.booking.application.internal.schedulers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.jacobo.cinekt.booking.domain.model.commands.ReleaseExpiredBookingsCommand;
import com.jacobo.cinekt.booking.domain.services.BookingCommandService;

@Component
public class ExpiredBookingReleaseScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExpiredBookingReleaseScheduler.class);

    private final BookingCommandService bookingCommandService;

    public ExpiredBookingReleaseScheduler(BookingCommandService bookingCommandService) {
        this.bookingCommandService = bookingCommandService;
    }

    @Scheduled(fixedDelayString = "${booking.expired-hold-release.delay:PT1M}")
    public void releaseExpiredHolds() {
        var released = bookingCommandService.handle(new ReleaseExpiredBookingsCommand());
        if (released > 0) {
            LOGGER.info("Released {} expired seat holds", released);
        }
    }
}
