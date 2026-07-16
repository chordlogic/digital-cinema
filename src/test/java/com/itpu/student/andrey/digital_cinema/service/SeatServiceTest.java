package com.itpu.student.andrey.digital_cinema.service;

import com.itpu.student.andrey.digital_cinema.dto.GetSeatDto;
import com.itpu.student.andrey.digital_cinema.dto.SaveSeatDto;
import com.itpu.student.andrey.digital_cinema.entity.Hall;
import com.itpu.student.andrey.digital_cinema.entity.PriceCategory;
import com.itpu.student.andrey.digital_cinema.entity.Seat;
import com.itpu.student.andrey.digital_cinema.entity.SeatStatus;
import com.itpu.student.andrey.digital_cinema.exception.HallNotFoundException;
import com.itpu.student.andrey.digital_cinema.exception.PriceCategoryNotFoundException;
import com.itpu.student.andrey.digital_cinema.exception.SeatAlreadyExistsException;
import com.itpu.student.andrey.digital_cinema.exception.SeatNotFoundException;
import com.itpu.student.andrey.digital_cinema.mapper.SeatMapper;
import com.itpu.student.andrey.digital_cinema.repository.HallRepository;
import com.itpu.student.andrey.digital_cinema.repository.PriceCategoryRepository;
import com.itpu.student.andrey.digital_cinema.repository.SeatRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SeatServiceTest {

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private HallRepository hallRepository;

    @Mock
    private PriceCategoryRepository priceCategoryRepository;

    @Mock
    private SeatMapper seatMapper;

    @InjectMocks
    private SeatService seatService;

    @Test
    public void createPlace_success() {
        SaveSeatDto saveDto = sampleSaveSeatDto();
        Hall hall = new Hall();
        PriceCategory priceCategory = new PriceCategory();
        Seat seat = new Seat();
        seat.setId(1L);
        GetSeatDto getDto = sampleGetSeatDto(1L, saveDto);

        when(seatRepository.findByHallIdAndRowNumberAndSeatNumber(saveDto.getHallId(), saveDto.getRowNumber(), saveDto.getSeatNumber()))
                .thenReturn(Optional.empty());
        when(hallRepository.findById(saveDto.getHallId())).thenReturn(Optional.of(hall));
        when(priceCategoryRepository.findById(saveDto.getPriceCategoryId())).thenReturn(Optional.of(priceCategory));
        when(seatMapper.toEntity(saveDto, hall, priceCategory)).thenReturn(seat);
        when(seatRepository.save(seat)).thenReturn(seat);
        when(seatMapper.toGetDto(seat)).thenReturn(getDto);

        GetSeatDto result = seatService.createPlace(saveDto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(seatRepository).save(seat);
    }

    @Test
    public void createPlace_alreadyExists() {
        SaveSeatDto saveDto = sampleSaveSeatDto();
        Seat existingSeat = new Seat();

        when(seatRepository.findByHallIdAndRowNumberAndSeatNumber(saveDto.getHallId(), saveDto.getRowNumber(), saveDto.getSeatNumber()))
                .thenReturn(Optional.of(existingSeat));

        assertThrows(SeatAlreadyExistsException.class, () -> seatService.createPlace(saveDto));
        verify(seatRepository, never()).save(any());
    }

    @Test
    public void createPlace_hallNotFound() {
        SaveSeatDto saveDto = sampleSaveSeatDto();

        when(seatRepository.findByHallIdAndRowNumberAndSeatNumber(saveDto.getHallId(), saveDto.getRowNumber(), saveDto.getSeatNumber()))
                .thenReturn(Optional.empty());
        when(hallRepository.findById(saveDto.getHallId())).thenReturn(Optional.empty());

        assertThrows(HallNotFoundException.class, () -> seatService.createPlace(saveDto));
    }

    @Test
    public void createPlace_priceCategoryNotFound() {
        SaveSeatDto saveDto = sampleSaveSeatDto();
        Hall hall = new Hall();

        when(seatRepository.findByHallIdAndRowNumberAndSeatNumber(saveDto.getHallId(), saveDto.getRowNumber(), saveDto.getSeatNumber()))
                .thenReturn(Optional.empty());
        when(hallRepository.findById(saveDto.getHallId())).thenReturn(Optional.of(hall));
        when(priceCategoryRepository.findById(saveDto.getPriceCategoryId())).thenReturn(Optional.empty());

        assertThrows(PriceCategoryNotFoundException.class, () -> seatService.createPlace(saveDto));
    }

    @Test
    public void getPlaceById_success() {
        Seat seat = new Seat();
        seat.setId(1L);
        GetSeatDto getDto = new GetSeatDto();
        getDto.setId(1L);

        when(seatRepository.findById(1L)).thenReturn(Optional.of(seat));
        when(seatMapper.toGetDto(seat)).thenReturn(getDto);

        GetSeatDto result = seatService.getPlaceById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    public void getPlaceById_notFound() {
        when(seatRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SeatNotFoundException.class, () -> seatService.getPlaceById(1L));
    }

    @Test
    public void updatePlace_success() {
        SaveSeatDto saveDto = sampleSaveSeatDto();
        Hall hall = new Hall();
        hall.setId(1L);
        PriceCategory priceCategory = new PriceCategory();
        priceCategory.setId(1L);

        Seat seat = new Seat();
        seat.setId(1L);
        seat.setHall(hall);
        seat.setPriceCategory(priceCategory);
        seat.setRowNumber(1);
        seat.setSeatNumber(1);

        GetSeatDto getDto = sampleGetSeatDto(1L, saveDto);

        when(seatRepository.findById(1L)).thenReturn(Optional.of(seat));
        when(seatRepository.save(seat)).thenReturn(seat);
        when(seatMapper.toGetDto(seat)).thenReturn(getDto);

        GetSeatDto result = seatService.updatePlace(1L, saveDto);

        assertNotNull(result);
        verify(seatMapper).updateEntity(seat, saveDto, hall, priceCategory);
        verify(seatRepository).save(seat);
    }

    @Test
    public void updatePlace_alreadyExists() {
        SaveSeatDto saveDto = sampleSaveSeatDto();
        Hall hall = new Hall();
        hall.setId(1L);
        PriceCategory priceCategory = new PriceCategory();

        Seat seat = new Seat();
        seat.setId(1L);
        seat.setHall(hall);
        seat.setPriceCategory(priceCategory);
        seat.setRowNumber(1);
        seat.setSeatNumber(1);

        Seat conflictingSeat = new Seat();
        conflictingSeat.setId(2L);

        when(seatRepository.findById(1L)).thenReturn(Optional.of(seat));
        when(seatRepository.findByHallIdAndRowNumberAndSeatNumber(saveDto.getHallId(), saveDto.getRowNumber(), saveDto.getSeatNumber()))
                .thenReturn(Optional.of(conflictingSeat));

        assertThrows(SeatAlreadyExistsException.class, () -> seatService.updatePlace(1L, saveDto));
    }

    @Test
    public void deletePlace_success() {
        when(seatRepository.existsById(1L)).thenReturn(true);
        seatService.deletePlace(1L);
        verify(seatRepository).deleteById(1L);
    }

    @Test
    public void deletePlace_notFound() {
        when(seatRepository.existsById(1L)).thenReturn(false);
        assertThrows(SeatNotFoundException.class, () -> seatService.deletePlace(1L));
    }

    @Test
    public void getPlacesByHallId_successWithGaps() {
        Hall hall = new Hall();
        hall.setId(1L);

        Seat seat1 = new Seat();
        seat1.setId(1L);
        seat1.setRowNumber(1);
        seat1.setSeatNumber(1);

        Seat seat2 = new Seat();
        seat2.setId(2L);
        seat2.setRowNumber(1);
        seat2.setSeatNumber(3);

        Seat seat3 = new Seat();
        seat3.setId(3L);
        seat3.setRowNumber(2);
        seat3.setSeatNumber(1);

        List<Seat> seats = List.of(seat1, seat2, seat3);

        GetSeatDto getSeatDto1 = GetSeatDto.builder().id(1L).rowNumber(1).seatNumber(1).build();
        GetSeatDto getSeatDto2 = GetSeatDto.builder().id(2L).rowNumber(1).seatNumber(3).build();
        GetSeatDto getSeatDto3 = GetSeatDto.builder().id(3L).rowNumber(2).seatNumber(1).build();

        when(hallRepository.existsById(1L)).thenReturn(true);
        when(seatRepository.findAllByHallId(1L)).thenReturn(seats);
        when(seatMapper.toGetDto(seat1)).thenReturn(getSeatDto1);
        when(seatMapper.toGetDto(seat2)).thenReturn(getSeatDto2);
        when(seatMapper.toGetDto(seat3)).thenReturn(getSeatDto3);

        List<GetSeatDto> result = seatService.getPlacesByHallId(1L);

        assertNotNull(result);
        assertEquals(4, result.size());
        assertNotNull(result.get(0));
        assertNull(result.get(1));
        assertNotNull(result.get(2));
        assertNotNull(result.get(3));
    }

    private SaveSeatDto sampleSaveSeatDto() {
        return SaveSeatDto.builder()
                .hallId(1L)
                .priceCategoryId(1L)
                .rowNumber(1)
                .seatNumber(2)
                .status(SeatStatus.ACTIVE)
                .comment("Front row")
                .build();
    }

    private GetSeatDto sampleGetSeatDto(Long id, SaveSeatDto saveDto) {
        return GetSeatDto.builder()
                .id(id)
                .hallId(saveDto.getHallId())
                .priceCategoryId(saveDto.getPriceCategoryId())
                .rowNumber(saveDto.getRowNumber())
                .seatNumber(saveDto.getSeatNumber())
                .status(saveDto.getStatus())
                .comment(saveDto.getComment())
                .isAvailable(true)
                .build();
    }
}
