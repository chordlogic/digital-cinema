package com.itpu.student.andrey.digital_cinema.mapper;

import com.itpu.student.andrey.digital_cinema.dto.GetSessionDto;
import com.itpu.student.andrey.digital_cinema.dto.SaveSessionDto;
import com.itpu.student.andrey.digital_cinema.entity.Hall;
import com.itpu.student.andrey.digital_cinema.entity.Movie;
import com.itpu.student.andrey.digital_cinema.entity.Session;
import org.springframework.stereotype.Component;

@Component
public class SessionMapper {

    public Session toEntity(SaveSessionDto dto, Movie movie, Hall hall) {
        Session session = new Session();
        session.setMovie(movie);
        session.setHall(hall);
        session.setTitle(dto.getTitle());
        session.setSessionDate(dto.getSessionDate());
        session.setSessionTime(dto.getSessionTime());
        session.setLanguage(dto.getLanguage());
        session.setFormat(dto.getFormat());
        return session;
    }

    public GetSessionDto toGetDto(Session session) {
        if (session == null) return null;
        return GetSessionDto.builder()
                .id(session.getId())
                .movieId(session.getMovie() != null ? session.getMovie().getId() : null)
                .hallId(session.getHall() != null ? session.getHall().getId() : null)
                .title(session.getTitle())
                .sessionDate(session.getSessionDate())
                .sessionTime(session.getSessionTime())
                .language(session.getLanguage())
                .format(session.getFormat())
                .build();
    }

    public void updateEntity(Session session, SaveSessionDto dto, Movie movie, Hall hall) {
        session.setMovie(movie);
        session.setHall(hall);
        session.setTitle(dto.getTitle());
        session.setSessionDate(dto.getSessionDate());
        session.setSessionTime(dto.getSessionTime());
        session.setLanguage(dto.getLanguage());
        session.setFormat(dto.getFormat());
    }
}
