package com.itpu.student.andrey.digital_cinema.dto;

import com.itpu.student.andrey.digital_cinema.entity.SeatStatus;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GetSeatDto {
    private Long id;
    private Long hallId;
    private Long priceCategoryId;
    private Integer rowNumber;
    private Integer seatNumber;
    private SeatStatus status;
    private String comment;
    private Boolean isAvailable;
}
