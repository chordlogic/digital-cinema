package com.itpu.student.andrey.digital_cinema.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaveSessionSeatDto {

    @NotBlank(message = "Status is required")
    private String status;

    private String customerName;

    private String customerContact;
}
