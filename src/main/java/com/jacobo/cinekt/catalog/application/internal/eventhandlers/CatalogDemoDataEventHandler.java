package com.jacobo.cinekt.catalog.application.internal.eventhandlers;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Cinema;
import com.jacobo.cinekt.catalog.domain.model.aggregates.Movie;
import com.jacobo.cinekt.catalog.domain.model.aggregates.Screen;
import com.jacobo.cinekt.catalog.domain.model.commands.CreateCinemaCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.CreateMovieCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.CreateScreenCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.CreateScreeningCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.ReplaceScreenLayoutCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.SetFormatPriceCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.SetSeatTypeSurchargeCommand;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllCinemasForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllMoviesForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllScreensByCinemaForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.CinemaDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.MovieDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.PriceAmount;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreenDetails;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.ScreeningFormat;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatLayout;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatPlacement;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.SeatType;
import com.jacobo.cinekt.catalog.domain.model.valueobjects.Slug;
import com.jacobo.cinekt.catalog.domain.services.CinemaCommandService;
import com.jacobo.cinekt.catalog.domain.services.CinemaQueryService;
import com.jacobo.cinekt.catalog.domain.services.FormatPriceCommandService;
import com.jacobo.cinekt.catalog.domain.services.MovieCommandService;
import com.jacobo.cinekt.catalog.domain.services.MovieQueryService;
import com.jacobo.cinekt.catalog.domain.services.ScreenCommandService;
import com.jacobo.cinekt.catalog.domain.services.ScreenQueryService;
import com.jacobo.cinekt.catalog.domain.services.ScreeningCommandService;
import com.jacobo.cinekt.catalog.domain.services.SeatTypeSurchargeCommandService;
import com.jacobo.cinekt.shared.domain.model.exceptions.InvalidRequestException;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceConflictException;

