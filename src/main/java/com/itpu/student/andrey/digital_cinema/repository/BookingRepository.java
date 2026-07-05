package com.itpu.student.andrey.digital_cinema.repository;

import com.itpu.student.andrey.digital_cinema.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
}
