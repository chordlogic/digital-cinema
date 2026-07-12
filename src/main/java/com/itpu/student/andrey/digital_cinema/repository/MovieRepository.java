package com.itpu.student.andrey.digital_cinema.repository;

import com.itpu.student.andrey.digital_cinema.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    Optional<Movie> findByTitleAndReleaseYear(String title, Integer releaseYear);
}
