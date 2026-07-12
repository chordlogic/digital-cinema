package com.itpu.student.andrey.digital_cinema.dto;

import com.itpu.student.andrey.digital_cinema.entity.AgeRating;
import com.itpu.student.andrey.digital_cinema.entity.Genre;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaveMovieDto {

    @NotBlank(message = "Title is required")
    @Size(max = 500, message = "Title cannot exceed 500 characters")
    private String title;

    @NotNull(message = "Duration is required")
    @Positive(message = "Duration must be positive")
    private Integer duration;

    private AgeRating ageRating;

    @Min(value = 0, message = "Rating must be at least 0")
    @Max(value = 10, message = "Rating cannot exceed 10")
    private Float rating;

    @Size(max = 1000, message = "Poster URL cannot exceed 1000 characters")
    private String posterUrl;

    private String description;

    @NotEmpty(message = "Genres cannot be empty")
    private Set<Genre> genres;

    @NotNull(message = "Release year is required")
    @Min(value = 1888, message = "Release year must be at least 1888")
    private Integer releaseYear;
}
