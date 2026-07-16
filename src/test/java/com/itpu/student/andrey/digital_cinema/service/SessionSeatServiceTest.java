package com.itpu.student.andrey.digital_cinema.service;

import com.itpu.student.andrey.digital_cinema.dto.GetSessionSeatDto;
import com.itpu.student.andrey.digital_cinema.dto.SaveSessionSeatDto;
import com.itpu.student.andrey.digital_cinema.entity.Seat;
import com.itpu.student.andrey.digital_cinema.entity.SessionSeat;
import com.itpu.student.andrey.digital_cinema.exception.SessionSeatNotFoundException;
import com.itpu.student.andrey.digital_cinema.mapper.SessionSeatMapper;
import com.itpu.student.andrey.digital_cinema.repository.SessionSeatRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SessionSeatServiceTest {

    @Mock
    private SessionSeatRepository sessionSeatRepository;

    @Mock
    private SessionSeatMapper sessionSeatMapper;

    @InjectMocks
    private SessionSeatService sessionSeatService;

    @Test
    public void updateSessionSeat_successToAvailable() {
        SaveSessionSeatDto saveDto = SaveSessionSeatDto.builder()
                .status("AVAILABLE")
                .build();
        SessionSeat sessionSeat = new SessionSeat();
        sessionSeat.setId(1L);
        GetSessionSeatDto getDto = GetSessionSeatDto.builder().id(1L).status("AVAILABLE").build();

        when(sessionSeatRepository.findById(1L)).thenReturn(Optional.of(sessionSeat));
        when(sessionSeatRepository.save(sessionSeat)).thenReturn(sessionSeat);
        when(sessionSeatMapper.toGetDto(sessionSeat)).thenReturn(getDto);

        GetSessionSeatDto result = sessionSeatService.updateSessionSeat(1L, saveDto);

        assertNotNull(result);
        assertEquals("AVAILABLE", result.getStatus());
        verify(sessionSeatMapper).updateEntity(sessionSeat, saveDto);
        verify(sessionSeatRepository).save(sessionSeat);
    }

    @Test
    public void updateSessionSeat_successToBooked() {
        SaveSessionSeatDto saveDto = SaveSessionSeatDto.builder()
                .status("BOOKED")
                .customerName("Alice")
                .customerContact("+12345")
                .build();
        SessionSeat sessionSeat = new SessionSeat();
        sessionSeat.setId(1L);
        GetSessionSeatDto getDto = GetSessionSeatDto.builder()
                .id(1L)
                .status("BOOKED")
                .customerName("Alice")
                .customerContact("+12345")
                .build();

        when(sessionSeatRepository.findById(1L)).thenReturn(Optional.of(sessionSeat));
        when(sessionSeatRepository.save(sessionSeat)).thenReturn(sessionSeat);
        when(sessionSeatMapper.toGetDto(sessionSeat)).thenReturn(getDto);

        GetSessionSeatDto result = sessionSeatService.updateSessionSeat(1L, saveDto);

        assertNotNull(result);
        assertEquals("BOOKED", result.getStatus());
        assertEquals("Alice", result.getCustomerName());
    }

    @Test
    public void updateSessionSeat_missingCustomerNameWhenBooked() {
        SaveSessionSeatDto saveDto = SaveSessionSeatDto.builder()
                .status("BOOKED")
                .customerContact("+12345")
                .build();
        SessionSeat sessionSeat = new SessionSeat();

        when(sessionSeatRepository.findById(1L)).thenReturn(Optional.of(sessionSeat));

        assertThrows(IllegalArgumentException.class, () -> sessionSeatService.updateSessionSeat(1L, saveDto));
        verify(sessionSeatRepository, never()).save(any());
    }

    @Test
    public void updateSessionSeat_missingCustomerContactWhenBooked() {
        SaveSessionSeatDto saveDto = SaveSessionSeatDto.builder()
                .status("BOOKED")
                .customerName("Alice")
                .build();
        SessionSeat sessionSeat = new SessionSeat();

        when(sessionSeatRepository.findById(1L)).thenReturn(Optional.of(sessionSeat));

        assertThrows(IllegalArgumentException.class, () -> sessionSeatService.updateSessionSeat(1L, saveDto));
        verify(sessionSeatRepository, never()).save(any());
    }

    @Test
    public void updateSessionSeat_notFound() {
        SaveSessionSeatDto saveDto = SaveSessionSeatDto.builder().status("AVAILABLE").build();
        when(sessionSeatRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SessionSeatNotFoundException.class, () -> sessionSeatService.updateSessionSeat(1L, saveDto));
    }

    @Test
    public void getSessionSeatById_success() {
        SessionSeat sessionSeat = new SessionSeat();
        sessionSeat.setId(1L);
        GetSessionSeatDto getDto = GetSessionSeatDto.builder().id(1L).build();

        when(sessionSeatRepository.findById(1L)).thenReturn(Optional.of(sessionSeat));
        when(sessionSeatMapper.toGetDto(sessionSeat)).thenReturn(getDto);

        GetSessionSeatDto result = sessionSeatService.getSessionSeatById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    public void getSessionSeatById_notFound() {
        when(sessionSeatRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SessionSeatNotFoundException.class, () -> sessionSeatService.getSessionSeatById(1L));
    }

    @Test
    public void getAllSessionSeats_all() {
        Pageable pageable = PageRequest.of(0, 10);
        SessionSeat ss = new SessionSeat();
        Page<SessionSeat> page = new PageImpl<>(List.of(ss));
        GetSessionSeatDto getDto = new GetSessionSeatDto();

        when(sessionSeatRepository.findAll(pageable)).thenReturn(page);
        when(sessionSeatMapper.toGetDto(ss)).thenReturn(getDto);

        Page<GetSessionSeatDto> result = sessionSeatService.getAllSessionSeats(pageable, null);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    public void getAllSessionSeats_filteredBySessionId() {
        Pageable pageable = PageRequest.of(0, 10);
        SessionSeat ss = new SessionSeat();
        Page<SessionSeat> page = new PageImpl<>(List.of(ss));
        GetSessionSeatDto getDto = new GetSessionSeatDto();

        when(sessionSeatRepository.findAllBySessionId(1L, pageable)).thenReturn(page);
        when(sessionSeatMapper.toGetDto(ss)).thenReturn(getDto);

        Page<GetSessionSeatDto> result = sessionSeatService.getAllSessionSeats(pageable, 1L);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    public void getSessionSeatsBySessionId_successWithGaps() {
        Seat seat1 = new Seat();
        seat1.setRowNumber(1);
        seat1.setSeatNumber(1);

        SessionSeat ss1 = new SessionSeat();
        ss1.setId(1L);
        ss1.setSeat(seat1);

        Seat seat2 = new Seat();
        seat2.setRowNumber(1);
        seat2.setSeatNumber(3);

        SessionSeat ss2 = new SessionSeat();
        ss2.setId(2L);
        ss2.setSeat(seat2);

        List<SessionSeat> list = List.of(ss1, ss2);

        GetSessionSeatDto d1 = GetSessionSeatDto.builder().id(1L).status("AVAILABLE").build();
        GetSessionSeatDto d2 = GetSessionSeatDto.builder().id(2L).status("AVAILABLE").build();

        when(sessionSeatRepository.findAllBySessionIdOrderBySeatRowNumberAscSeatSeatNumberAsc(1L)).thenReturn(list);
        when(sessionSeatMapper.toGetDto(ss1)).thenReturn(d1);
        when(sessionSeatMapper.toGetDto(ss2)).thenReturn(d2);

        List<GetSessionSeatDto> result = sessionSeatService.getSessionSeatsBySessionId(1L);

        assertNotNull(result);
        assertEquals(3, result.size());
        assertNotNull(result.get(0));
        assertNull(result.get(1));
        assertNotNull(result.get(2));
    }
}
