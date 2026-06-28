package com.itpu.student.andrey.digital_cinema.config;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.itpu.student.andrey.digital_cinema.repository")
@EntityScan(basePackages = "com.itpu.student.andrey.digital_cinema.entity")
public class DatabaseConfig {
}
