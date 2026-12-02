package com.asistenteclinico.paciente.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;

@RequiredArgsConstructor
@Service
public class PatientService {

    private final Clock clock;

    public LocalDateTime today() {
        return LocalDateTime.now(clock);
    }
}
