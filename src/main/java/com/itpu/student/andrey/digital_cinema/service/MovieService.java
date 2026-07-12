package com.itpu.student.andrey.digital_cinema.service;

import com.itpu.student.andrey.digital_cinema.dto.GetMovieDto;
import com.itpu.student.andrey.digital_cinema.dto.SaveMovieDto;
import com.itpu.student.andrey.digital_cinema.entity.Movie;
import com.itpu.student.andrey.digital_cinema.exception.MovieAlreadyExistsException;
import com.itpu.student.andrey.digital_cinema.exception.MovieNotFoundException;
import com.itpu.student.andrey.digital_cinema.mapper.MovieMapper;
import com.itpu.student.andrey.digital_cinema.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class MovieService {

    private final MovieRepository movieRepository;
    private final MovieMapper movieMapper;

    @Transactional
    public GetMovieDto createMovie(SaveMovieDto dto) {
        log.info("Attempting to create movie: {} ({})", dto.getTitle(), dto.getReleaseYear());

        movieRepository.findByTitleAndReleaseYear(dto.getTitle(), dto.getReleaseYear())
                .ifPresent(m -> {
                    throw new MovieAlreadyExistsException(String.format("Movie already exists with title '%s' and release year %d",
                            dto.getTitle(), dto.getReleaseYear()));
                });

        Movie movie = movieMapper.toEntity(dto);
        Movie savedMovie = movieRepository.save(movie);

        log.info("Movie created successfully with ID {}", savedMovie.getId());
        return movieMapper.toGetDto(savedMovie);
    }

    @Transactional(readOnly = true)
    public Page<GetMovieDto> getAllMovies(Pageable pageable) {
        return movieRepository.findAll(pageable).map(movieMapper::toGetDto);
    }

    @Transactional(readOnly = true)
    public GetMovieDto getMovieById(Long id) {
        log.info("Fetching movie with ID {}", id);
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with ID: " + id));
        return movieMapper.toGetDto(movie);
    }

    @Transactional
    public GetMovieDto updateMovie(Long id, SaveMovieDto dto) {
        log.info("Attempting to update movie with ID {}", id);

        Movie existingMovie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with ID: " + id));

        if (!existingMovie.getTitle().equals(dto.getTitle()) || !existingMovie.getReleaseYear().equals(dto.getReleaseYear())) {
            movieRepository.findByTitleAndReleaseYear(dto.getTitle(), dto.getReleaseYear())
                    .ifPresent(m -> {
                        if (!m.getId().equals(id)) {
                            throw new MovieAlreadyExistsException(String.format("Movie already exists with title '%s' and release year %d",
                                    dto.getTitle(), dto.getReleaseYear()));
                        }
                    });
        }

        movieMapper.updateEntity(existingMovie, dto);
        Movie updatedMovie = movieRepository.save(existingMovie);

        log.info("Movie with ID {} updated successfully", id);
        return movieMapper.toGetDto(updatedMovie);
    }

    @Transactional
    public void deleteMovie(Long id) {
        log.info("Attempting to delete movie with ID {}", id);
        if (!movieRepository.existsById(id)) {
            throw new MovieNotFoundException("Movie not found with ID: " + id);
        }
        movieRepository.deleteById(id);
        log.info("Movie with ID {} deleted successfully", id);
    }
}
