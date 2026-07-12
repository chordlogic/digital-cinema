package com.itpu.student.andrey.digital_cinema.repository;

import com.itpu.student.andrey.digital_cinema.entity.SessionSeat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SessionSeatRepository extends JpaRepository<SessionSeat, Long> {
    Page<SessionSeat> findAllBySessionId(Long sessionId, Pageable pageable);
}
