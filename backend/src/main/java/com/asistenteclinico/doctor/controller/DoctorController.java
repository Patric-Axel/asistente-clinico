package com.asistenteclinico.doctor.controller;

import com.asistenteclinico.doctor.dto.AdminDoctorListResponse;
import com.asistenteclinico.doctor.dto.CreateDoctorRequest;
import com.asistenteclinico.doctor.dto.DoctorResponse;
import com.asistenteclinico.doctor.dto.DoctorScheduleRequest;
import com.asistenteclinico.doctor.model.Doctor;
import com.asistenteclinico.doctor.model.DoctorSchedule;
import com.asistenteclinico.doctor.service.DoctorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @PostMapping("/admin/doctors")
    public ResponseEntity<DoctorResponse> registerDoctor(@Valid @RequestBody CreateDoctorRequest request) {
        Doctor doctor = new Doctor(request.firstName(), request.lastName(), request.specialty());
        List<DoctorSchedule> schedules = request.schedules().stream()
                .map(this::toSchedule)
                .toList();
        Doctor saved = doctorService.registerDoctor(doctor, schedules);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @GetMapping("/admin/doctors")
    public AdminDoctorListResponse listAdminDoctors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Boolean active) {
        List<Doctor> doctors = doctorService.findAllDoctors().stream()
                .filter(doctor -> active == null || doctor.isActive() == active)
                .toList();
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(size, 100));
        int from = (int) Math.min((long) safePage * safeSize, doctors.size());
        int to = Math.min(from + safeSize, doctors.size());
        int pages = (int) Math.ceil((double) doctors.size() / safeSize);
        return new AdminDoctorListResponse(
                doctors.subList(from, to).stream().map(this::toResponse).toList(),
                safePage,
                safeSize,
                doctors.size(),
                pages);
    }

    @GetMapping("/doctors")
    public DoctorsResponse listActiveDoctors() {
        return new DoctorsResponse(doctorService.findActiveDoctors().stream().map(this::toResponse).toList());
    }

    private DoctorSchedule toSchedule(DoctorScheduleRequest request) {
        return new DoctorSchedule(request.dayOfWeek(), request.startTime(), request.endTime());
    }

    private DoctorResponse toResponse(Doctor doctor) {
        List<DoctorResponse.ScheduleResponse> schedules = doctor.getSchedules().stream()
                .map(schedule -> new DoctorResponse.ScheduleResponse(
                        schedule.getId(),
                        schedule.getDayOfWeek(),
                        schedule.getStartTime(),
                        schedule.getEndTime(),
                        schedule.getConsultationDuration(),
                        schedule.getSlotInterval(),
                        schedule.isActive()))
                .toList();
        return new DoctorResponse(doctor.getId(), doctor.getFirstName(), doctor.getLastName(),
                doctor.getSpecialty(), doctor.isActive(), schedules, doctor.getCreatedAt());
    }

    public record DoctorsResponse(List<DoctorResponse> doctors) {
    }
}
