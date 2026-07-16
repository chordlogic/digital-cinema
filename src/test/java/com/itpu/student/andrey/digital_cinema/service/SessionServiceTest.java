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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SessionServiceTest {

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private HallRepository hallRepository;

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private SessionSeatRepository sessionSeatRepository;

    @Mock
    private SessionMapper sessionMapper;

    @InjectMocks
    private SessionService sessionService;

    @Test
    public void createSession_success() {
        SaveSessionDto saveDto = sampleSaveSessionDto();
        Movie movie = new Movie();
        movie.setId(1L);
        movie.setDuration(120);

        Hall hall = new Hall();
        hall.setId(1L);

        Session session = new Session();
        session.setId(1L);

        Seat seat = new Seat();
        seat.setId(10L);

        GetSessionDto getDto = sampleGetSessionDto(1L, saveDto);

        when(movieRepository.findById(saveDto.getMovieId())).thenReturn(Optional.of(movie));
        when(hallRepository.findById(saveDto.getHallId())).thenReturn(Optional.of(hall));
        when(sessionRepository.findAllByHallIdAndSessionDate(saveDto.getHallId(), saveDto.getSessionDate()))
                .thenReturn(List.of());
        when(sessionMapper.toEntity(saveDto, movie, hall)).thenReturn(session);
        when(sessionRepository.save(session)).thenReturn(session);
        when(seatRepository.findAllByHallId(saveDto.getHallId())).thenReturn(List.of(seat));
        when(sessionMapper.toGetDto(session)).thenReturn(getDto);

        GetSessionDto result = sessionService.createSession(saveDto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(sessionRepository).save(session);
        verify(sessionSeatRepository).save(any(SessionSeat.class));
    }

    @Test
    public void createSession_movieNotFound() {
        SaveSessionDto saveDto = sampleSaveSessionDto();
        when(movieRepository.findById(saveDto.getMovieId())).thenReturn(Optional.empty());
        assertThrows(MovieNotFoundException.class, () -> sessionService.createSession(saveDto));
    }

    @Test
    public void createSession_hallNotFound() {
        SaveSessionDto saveDto = sampleSaveSessionDto();
        Movie movie = new Movie();

        when(movieRepository.findById(saveDto.getMovieId())).thenReturn(Optional.of(movie));
        when(hallRepository.findById(saveDto.getHallId())).thenReturn(Optional.empty());

        assertThrows(HallNotFoundException.class, () -> sessionService.createSession(saveDto));
    }

    @Test
    public void createSession_overlap() {
        SaveSessionDto saveDto = sampleSaveSessionDto();
        Movie movie = new Movie();
        movie.setId(1L);
        movie.setDuration(120);

        Hall hall = new Hall();
        hall.setId(1L);

        Movie existingMovie = new Movie();
        existingMovie.setDuration(120);

        Session existingSession = new Session();
        existingSession.setId(100L);
        existingSession.setMovie(existingMovie);
        existingSession.setSessionTime(saveDto.getSessionTime().minusMinutes(30));

        when(movieRepository.findById(saveDto.getMovieId())).thenReturn(Optional.of(movie));
        when(hallRepository.findById(saveDto.getHallId())).thenReturn(Optional.of(hall));
        when(sessionRepository.findAllByHallIdAndSessionDate(saveDto.getHallId(), saveDto.getSessionDate()))
                .thenReturn(List.of(existingSession));

        assertThrows(OverlappingSessionException.class, () -> sessionService.createSession(saveDto));
    }

    @Test
    public void getSessionById_success() {
        Session session = new Session();
        session.setId(1L);
        GetSessionDto getDto = new GetSessionDto();
        getDto.setId(1L);

        when(sessionRepository.findById(1L)).thenReturn(Optional.of(session));
        when(sessionMapper.toGetDto(session)).thenReturn(getDto);

        GetSessionDto result = sessionService.getSessionById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    public void getSessionById_notFound() {
        when(sessionRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SessionNotFoundException.class, () -> sessionService.getSessionById(1L));
    }

    @Test
    public void updateSession_success() {
        SaveSessionDto saveDto = sampleSaveSessionDto();
        Movie movie = new Movie();
        movie.setId(1L);
        movie.setDuration(120);

        Hall hall = new Hall();
        hall.setId(1L);

        Session existingSession = new Session();
        existingSession.setId(1L);
        existingSession.setHall(hall);

        GetSessionDto getDto = sampleGetSessionDto(1L, saveDto);

        when(sessionRepository.findById(1L)).thenReturn(Optional.of(existingSession));
        when(movieRepository.findById(saveDto.getMovieId())).thenReturn(Optional.of(movie));
        when(hallRepository.findById(saveDto.getHallId())).thenReturn(Optional.of(hall));
        when(sessionRepository.findAllByHallIdAndSessionDate(saveDto.getHallId(), saveDto.getSessionDate()))
                .thenReturn(List.of());
        when(sessionRepository.save(existingSession)).thenReturn(existingSession);
        when(sessionMapper.toGetDto(existingSession)).thenReturn(getDto);

        GetSessionDto result = sessionService.updateSession(1L, saveDto);

        assertNotNull(result);
        verify(sessionMapper).updateEntity(existingSession, saveDto, movie, hall);
        verify(sessionRepository).save(existingSession);
    }

    @Test
    public void deleteSession_success() {
        when(sessionRepository.existsById(1L)).thenReturn(true);
        sessionService.deleteSession(1L);
        verify(sessionRepository).deleteById(1L);
    }

    @Test
    public void deleteSession_notFound() {
        when(sessionRepository.existsById(1L)).thenReturn(false);
        assertThrows(SessionNotFoundException.class, () -> sessionService.deleteSession(1L));
    }

    private SaveSessionDto sampleSaveSessionDto() {
        return SaveSessionDto.builder()
                .movieId(1L)
                .hallId(1L)
                .title("Evening Session")
                .sessionDate(LocalDate.now().plusDays(1))
                .sessionTime(LocalTime.of(19, 0))
                .language(MovieLanguage.ENGLISH)
                .format(MovieFormat._2D)
                .build();
    }

    private GetSessionDto sampleGetSessionDto(Long id, SaveSessionDto saveDto) {
        return GetSessionDto.builder()
                .id(id)
                .movieId(saveDto.getMovieId())
                .hallId(saveDto.getHallId())
                .title(saveDto.getTitle())
                .sessionDate(saveDto.getSessionDate())
                .sessionTime(saveDto.getSessionTime())
                .language(saveDto.getLanguage())
                .format(saveDto.getFormat())
                .build();
    }
}
