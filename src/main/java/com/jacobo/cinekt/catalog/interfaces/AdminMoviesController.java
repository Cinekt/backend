package com.jacobo.cinekt.catalog.interfaces;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jacobo.cinekt.catalog.domain.model.queries.GetAllMoviesForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.model.queries.GetMovieByIdForAdministrationQuery;
import com.jacobo.cinekt.catalog.domain.services.MovieQueryService;
import com.jacobo.cinekt.catalog.interfaces.rest.resources.MovieAdministrationResource;
import com.jacobo.cinekt.catalog.interfaces.rest.transform.MovieAdministrationResourceFromEntityAssembler;
import com.jacobo.cinekt.shared.domain.model.exceptions.ResourceNotFoundException;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(value = "/api/v1/admin/movies", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Movies Administration", description = "Movie Catalog Administration Endpoints")
public class AdminMoviesController {

    private final MovieQueryService movieQueryService;

    public AdminMoviesController(MovieQueryService movieQueryService) {
        this.movieQueryService = movieQueryService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<MovieAdministrationResource>> getAllMovies(
            @RequestParam(required = false) Boolean active) {
        var movies = movieQueryService.handle(new GetAllMoviesForAdministrationQuery(active));
        return ResponseEntity.ok(movies.stream()
                .map(MovieAdministrationResourceFromEntityAssembler::toResourceFromEntity)
                .toList());
    }

    @GetMapping("/{movieId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MovieAdministrationResource> getMovieById(@PathVariable Long movieId) {
        var movie = movieQueryService.handle(new GetMovieByIdForAdministrationQuery(movieId))
                .orElseThrow(() -> new ResourceNotFoundException("Movie " + movieId + " was not found"));
        return ResponseEntity.ok(MovieAdministrationResourceFromEntityAssembler.toResourceFromEntity(movie));
    }
}
