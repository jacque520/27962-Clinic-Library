package kigali.clinic.rw.service;

import java.util.*;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.repository.OfficeRepository;

@Service
public class OfficeService {

    private final OfficeRepository officeRepository;

    public OfficeService(OfficeRepository officeRepository) {
        this.officeRepository = officeRepository;
    }

    public String saveOffice(Office office) {
        Optional<Office> existingOffice = officeRepository.findByOfficeNumber(office.getOfficeNumber());
        if (existingOffice.isPresent()) {
            return "Office with this number already exists";
        }
        officeRepository.save(office);
        return "saved successfully";
    }

    public List<Office> getAllOffices() {
        return officeRepository.findAll();
    }

    public Optional<Office> getOfficeById(UUID id) {
        return officeRepository.findById(id);
    }

    public String updateOffice(UUID id, Office newData) {
        Optional<Office> existing = officeRepository.findById(id);
        if (existing.isEmpty()) {
            return "Office not found";
        }
        Office office = existing.get();
        office.setName(newData.getName());
        office.setOfficeNumber(newData.getOfficeNumber());
        officeRepository.save(office);
        return "updated successfully";
    }

    @Transactional
    public boolean deleteByOfficeNumber(int officeNumber) {
        return officeRepository.findByOfficeNumber(officeNumber)
                .map(office -> {
                    officeRepository.delete(office);
                    return true;
                })
                .orElse(false);
    }

    public String deleteOffice(UUID id) {
        if (!officeRepository.existsById(id)) {
            return "Office not found";
        }
        officeRepository.deleteById(id);
        return "deleted successfully";
    }
}
