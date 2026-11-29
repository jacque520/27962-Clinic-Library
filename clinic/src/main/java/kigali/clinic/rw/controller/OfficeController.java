package kigali.clinic.rw.controller;

import java.util.*;


import org.springframework.http.*;
import org.springframework.dao.DataIntegrityViolationException;

import org.springframework.web.bind.annotation.*;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.service.*;

@RestController
@RequestMapping("/api/offices")
public class OfficeController {

    private final OfficeService officeService;

    private final AppointmentService appointmentService;

    public OfficeController(OfficeService officeService, AppointmentService appointmentService) {
        this.officeService = officeService;
        this.appointmentService = appointmentService;
    }

    @PostMapping("/save")
    public ResponseEntity<?> save(@RequestBody Office office) {
        return new ResponseEntity<>(officeService.saveOffice(office), HttpStatus.CREATED);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Office>> all() {
        return ResponseEntity.ok(officeService.getAllOffices());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> byId(@PathVariable UUID id) {
        Optional<Office> o = officeService.getOfficeById(id);
        if (o.isEmpty()) {
            return new ResponseEntity<>("Office not found", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(o.get());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Office o) {
        return ResponseEntity.ok(officeService.updateOffice(id, o));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        try {
            return ResponseEntity.ok(officeService.deleteOffice(id));
        } catch (DataIntegrityViolationException exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @DeleteMapping("/number/{officeNumber}")
    public ResponseEntity<Void> deleteByNumber(@PathVariable int officeNumber) {
        try {
            boolean deleted = officeService.deleteByOfficeNumber(officeNumber);
            HttpStatus status = deleted ? HttpStatus.NO_CONTENT : HttpStatus.NOT_FOUND;
            return ResponseEntity.status(status).build();
        } catch (DataIntegrityViolationException exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @GetMapping("/busiest")
    public ResponseEntity<?> busiest() {
        return appointmentService.getBusiestOffice()
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.ok("No appointments yet"));
    }
}
