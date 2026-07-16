package com.itpu.student.andrey.digital_cinema.controller;

import com.itpu.student.andrey.digital_cinema.dto.GetSessionSeatDto;
import com.itpu.student.andrey.digital_cinema.dto.SaveSessionSeatDto;
import com.itpu.student.andrey.digital_cinema.service.SessionSeatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/session-seats")
@RequiredArgsConstructor
public class SessionSeatController {

    private final SessionSeatService sessionSeatService;

    @PutMapping("/{id}")
    public ResponseEntity<GetSessionSeatDto> updateSessionSeat(@PathVariable Long id, @Valid @RequestBody SaveSessionSeatDto updateDto) {
        GetSessionSeatDto result = sessionSeatService.updateSessionSeat(id, updateDto);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<GetSessionSeatDto>> getSessionSeatsBySessionId(@PathVariable Long sessionId) {
        List<GetSessionSeatDto> result = sessionSeatService.getSessionSeatsBySessionId(sessionId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetSessionSeatDto> getSessionSeatById(@PathVariable Long id) {
        GetSessionSeatDto result = sessionSeatService.getSessionSeatById(id);
        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<Page<GetSessionSeatDto>> getAllSessionSeats(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long sessionId) {
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<GetSessionSeatDto> result = sessionSeatService.getAllSessionSeats(pageRequest, sessionId);
        return ResponseEntity.ok(result);
    }
}
