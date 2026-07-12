package com.itpu.student.andrey.digital_cinema.dto;

import com.itpu.student.andrey.digital_cinema.entity.MovieFormat;
import com.itpu.student.andrey.digital_cinema.entity.MovieLanguage;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GetSessionDto {
    private Long id;
    private Long movieId;
    private Long hallId;
    private String title;
    private LocalDate sessionDate;
    private LocalTime sessionTime;
    private MovieLanguage language;
    private MovieFormat format;
}
