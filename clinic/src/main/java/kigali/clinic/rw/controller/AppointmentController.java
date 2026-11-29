package kigali.clinic.rw.controller;

import java.time.LocalDate;
import java.util.*;


import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import kigali.clinic.rw.domain.*;
import kigali.clinic.rw.service.AppointmentService;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping("/save")
    public ResponseEntity<?> save(@RequestBody Appointment appointment) {
        String message = appointmentService.saveAppointment(appointment);
        if (message.equals("Doctor is already booked on that date")) {
            return new ResponseEntity<>(message, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(message, HttpStatus.CREATED);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Appointment>> all() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> byId(@PathVariable UUID id) {
        Optional<Appointment> appointment = appointmentService.getAppointmentById(id);
        if (appointment.isEmpty()) {
            return new ResponseEntity<>("Appointment not found", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(appointment.get());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        return ResponseEntity.ok(appointmentService.deleteAppointment(id));
    }

    @GetMapping("/by-status")
    public ResponseEntity<List<Appointment>> byStatus(@RequestParam AppointmentStatus status) {
        return ResponseEntity.ok(appointmentService.getByStatus(status));
    }

    @GetMapping("/between")
    public ResponseEntity<List<Appointment>> between(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(appointmentService.getBetween(start, end));
    }

    @GetMapping("/stats/by-status")
    public ResponseEntity<List<Object[]>> statusCount() {
        return ResponseEntity.ok(appointmentService.getStatusCount());
    }

    @PatchMapping("/cancel-day")
    public ResponseEntity<?> cancelDay(
            @RequestParam UUID doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(appointmentService.cancelDay(doctorId, date));
    }

    @GetMapping("/page")
    public ResponseEntity<Page<Appointment>> page(@RequestParam int page,
                                                   @RequestParam int size,
                                                   @RequestParam String sort) {
        String[] parts = sort.split(",", -1);
        if (page < 0 || size < 1 || parts.length != 2 || parts[0].isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use a valid page, size and property,direction sort.");
        }
        Sort.Direction direction = Sort.Direction.fromOptionalString(parts[1].trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sort direction must be asc or desc."));
        PageRequest pageable = PageRequest.of(page, size, Sort.by(direction, parts[0].trim()));
        return ResponseEntity.ok(appointmentService.getPage(pageable));
    }

    @DeleteMapping("/cancelled-before")
    public ResponseEntity<?> deleteCancelledBefore(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(appointmentService.deleteCancelledBefore(date));
    }
}
