package kigali.clinic.rw.controller;

import java.util.*;

import org.springframework.http.*;

import org.springframework.web.bind.annotation.*;

import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.service.AppointmentService;
import kigali.clinic.rw.service.*;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    private final DoctorService doctorService;

    private final AppointmentService appointmentService;

    public PatientController(PatientService patientService, DoctorService doctorService,
                            AppointmentService appointmentService) {
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
    }

    @PostMapping("/save")
    public ResponseEntity<?> save(@RequestBody Patient patient) {
        return new ResponseEntity<>(patientService.savePatient(patient), HttpStatus.CREATED);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Patient>> all() {
        return ResponseEntity.ok(patientService.getAllPatients());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> byId(@PathVariable UUID id) {
        Optional<Patient> p = patientService.getPatientById(id);
        if (p.isEmpty()) {
            return new ResponseEntity<>("Patient not found", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(p.get());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Patient p) {
        return ResponseEntity.ok(patientService.updatePatient(id, p));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        return ResponseEntity.ok(patientService.deletePatient(id));
    }

    @GetMapping("/by-last-name")
    public ResponseEntity<List<Patient>> byLastName(@RequestParam String lastName) {
        return ResponseEntity.ok(patientService.getByLastName(lastName));
    }

    @GetMapping("/frequent")
    public ResponseEntity<List<Patient>> frequent(@RequestParam long min) {
        return ResponseEntity.ok(patientService.getFrequent(min));
    }

    @GetMapping("/of-doctor/{doctorId}")
    public ResponseEntity<?> ofDoctor(@PathVariable UUID doctorId) {
        if (doctorService.getDoctorById(doctorId).isEmpty()) {
            return new ResponseEntity<>("The doctor with that id does not exist", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(appointmentService.getPatientsOf(doctorId));
    }
}