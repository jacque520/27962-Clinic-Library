package kigali.clinic.rw.service;

import java.util.*;


import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.repository.PatientRepository;

@Service
public class PatientService {

    private final PatientRepository patientRepo;

    public PatientService(PatientRepository patientRepo) {
        this.patientRepo = patientRepo;
    }

    public String savePatient(Patient patient) {
        patientRepo.save(patient);
        return "saved successfully";
    }

    public List<Patient> getAllPatients() {
        return patientRepo.findAll();
    }

    public Optional<Patient> getPatientById(UUID id) {
        return patientRepo.findById(id);
    }

    public String updatePatient(UUID id, Patient newData) {
        Optional<Patient> existing = patientRepo.findById(id);
        if (existing.isEmpty()) {
            return "Patient not found";
        }
        Patient p = existing.get();
        p.setFirstName(newData.getFirstName());
        p.setLastName(newData.getLastName());
        p.setDateOfBirth(newData.getDateOfBirth());
        patientRepo.save(p);
        return "updated successfully";
    }

    public String deletePatient(UUID id) {
        if (!patientRepo.existsById(id)) {
            return "Patient not found";
        }
        patientRepo.deleteById(id);
        return "deleted successfully";
    }

    public List<Patient> getByLastName(String lastName) {
        return patientRepo.findByLastNameIgnoreCaseOrderByFirstNameAsc(lastName);
    }

    public List<Patient> getFrequent(long min) {
        return patientRepo.findFrequent(min);
    }
}