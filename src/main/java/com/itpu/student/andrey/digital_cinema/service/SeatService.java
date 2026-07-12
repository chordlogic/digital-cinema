package com.itpu.student.andrey.digital_cinema.service;

import com.itpu.student.andrey.digital_cinema.dto.GetSeatDto;
import com.itpu.student.andrey.digital_cinema.dto.SaveSeatDto;
import com.itpu.student.andrey.digital_cinema.entity.Hall;
import com.itpu.student.andrey.digital_cinema.entity.PriceCategory;
import com.itpu.student.andrey.digital_cinema.entity.Seat;
import com.itpu.student.andrey.digital_cinema.exception.HallNotFoundException;
import com.itpu.student.andrey.digital_cinema.exception.PriceCategoryNotFoundException;
import com.itpu.student.andrey.digital_cinema.exception.SeatAlreadyExistsException;
import com.itpu.student.andrey.digital_cinema.exception.SeatNotFoundException;
import com.itpu.student.andrey.digital_cinema.mapper.SeatMapper;
import com.itpu.student.andrey.digital_cinema.repository.HallRepository;
import com.itpu.student.andrey.digital_cinema.repository.PriceCategoryRepository;
import com.itpu.student.andrey.digital_cinema.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SeatService {

    private final SeatRepository seatRepository;
    private final HallRepository hallRepository;
    private final PriceCategoryRepository priceCategoryRepository;
    private final SeatMapper seatMapper;

    @Transactional
    public GetSeatDto createPlace(SaveSeatDto dto) {
        log.info("Attempting to create a new seat in hall {} at row {} seat {}", dto.getHallId(), dto.getRowNumber(), dto.getSeatNumber());

        seatRepository.findByHallIdAndRowNumberAndSeatNumber(dto.getHallId(), dto.getRowNumber(), dto.getSeatNumber())
                .ifPresent(s -> {
                    throw new SeatAlreadyExistsException(String.format("Seat already exists in hall %d at row %d number %d",
                            dto.getHallId(), dto.getRowNumber(), dto.getSeatNumber()));
                });

        Hall hall = hallRepository.findById(dto.getHallId())
                .orElseThrow(() -> new HallNotFoundException("Hall not found with ID: " + dto.getHallId()));

        PriceCategory priceCategory = priceCategoryRepository.findById(dto.getPriceCategoryId())
                .orElseThrow(() -> new PriceCategoryNotFoundException("Price category not found with ID: " + dto.getPriceCategoryId()));

        Seat seat = seatMapper.toEntity(dto, hall, priceCategory);
        Seat savedSeat = seatRepository.save(seat);

        log.info("Seat created successfully with ID {}", savedSeat.getId());
        return seatMapper.toGetDto(savedSeat);
    }

    @Transactional(readOnly = true)
    public Page<GetSeatDto> getAllPlaces(Pageable pageable) {
        return seatRepository.findAll(pageable).map(seatMapper::toGetDto);
    }

    @Transactional(readOnly = true)
    public GetSeatDto getPlaceById(Long id) {
        log.info("Fetching seat with ID {}", id);
        Seat seat = seatRepository.findById(id)
                .orElseThrow(() -> new SeatNotFoundException("Seat not found with ID: " + id));
        return seatMapper.toGetDto(seat);
    }

    @Transactional
    public GetSeatDto updatePlace(Long id, SaveSeatDto dto) {
        log.info("Attempting to update seat with ID {}", id);

        Seat existingSeat = seatRepository.findById(id)
                .orElseThrow(() -> new SeatNotFoundException("Seat not found with ID: " + id));

        if (!existingSeat.getHall().getId().equals(dto.getHallId()) ||
                !existingSeat.getRowNumber().equals(dto.getRowNumber()) ||
                !existingSeat.getSeatNumber().equals(dto.getSeatNumber())) {

            seatRepository.findByHallIdAndRowNumberAndSeatNumber(dto.getHallId(), dto.getRowNumber(), dto.getSeatNumber())
                    .ifPresent(s -> {
                        if (!s.getId().equals(id)) {
                            throw new SeatAlreadyExistsException(String.format("Seat already exists in hall %d at row %d number %d",
                                    dto.getHallId(), dto.getRowNumber(), dto.getSeatNumber()));
                        }
                    });
        }

        Hall hall = existingSeat.getHall().getId().equals(dto.getHallId()) ? existingSeat.getHall() :
                hallRepository.findById(dto.getHallId())
                        .orElseThrow(() -> new HallNotFoundException("Hall not found with ID: " + dto.getHallId()));

        PriceCategory priceCategory = existingSeat.getPriceCategory().getId().equals(dto.getPriceCategoryId()) ? existingSeat.getPriceCategory() :
                priceCategoryRepository.findById(dto.getPriceCategoryId())
                        .orElseThrow(() -> new PriceCategoryNotFoundException("Price category not found with ID: " + dto.getPriceCategoryId()));

        seatMapper.updateEntity(existingSeat, dto, hall, priceCategory);
        Seat updatedSeat = seatRepository.save(existingSeat);

        log.info("Seat with ID {} updated successfully", id);
        return seatMapper.toGetDto(updatedSeat);
    }

    @Transactional
    public void deletePlace(Long id) {
        log.info("Attempting to delete seat with ID {}", id);
        if (!seatRepository.existsById(id)) {
            throw new SeatNotFoundException("Seat not found with ID: " + id);
        }
        seatRepository.deleteById(id);
        log.info("Seat with ID {} deleted successfully", id);
    }
}
