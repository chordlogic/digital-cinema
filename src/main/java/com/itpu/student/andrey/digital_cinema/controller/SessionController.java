package com.itpu.student.andrey.digital_cinema.controller;

import com.itpu.student.andrey.digital_cinema.dto.GetSessionDto;
import com.itpu.student.andrey.digital_cinema.dto.SaveSessionDto;
import com.itpu.student.andrey.digital_cinema.service.SessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;

    @PostMapping
    public ResponseEntity<GetSessionDto> createSession(@Valid @RequestBody SaveSessionDto saveDto) {
        GetSessionDto result = sessionService.createSession(saveDto);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<GetSessionDto>> getAllSessions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("sessionDate").ascending().and(Sort.by("sessionTime").ascending()));
        Page<GetSessionDto> result = sessionService.getAllSessions(pageRequest);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetSessionDto> getSessionById(@PathVariable Long id) {
        GetSessionDto result = sessionService.getSessionById(id);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<GetSessionDto> updateSession(@PathVariable Long id, @Valid @RequestBody SaveSessionDto updateDto) {
        GetSessionDto result = sessionService.updateSession(id, updateDto);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSession(@PathVariable Long id) {
        sessionService.deleteSession(id);
        return ResponseEntity.noContent().build();
    }
}
