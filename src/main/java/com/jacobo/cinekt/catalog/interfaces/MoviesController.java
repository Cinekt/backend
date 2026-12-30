package com.jacobo.cinekt.catalog.interfaces;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jacobo.cinekt.catalog.domain.model.aggregates.Movie;
import com.jacobo.cinekt.catalog.domain.model.commands.DeactivateMovieCommand;
import com.jacobo.cinekt.catalog.domain.model.commands.ReactivateMovieCommand;
import com.jacobo.cinekt.catalog.domain.model.queries.GetAllMoviesQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetMovieBySlugQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetUpcomingMoviesQuery;
import com.jacobo.cinekt.catalog.domain.services.MovieCommandService;
import com.jacobo.cinekt.catalog.domain.services.MovieQueryService;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.MovieDetailsResource;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.MovieResource;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.CreateMovieCommandFromResourceAssembler;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.MovieResourceFromEntityAssembler;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.UpdateMovieCommandFromResourceAssembler;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceNotFoundException;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/api/v1/movies", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Movies", description = "Movie Catalog Endpoints")
public class MoviesController {

    private final MovieCommandService movieCommandService;
    private final MovieQueryService movieQueryService;

    public MoviesController(MovieCommandService movieCommandService, MovieQueryService movieQueryService) {
        this.movieCommandService = movieCommandService;
        this.movieQueryService = movieQueryService;
    }

    @GetMapping
    public ResponseEntity<List<MovieResource>> getNowShowingMovies(@RequestParam(required = false) Long cinemaId,
            @RequestParam(required = false) Boolean featured) {
        return ResponseEntity.ok(toResources(movieQueryService.handle(new GetAllMoviesQuery(cinemaId, featured))));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<MovieResource>> getUpcomingMovies() {
        return ResponseEntity.ok(toResources(movieQueryService.handle(new GetUpcomingMoviesQuery())));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<MovieResource> getMovieBySlug(@PathVariable String slug) {
        var movie = movieQueryService.handle(new GetMovieBySlugQuery(slug))
                .orElseThrow(() -> new ResourceNotFoundException("Movie " + slug + " was not found"));
        return ResponseEntity.ok(MovieResourceFromEntityAssembler.toResourceFromEntity(movie));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MovieResource> createMovie(@Valid @RequestBody MovieDetailsResource resource) {
        var command = CreateMovieCommandFromResourceAssembler.toCommandFromResource(resource);
        var movie = movieCommandService.handle(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(MovieResourceFromEntityAssembler.toResourceFromEntity(movie));
    }

    @PutMapping("/{movieId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MovieResource> updateMovie(@PathVariable Long movieId,
            @Valid @RequestBody MovieDetailsResource resource) {
        var command = UpdateMovieCommandFromResourceAssembler.toCommandFromResource(movieId, resource);
        var movie = movieCommandService.handle(command);
        return ResponseEntity.ok(MovieResourceFromEntityAssembler.toResourceFromEntity(movie));
    }

    @DeleteMapping("/{movieId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long movieId) {
        movieCommandService.handle(new DeactivateMovieCommand(movieId));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{movieId}/reactivation")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> reactivateMovie(@PathVariable Long movieId) {
        movieCommandService.handle(new ReactivateMovieCommand(movieId));
        return ResponseEntity.noContent().build();
    }

    private List<MovieResource> toResources(List<Movie> movies) {
        return movies.stream()
                .map(MovieResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
    }
}
