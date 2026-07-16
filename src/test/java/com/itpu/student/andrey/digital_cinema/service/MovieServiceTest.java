package com.itpu.student.andrey.digital_cinema.service;

import com.itpu.student.andrey.digital_cinema.dto.GetMovieDto;
import com.itpu.student.andrey.digital_cinema.dto.SaveMovieDto;
import com.itpu.student.andrey.digital_cinema.entity.AgeRating;
import com.itpu.student.andrey.digital_cinema.entity.Movie;
import com.itpu.student.andrey.digital_cinema.exception.MovieAlreadyExistsException;
import com.itpu.student.andrey.digital_cinema.exception.MovieNotFoundException;
import com.itpu.student.andrey.digital_cinema.mapper.MovieMapper;
import com.itpu.student.andrey.digital_cinema.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private MovieMapper movieMapper;

    @InjectMocks
    private MovieService movieService;

    @Test
    public void createMovie_shouldCreateAndReturnMappedMovie() {
        SaveMovieDto saveDto = sampleSaveMovieDto();
        Movie movie = new Movie();
        movie.setId(1L);
        movie.setTitle(saveDto.getTitle());
        movie.setReleaseYear(saveDto.getReleaseYear());
        GetMovieDto getDto = sampleGetMovieDto(1L, saveDto);

        when(movieRepository.findByTitleAndReleaseYear(saveDto.getTitle(), saveDto.getReleaseYear()))
                .thenReturn(Optional.empty());
        when(movieMapper.toEntity(saveDto)).thenReturn(movie);
        when(movieRepository.save(movie)).thenReturn(movie);
        when(movieMapper.toGetDto(movie)).thenReturn(getDto);

        GetMovieDto result = movieService.createMovie(saveDto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(saveDto.getTitle(), result.getTitle());
        verify(movieRepository).save(movie);
    }

    @Test
    public void createMovie_shouldThrowWhenMovieAlreadyExists() {
        SaveMovieDto saveDto = sampleSaveMovieDto();
        Movie existingMovie = new Movie();

        when(movieRepository.findByTitleAndReleaseYear(saveDto.getTitle(), saveDto.getReleaseYear()))
                .thenReturn(Optional.of(existingMovie));

        assertThrows(MovieAlreadyExistsException.class, () -> movieService.createMovie(saveDto));
        verify(movieRepository, never()).save(any());
    }

    @Test
    public void getAllMovies_shouldReturnPaginatedMovies() {
        Pageable pageable = PageRequest.of(0, 10);
        Movie movie = new Movie();
        Page<Movie> moviePage = new PageImpl<>(List.of(movie));
        GetMovieDto getDto = new GetMovieDto();

        when(movieRepository.findAll(pageable)).thenReturn(moviePage);
        when(movieMapper.toGetDto(movie)).thenReturn(getDto);

        Page<GetMovieDto> result = movieService.getAllMovies(pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    public void getMovieById_withExistingMovie() {
        Movie movie = new Movie();
        movie.setId(1L);
        GetMovieDto getDto = new GetMovieDto();
        getDto.setId(1L);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(movieMapper.toGetDto(movie)).thenReturn(getDto);

        GetMovieDto result = movieService.getMovieById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    public void getMovieById_withMovieNotFoundException() {
        when(movieRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(1L));
    }

    @Test
    public void updateMovie_whenNoConflict() {
        SaveMovieDto saveDto = sampleSaveMovieDto();
        Movie movie = new Movie();
        movie.setId(1L);
        movie.setTitle("Old Title");
        movie.setReleaseYear(2020);
        GetMovieDto getDto = sampleGetMovieDto(1L, saveDto);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(movieRepository.findByTitleAndReleaseYear(saveDto.getTitle(), saveDto.getReleaseYear()))
                .thenReturn(Optional.empty());
        when(movieRepository.save(movie)).thenReturn(movie);
        when(movieMapper.toGetDto(movie)).thenReturn(getDto);

        GetMovieDto result = movieService.updateMovie(1L, saveDto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(movieMapper).updateEntity(movie, saveDto);
        verify(movieRepository).save(movie);
    }

    @Test
    public void updateMovie_whenMovieAlreadyExistsWithSameTitleAndYear() {
        SaveMovieDto saveDto = sampleSaveMovieDto();
        Movie movie = new Movie();
        movie.setId(1L);
        movie.setTitle("Old Title");
        movie.setReleaseYear(2020);

        Movie conflictingMovie = new Movie();
        conflictingMovie.setId(2L);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(movieRepository.findByTitleAndReleaseYear(saveDto.getTitle(), saveDto.getReleaseYear()))
                .thenReturn(Optional.of(conflictingMovie));

        assertThrows(MovieAlreadyExistsException.class, () -> movieService.updateMovie(1L, saveDto));
        verify(movieRepository, never()).save(any());
    }

    @Test
    public void deleteMovie_whenExistsAndIsSuccess() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        movieService.deleteMovie(1L);
        verify(movieRepository).deleteById(1L);
    }

    @Test
    public void deleteMovie_whenDoesNotExist() {
        when(movieRepository.existsById(1L)).thenReturn(false);
        assertThrows(MovieNotFoundException.class, () -> movieService.deleteMovie(1L));
        verify(movieRepository, never()).deleteById(any());
    }

    private SaveMovieDto sampleSaveMovieDto() {
        return SaveMovieDto.builder()
                .title("Inception")
                .duration(148)
                .ageRating(AgeRating.PG_13)
                .rating(8.8f)
                .posterUrl("http://inception.com/poster.jpg")
                .description("A mind-bending thriller")
                .genres(Set.of())
                .releaseYear(2010)
                .build();
    }

    private GetMovieDto sampleGetMovieDto(Long id, SaveMovieDto saveDto) {
        return GetMovieDto.builder()
                .id(id)
                .title(saveDto.getTitle())
                .duration(saveDto.getDuration())
                .ageRating(saveDto.getAgeRating())
                .rating(saveDto.getRating())
                .posterUrl(saveDto.getPosterUrl())
                .description(saveDto.getDescription())
                .genres(saveDto.getGenres())
                .releaseYear(saveDto.getReleaseYear())
                .build();
    }
}
