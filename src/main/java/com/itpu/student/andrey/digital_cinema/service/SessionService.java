package com.itpu.student.andrey.digital_cinema.service;

import com.itpu.student.andrey.digital_cinema.dto.GetSessionDto;
import com.itpu.student.andrey.digital_cinema.dto.SaveSessionDto;
import com.itpu.student.andrey.digital_cinema.entity.*;
import com.itpu.student.andrey.digital_cinema.exception.HallNotFoundException;
import com.itpu.student.andrey.digital_cinema.exception.MovieNotFoundException;
import com.itpu.student.andrey.digital_cinema.exception.OverlappingSessionException;
import com.itpu.student.andrey.digital_cinema.exception.SessionNotFoundException;
import com.itpu.student.andrey.digital_cinema.mapper.SessionMapper;
import com.itpu.student.andrey.digital_cinema.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SessionService {

    private final SessionRepository sessionRepository;
    private final MovieRepository movieRepository;
    private final HallRepository hallRepository;
    private final SeatRepository seatRepository;
    private final SessionSeatRepository sessionSeatRepository;
    private final SessionMapper sessionMapper;

    @Transactional
    public GetSessionDto createSession(SaveSessionDto dto) {
        log.info("Attempting to create session '{}' in hall {} on date {}", dto.getTitle(), dto.getHallId(), dto.getSessionDate());

        Movie movie = movieRepository.findById(dto.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with ID: " + dto.getMovieId()));

        Hall hall = hallRepository.findById(dto.getHallId())
                .orElseThrow(() -> new HallNotFoundException("Hall not found with ID: " + dto.getHallId()));

        checkOverlappingSessions(dto.getHallId(), dto.getSessionDate(), dto.getSessionTime(), movie.getDuration(), null);

        Session session = sessionMapper.toEntity(dto, movie, hall);
        Session savedSession = sessionRepository.save(session);

        List<Seat> seats = seatRepository.findAllByHallId(dto.getHallId());
        for (Seat seat : seats) {
            SessionSeat sessionSeat = new SessionSeat();
            sessionSeat.setSession(savedSession);
            sessionSeat.setSeat(seat);
            sessionSeat.setStatus("AVAILABLE");
            sessionSeatRepository.save(sessionSeat);
        }

        log.info("Session created successfully with ID {}. Initialized {} session seats.", savedSession.getId(), seats.size());
        return sessionMapper.toGetDto(savedSession);
    }

    @Transactional(readOnly = true)
    public Page<GetSessionDto> getAllSessions(Pageable pageable) {
        return sessionRepository.findAll(pageable).map(sessionMapper::toGetDto);
    }

    @Transactional(readOnly = true)
    public GetSessionDto getSessionById(Long id) {
        log.info("Fetching session with ID {}", id);
        Session session = sessionRepository.findById(id)
                .orElseThrow(() -> new SessionNotFoundException("Session not found with ID: " + id));
        return sessionMapper.toGetDto(session);
    }

    @Transactional
    public GetSessionDto updateSession(Long id, SaveSessionDto dto) {
        log.info("Attempting to update session with ID {}", id);

        Session existingSession = sessionRepository.findById(id)
                .orElseThrow(() -> new SessionNotFoundException("Session not found with ID: " + id));

        Movie movie = movieRepository.findById(dto.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with ID: " + dto.getMovieId()));

        Hall hall = hallRepository.findById(dto.getHallId())
                .orElseThrow(() -> new HallNotFoundException("Hall not found with ID: " + dto.getHallId()));

        checkOverlappingSessions(dto.getHallId(), dto.getSessionDate(), dto.getSessionTime(), movie.getDuration(), id);

        boolean hallChanged = !existingSession.getHall().getId().equals(dto.getHallId());

        sessionMapper.updateEntity(existingSession, dto, movie, hall);
        Session updatedSession = sessionRepository.save(existingSession);

        if (hallChanged) {
            sessionSeatRepository.deleteAll(existingSession.getSessionSeats());
            List<Seat> newSeats = seatRepository.findAllByHallId(dto.getHallId());
            for (Seat seat : newSeats) {
                SessionSeat sessionSeat = new SessionSeat();
                sessionSeat.setSession(updatedSession);
                sessionSeat.setSeat(seat);
                sessionSeat.setStatus("AVAILABLE");
                sessionSeatRepository.save(sessionSeat);
            }
            log.info("Session hall changed. Re-initialized {} session seats.", newSeats.size());
        }

        log.info("Session with ID {} updated successfully", id);
        return sessionMapper.toGetDto(updatedSession);
    }

    @Transactional
    public void deleteSession(Long id) {
        log.info("Attempting to delete session with ID {}", id);
        if (!sessionRepository.existsById(id)) {
            throw new SessionNotFoundException("Session not found with ID: " + id);
        }
        sessionRepository.deleteById(id);
        log.info("Session with ID {} deleted successfully", id);
    }

    private void checkOverlappingSessions(Long hallId, java.time.LocalDate date, LocalTime startTime, Integer durationMinutes, Long excludeSessionId) {
        int duration = durationMinutes != null ? durationMinutes : 120;
        LocalTime endTime = startTime.plusMinutes(duration);

        List<Session> existingSessions = sessionRepository.findAllByHallIdAndSessionDate(hallId, date);
        for (Session s : existingSessions) {
            if (excludeSessionId != null && s.getId().equals(excludeSessionId)) {
                continue;
            }
            LocalTime sStart = s.getSessionTime();
            int sDur = s.getMovie().getDuration() != null ? s.getMovie().getDuration() : 120;
            LocalTime sEnd = sStart.plusMinutes(sDur);

            if (startTime.isBefore(sEnd) && sStart.isBefore(endTime)) {
                throw new OverlappingSessionException(String.format("Session overlaps with existing session '%s' (%s - %s) in the same hall",
                        s.getTitle(), sStart, sEnd));
            }
        }
    }
}
