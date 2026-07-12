package com.itpu.student.andrey.digital_cinema.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GetSessionSeatDto {
    private Long id;
    private Long sessionId;
    private Long seatId;
    private String status;
    private String customerName;
    private String customerContact;
}
