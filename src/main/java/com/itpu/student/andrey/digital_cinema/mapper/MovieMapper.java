package com.itpu.student.andrey.digital_cinema.mapper;

import com.itpu.student.andrey.digital_cinema.dto.GetMovieDto;
import com.itpu.student.andrey.digital_cinema.dto.SaveMovieDto;
import com.itpu.student.andrey.digital_cinema.entity.Movie;
import org.springframework.stereotype.Component;
import java.util.HashSet;

@Component
public class MovieMapper {

    public Movie toEntity(SaveMovieDto dto) {
        Movie movie = new Movie();
        movie.setTitle(dto.getTitle());
        movie.setDuration(dto.getDuration());
        movie.setAgeRating(dto.getAgeRating());
        movie.setRating(dto.getRating());
        movie.setPosterUrl(dto.getPosterUrl());
        movie.setDescription(dto.getDescription());
        movie.setGenres(dto.getGenres() != null ? new HashSet<>(dto.getGenres()) : null);
        movie.setReleaseYear(dto.getReleaseYear());
        return movie;
    }

    public GetMovieDto toGetDto(Movie movie) {
        if (movie == null) return null;
        return GetMovieDto.builder()
                .id(movie.getId())
                .title(movie.getTitle())
                .duration(movie.getDuration())
                .ageRating(movie.getAgeRating())
                .rating(movie.getRating())
                .posterUrl(movie.getPosterUrl())
                .description(movie.getDescription())
                .genres(movie.getGenres() != null ? new HashSet<>(movie.getGenres()) : null)
                .releaseYear(movie.getReleaseYear())
                .build();
    }

    public void updateEntity(Movie movie, SaveMovieDto dto) {
        movie.setTitle(dto.getTitle());
        movie.setDuration(dto.getDuration());
        movie.setAgeRating(dto.getAgeRating());
        movie.setRating(dto.getRating());
        movie.setPosterUrl(dto.getPosterUrl());
        movie.setDescription(dto.getDescription());
        movie.setGenres(dto.getGenres() != null ? new HashSet<>(dto.getGenres()) : null);
        movie.setReleaseYear(dto.getReleaseYear());
    }
}
