package com.itpu.student.andrey.digital_cinema.controller;

import com.itpu.student.andrey.digital_cinema.dto.GetMovieDto;
import com.itpu.student.andrey.digital_cinema.dto.SaveMovieDto;
import com.itpu.student.andrey.digital_cinema.service.MovieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    @PostMapping
    public ResponseEntity<GetMovieDto> createMovie(@Valid @RequestBody SaveMovieDto saveDto) {
        GetMovieDto result = movieService.createMovie(saveDto);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<GetMovieDto>> getAllMovies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("title").ascending());
        Page<GetMovieDto> result = movieService.getAllMovies(pageRequest);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetMovieDto> getMovieById(@PathVariable Long id) {
        GetMovieDto result = movieService.getMovieById(id);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<GetMovieDto> updateMovie(@PathVariable Long id, @Valid @RequestBody SaveMovieDto updateDto) {
        GetMovieDto result = movieService.updateMovie(id, updateDto);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }
}
