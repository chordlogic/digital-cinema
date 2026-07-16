package com.itpu.student.andrey.digital_cinema.controller;

import com.itpu.student.andrey.digital_cinema.dto.GetSeatDto;
import com.itpu.student.andrey.digital_cinema.dto.SaveSeatDto;
import com.itpu.student.andrey.digital_cinema.service.SeatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/places")
@RequiredArgsConstructor
public class SeatController {

    private final SeatService seatService;

    @PostMapping
    public ResponseEntity<GetSeatDto> createPlace(@Valid @RequestBody SaveSeatDto saveDto) {
        GetSeatDto result = seatService.createPlace(saveDto);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<GetSeatDto>> getAllPlaces(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("rowNumber").ascending().and(Sort.by("seatNumber").ascending()));
        Page<GetSeatDto> result = seatService.getAllPlaces(pageRequest);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/hall/{hallId}")
    public ResponseEntity<List<GetSeatDto>> getPlacesByHallId(@PathVariable Long hallId) {
        List<GetSeatDto> result = seatService.getPlacesByHallId(hallId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetSeatDto> getPlaceById(@PathVariable Long id) {
        GetSeatDto result = seatService.getPlaceById(id);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<GetSeatDto> updatePlace(@PathVariable Long id, @Valid @RequestBody SaveSeatDto updateDto) {
        GetSeatDto result = seatService.updatePlace(id, updateDto);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlace(@PathVariable Long id) {
        seatService.deletePlace(id);
        return ResponseEntity.noContent().build();
    }
}
