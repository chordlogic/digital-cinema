package com.itpu.student.andrey.digital_cinema.dto;

import com.itpu.student.andrey.digital_cinema.entity.MovieFormat;
import com.itpu.student.andrey.digital_cinema.entity.MovieLanguage;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaveSessionDto {

    @NotNull(message = "Movie ID is required")
    private Long movieId;

    @NotNull(message = "Hall ID is required")
    private Long hallId;

    @NotBlank(message = "Title is required")
    private String title;

    @NotNull(message = "Session date is required")
    @FutureOrPresent(message = "Session date must be in the present or future")
    private LocalDate sessionDate;

    @NotNull(message = "Session time is required")
    private LocalTime sessionTime;

    @NotNull(message = "Language is required")
    private MovieLanguage language;

    @NotNull(message = "Format is required")
    private MovieFormat format;
}
