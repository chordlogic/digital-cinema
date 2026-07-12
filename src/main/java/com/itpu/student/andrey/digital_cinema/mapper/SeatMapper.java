package com.itpu.student.andrey.digital_cinema.mapper;

import com.itpu.student.andrey.digital_cinema.dto.GetSeatDto;
import com.itpu.student.andrey.digital_cinema.dto.SaveSeatDto;
import com.itpu.student.andrey.digital_cinema.entity.Hall;
import com.itpu.student.andrey.digital_cinema.entity.PriceCategory;
import com.itpu.student.andrey.digital_cinema.entity.Seat;
import com.itpu.student.andrey.digital_cinema.entity.SeatStatus;
import org.springframework.stereotype.Component;

@Component
public class SeatMapper {

    public Seat toEntity(SaveSeatDto dto, Hall hall, PriceCategory priceCategory) {
        Seat seat = new Seat();
        seat.setHall(hall);
        seat.setPriceCategory(priceCategory);
        seat.setRowNumber(dto.getRowNumber());
        seat.setSeatNumber(dto.getSeatNumber());
        seat.setStatus(dto.getStatus());
        seat.setComment(dto.getComment());
        return seat;
    }

    public GetSeatDto toGetDto(Seat seat) {
        if (seat == null) return null;
        return GetSeatDto.builder()
                .id(seat.getId())
                .hallId(seat.getHall() != null ? seat.getHall().getId() : null)
                .priceCategoryId(seat.getPriceCategory() != null ? seat.getPriceCategory().getId() : null)
                .rowNumber(seat.getRowNumber())
                .seatNumber(seat.getSeatNumber())
                .status(seat.getStatus())
                .comment(seat.getComment())
                .isAvailable(seat.getStatus() == SeatStatus.ACTIVE)
                .build();
    }

    public void updateEntity(Seat seat, SaveSeatDto dto, Hall hall, PriceCategory priceCategory) {
        seat.setHall(hall);
        seat.setPriceCategory(priceCategory);
        seat.setRowNumber(dto.getRowNumber());
        seat.setSeatNumber(dto.getSeatNumber());
        seat.setStatus(dto.getStatus());
        seat.setComment(dto.getComment());
    }
}
