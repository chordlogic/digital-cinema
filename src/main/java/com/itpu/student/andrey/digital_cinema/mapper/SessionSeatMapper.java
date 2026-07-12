package com.itpu.student.andrey.digital_cinema.mapper;

import com.itpu.student.andrey.digital_cinema.dto.GetSessionSeatDto;
import com.itpu.student.andrey.digital_cinema.dto.SaveSessionSeatDto;
import com.itpu.student.andrey.digital_cinema.entity.SessionSeat;
import org.springframework.stereotype.Component;

@Component
public class SessionSeatMapper {

    public GetSessionSeatDto toGetDto(SessionSeat sessionSeat) {
        if (sessionSeat == null) return null;
        return GetSessionSeatDto.builder()
                .id(sessionSeat.getId())
                .sessionId(sessionSeat.getSession() != null ? sessionSeat.getSession().getId() : null)
                .seatId(sessionSeat.getSeat() != null ? sessionSeat.getSeat().getId() : null)
                .status(sessionSeat.getStatus())
                .customerName(sessionSeat.getCustomerName())
                .customerContact(sessionSeat.getCustomerContact())
                .build();
    }

    public void updateEntity(SessionSeat sessionSeat, SaveSessionSeatDto dto) {
        sessionSeat.setStatus(dto.getStatus());
        sessionSeat.setCustomerName(dto.getCustomerName());
        sessionSeat.setCustomerContact(dto.getCustomerContact());
    }
}