@Service
@Profile("dev")
public class CatalogDemoDataEventHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(CatalogDemoDataEventHandler.class);

    private static final int SCHEDULED_DAYS = 7;
    private static final List<LocalTime> SLOTS = List.of(
            LocalTime.of(11, 30), LocalTime.of(14, 45), LocalTime.of(18, 0), LocalTime.of(21, 15));

    private static final List<DemoMovie> MOVIES = List.of(
            new DemoMovie("Dune: Parte Dos",
                    "Paul Atreides se une a los Fremen para vengar a su familia mientras intenta evitar un futuro terrible que solo él puede prever.",
                    166, "+14", "Ciencia ficción", "Denis Villeneuve", "Timothée Chalamet, Zendaya, Rebecca Ferguson",
                    LocalDate.of(2024, 2, 29), true, false, true),
            new DemoMovie("Intensa-Mente 2",
                    "Riley entra en la adolescencia y nuevas emociones llegan al cuartel general, empezando por Ansiedad.",
                    96, "APT", "Animacion", "Kelsey Mann", "Amy Poehler, Maya Hawke, Phyllis Smith",
                    LocalDate.of(2024, 6, 13), true, false, true),
            new DemoMovie("Deadpool & Wolverine",
                    "Deadpool recluta a una versión de Wolverine muy poco dispuesta para salvar su universo.",
                    128, "+18", "Accion", "Shawn Levy", "Ryan Reynolds, Hugh Jackman, Emma Corrin",
                    LocalDate.of(2024, 7, 25), true, false, true),
            new DemoMovie("Gladiador II",
                    "Años después de la muerte de Máximo, Lucio es obligado a luchar en el Coliseo contra los emperadores que gobiernan Roma.",
                    148, "+14", "Accion", "Ridley Scott", "Paul Mescal, Pedro Pascal, Denzel Washington",
                    LocalDate.of(2024, 11, 14), false, false, true),
            new DemoMovie("Robot Salvaje",
                    "Una robot náufraga en una isla deshabitada aprende a sobrevivir y termina criando a un ganso huérfano.",
                    102, "APT", "Animacion", "Chris Sanders", "Lupita Nyong'o, Pedro Pascal, Kit Connor",
                    LocalDate.of(2024, 10, 10), false, false, true),
            new DemoMovie("Moana 2",
                    "Moana responde a la llamada de sus ancestros y viaja a los lejanos mares de Oceanía.",
                    100, "APT", "Animacion", "David G. Derrick Jr.", "Auli'i Cravalho, Dwayne Johnson",
                    LocalDate.of(2024, 11, 28), false, false, true),
            new DemoMovie("Wicked",
                    "La historia jamás contada de las brujas de Oz, desde su encuentro en la universidad hasta su inesperada amistad.",
                    160, "APT", "Musical", "Jon M. Chu", "Cynthia Erivo, Ariana Grande, Jonathan Bailey",
                    LocalDate.of(2024, 11, 21), false, false, true),
            new DemoMovie("Zootopia 2",
                    "Judy Hopps y Nick Wilde vuelven a formar equipo para seguir la pista de un misterioso reptil que llega a la ciudad.",
                    108, "APT", "Animacion", "Jared Bush, Byron Howard", "Ginnifer Goodwin, Jason Bateman",
                    LocalDate.of(2025, 11, 27), false, false, true),
            new DemoMovie("Shrek 5",
                    "El ogro más famoso del cine regresa con Burro, Fiona y una nueva aventura en el reino de Muy Muy Lejano.",
                    95, "APT", "Animacion", "Walt Dohrn", "Mike Myers, Eddie Murphy, Cameron Diaz",
                    LocalDate.of(2027, 6, 30), false, true, false),
            new DemoMovie("The Batman: Parte II",
                    "Bruce Wayne continúa su segundo año como el vigilante de Ciudad Gótica.",
                    165, "+14", "Accion", "Matt Reeves", "Robert Pattinson",
                    LocalDate.of(2027, 10, 1), false, true, false));

    private static final List<DemoCinema> CINEMAS = List.of(
            new DemoCinema("Cinekt Miraflores", "Av. José Larco 345, Miraflores, Lima", "18.00", "22.00", "32.00"),
            new DemoCinema("Cinekt San Isidro", "Av. Javier Prado Este 1050, San Isidro, Lima", "17.00", "21.00", "31.00"),
            new DemoCinema("Cinekt Plaza Norte", "Av. Alfredo Mendiola 1400, Independencia, Lima", "15.00", "19.00", "29.00"));

    private static final String MAIN_SCREEN = "Sala 1";
    private static final String PREMIUM_SCREEN = "Sala Premium";

    private final MovieCommandService movieCommandService;
    private final MovieQueryService movieQueryService;
    private final CinemaCommandService cinemaCommandService;
    private final CinemaQueryService cinemaQueryService;
    private final ScreenCommandService screenCommandService;
    private final ScreenQueryService screenQueryService;
    private final FormatPriceCommandService formatPriceCommandService;
    private final SeatTypeSurchargeCommandService seatTypeSurchargeCommandService;
    private final ScreeningCommandService screeningCommandService;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public CatalogDemoDataEventHandler(MovieCommandService movieCommandService, MovieQueryService movieQueryService,
            CinemaCommandService cinemaCommandService, CinemaQueryService cinemaQueryService,
            ScreenCommandService screenCommandService, ScreenQueryService screenQueryService,
            FormatPriceCommandService formatPriceCommandService,
            SeatTypeSurchargeCommandService seatTypeSurchargeCommandService,
            ScreeningCommandService screeningCommandService, PlatformTransactionManager transactionManager,
            Clock clock) {
        this.movieCommandService = movieCommandService;
        this.movieQueryService = movieQueryService;
        this.cinemaCommandService = cinemaCommandService;
        this.cinemaQueryService = cinemaQueryService;
        this.screenCommandService = screenCommandService;
        this.screenQueryService = screenQueryService;
        this.formatPriceCommandService = formatPriceCommandService;
        this.seatTypeSurchargeCommandService = seatTypeSurchargeCommandService;
        this.screeningCommandService = screeningCommandService;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.clock = clock;
    }

    @EventListener
    public void on(ApplicationReadyEvent event) {
        if (cinemaQueryService.handle(new GetAllCinemasForAdministrationQuery(null)).isEmpty()) {
            LOGGER.info("No cinemas found: seeding the demo catalog");
            transactionTemplate.executeWithoutResult(status -> seedCatalogStructure());
        } else {
            LOGGER.info("Cinemas already exist: the demo catalog structure is not seeded again");
        }
        topUpDemoScreenings();
    }

    private void seedCatalogStructure() {
        seatTypeSurchargeCommandService.handle(new SetSeatTypeSurchargeCommand(SeatType.VIP, amount("10.00")));
        MOVIES.forEach(movie -> movieCommandService.handle(new CreateMovieCommand(movie.toDetails())));
        CINEMAS.forEach(this::seedCinema);
        LOGGER.info("Demo catalog seeded: {} movies and {} cinemas", MOVIES.size(), CINEMAS.size());
    }

    private void seedCinema(DemoCinema demoCinema) {
        var cinema = cinemaCommandService.handle(
                new CreateCinemaCommand(new CinemaDetails(demoCinema.name(), demoCinema.address(), null)));
        setPrice(cinema, ScreeningFormat.TWO_D, demoCinema.twoDPrice());
        setPrice(cinema, ScreeningFormat.THREE_D, demoCinema.threeDPrice());
        setPrice(cinema, ScreeningFormat.FOUR_DX, demoCinema.fourDxPrice());
        createScreen(cinema, MAIN_SCREEN, mainScreenLayout());
        createScreen(cinema, PREMIUM_SCREEN, premiumScreenLayout());
    }

    private void setPrice(Cinema cinema, ScreeningFormat format, String price) {
        formatPriceCommandService.handle(new SetFormatPriceCommand(cinema.getId(), format, amount(price)));
    }

    private void createScreen(Cinema cinema, String name, SeatLayout layout) {
        var screen = screenCommandService.handle(new CreateScreenCommand(cinema.getId(), new ScreenDetails(name)));
        screenCommandService.handle(new ReplaceScreenLayoutCommand(screen.getId(), layout));
    }

    private void topUpDemoScreenings() {
        var moviesByTitle = movieQueryService.handle(new GetAllMoviesForAdministrationQuery(true)).stream()
                .collect(Collectors.toMap(Movie::getTitle, Function.identity(), (first, second) -> first));
        var scheduledMovies = MOVIES.stream()
                .filter(DemoMovie::scheduled)
                .map(demoMovie -> moviesByTitle.get(demoMovie.title()))
                .filter(Objects::nonNull)
                .toList();
        var demoCinemaNames = CINEMAS.stream().map(DemoCinema::name).toList();
        var demoCinemas = cinemaQueryService.handle(new GetAllCinemasForAdministrationQuery(true)).stream()
                .filter(cinema -> demoCinemaNames.contains(cinema.getName()))
                .toList();
        if (scheduledMovies.isEmpty() || demoCinemas.isEmpty()) {
            LOGGER.info("No demo movies or cinemas available: no demo screenings scheduled");
            return;
        }

        var created = 0;
        var today = LocalDate.now(clock);
        for (var cinemaIndex = 0; cinemaIndex < demoCinemas.size(); cinemaIndex++) {
            var screens = screensOf(demoCinemas.get(cinemaIndex));
            for (var screenIndex = 0; screenIndex < screens.size(); screenIndex++) {
                var screen = screens.get(screenIndex);
                for (var day = 0; day < SCHEDULED_DAYS; day++) {
                    for (var slot = 0; slot < SLOTS.size(); slot++) {
                        var startTime = today.plusDays(day).atTime(SLOTS.get(slot)).atZone(clock.getZone()).toInstant();
                        if (!startTime.isAfter(clock.instant())) {
                            continue;
                        }
                        var movie = scheduledMovies.get(
                                (cinemaIndex * 3 + screenIndex * 5 + day + slot) % scheduledMovies.size());
                        if (tryToSchedule(movie, screen, startTime, formatFor(screen, slot))) {
                            created++;
                        }
                    }
                }
            }
        }
        LOGGER.info("Demo screenings for the next {} days checked: {} new screenings scheduled", SCHEDULED_DAYS,
                created);
    }

    private List<Screen> screensOf(Cinema cinema) {
        var screens = new ArrayList<>(
                screenQueryService.handle(new GetAllScreensByCinemaForAdministrationQuery(cinema.getId(), true)));
        screens.removeIf(screen -> !screen.getName().equals(MAIN_SCREEN) && !screen.getName().equals(PREMIUM_SCREEN));
        return screens;
    }

    private boolean tryToSchedule(Movie movie, Screen screen, Instant startTime, ScreeningFormat format) {
        try {
            screeningCommandService.handle(new CreateScreeningCommand(movie.getId(), screen.getId(), startTime, format));
            return true;
        } catch (ResourceConflictException | InvalidRequestException alreadyTakenOrNotSchedulable) {
            return false;
        }
    }

    private ScreeningFormat formatFor(Screen screen, int slot) {
        if (screen.getName().equals(PREMIUM_SCREEN)) {
            return ScreeningFormat.FOUR_DX;
        }
        return slot % 2 == 0 ? ScreeningFormat.TWO_D : ScreeningFormat.THREE_D;
    }

    private static SeatLayout mainScreenLayout() {
        var placements = new ArrayList<SeatPlacement>();
        for (var row = 1; row <= 10; row++) {
            for (var column = 1; column <= 15; column++) {
                if (column == 8) {
                    continue;
                }
                placements.add(new SeatPlacement(row, column, mainScreenSeatType(row, column)));
            }
        }
        return new SeatLayout(placements);
    }

    private static SeatType mainScreenSeatType(int row, int column) {
        if (row == 10) {
            return SeatType.VIP;
        }
        if (row == 1 && (column == 1 || column == 15)) {
            return SeatType.ACCESSIBLE;
        }
        return SeatType.REGULAR;
    }

    private static SeatLayout premiumScreenLayout() {
        var placements = new ArrayList<SeatPlacement>();
        for (var row = 1; row <= 6; row++) {
            for (var column = 1; column <= 10; column++) {
                placements.add(new SeatPlacement(row, column, SeatType.VIP));
            }
        }
        return new SeatLayout(placements);
    }

    private static PriceAmount amount(String value) {
        return new PriceAmount(new BigDecimal(value));
    }

    private record DemoMovie(String title, String synopsis, int durationMinutes, String rating, String genre,
            String director, String castMembers, LocalDate releaseDate, boolean featured, boolean upcoming,
            boolean scheduled) {

        MovieDetails toDetails() {
            return new MovieDetails(title, synopsis, durationMinutes, rating, genre, posterKey(), director,
                    castMembers, releaseDate, featured, upcoming);
        }

        private String posterKey() {
            return "demo/posters/" + Slug.from(title).value() + ".jpg";
        }
    }

    private record DemoCinema(String name, String address, String twoDPrice, String threeDPrice,
            String fourDxPrice) {
    }
}
