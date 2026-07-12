package com.itpu.student.andrey.digital_cinema.dto;

import com.itpu.student.andrey.digital_cinema.entity.SeatStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaveSeatDto {

    @NotNull(message = "Hall ID is required")
    private Long hallId;

    @NotNull(message = "Price category ID is required")
    private Long priceCategoryId;

    @NotNull(message = "Row number is required")
    @Min(value = 1, message = "Row number must be at least 1")
    private Integer rowNumber;

    @NotNull(message = "Seat number is required")
    @Min(value = 1, message = "Seat number must be at least 1")
    private Integer seatNumber;

    @NotNull(message = "Status is required")
    private SeatStatus status;

    private String comment;
}
