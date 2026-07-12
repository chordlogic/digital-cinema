package com.itpu.student.andrey.digital_cinema.dto;

import com.itpu.student.andrey.digital_cinema.entity.AgeRating;
import com.itpu.student.andrey.digital_cinema.entity.Genre;
import lombok.*;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GetMovieDto {
    private Long id;
    private String title;
    private Integer duration;
    private AgeRating ageRating;
    private Float rating;
    private String posterUrl;
    private String description;
    private Set<Genre> genres;
    private Integer releaseYear;
}
