package com.itpu.student.andrey.digital_cinema.service;

import com.itpu.student.andrey.digital_cinema.dto.GetSessionSeatDto;
import com.itpu.student.andrey.digital_cinema.dto.SaveSessionSeatDto;
import com.itpu.student.andrey.digital_cinema.entity.SessionSeat;
import com.itpu.student.andrey.digital_cinema.exception.SessionSeatNotFoundException;
import com.itpu.student.andrey.digital_cinema.mapper.SessionSeatMapper;
import com.itpu.student.andrey.digital_cinema.repository.SessionSeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SessionSeatService {

    private final SessionSeatRepository sessionSeatRepository;
    private final SessionSeatMapper sessionSeatMapper;

    @Transactional
    public GetSessionSeatDto updateSessionSeat(Long id, SaveSessionSeatDto dto) {
        log.info("Attempting to update session seat with ID {}", id);

        SessionSeat sessionSeat = sessionSeatRepository.findById(id)
                .orElseThrow(() -> new SessionSeatNotFoundException("Session seat not found with ID: " + id));

        if ("BOOKED".equalsIgnoreCase(dto.getStatus())) {
            if (dto.getCustomerName() == null || dto.getCustomerName().trim().isEmpty()) {
                throw new IllegalArgumentException("Customer name is required for booking a seat");
            }
            if (dto.getCustomerContact() == null || dto.getCustomerContact().trim().isEmpty()) {
                throw new IllegalArgumentException("Customer contact is required for booking a seat");
            }
        }

        sessionSeatMapper.updateEntity(sessionSeat, dto);
        SessionSeat updatedSeat = sessionSeatRepository.save(sessionSeat);

        log.info("Session seat with ID {} updated successfully", id);
        return sessionSeatMapper.toGetDto(updatedSeat);
    }

    @Transactional(readOnly = true)
    public GetSessionSeatDto getSessionSeatById(Long id) {
        log.info("Fetching session seat with ID {}", id);
        SessionSeat sessionSeat = sessionSeatRepository.findById(id)
                .orElseThrow(() -> new SessionSeatNotFoundException("Session seat not found with ID: " + id));
        return sessionSeatMapper.toGetDto(sessionSeat);
    }

    @Transactional(readOnly = true)
    public Page<GetSessionSeatDto> getAllSessionSeats(Pageable pageable, Long sessionId) {
        if (sessionId != null) {
            return sessionSeatRepository.findAllBySessionId(sessionId, pageable).map(sessionSeatMapper::toGetDto);
        }
        return sessionSeatRepository.findAll(pageable).map(sessionSeatMapper::toGetDto);
    }
}
