package ru.boris.naujava.web;

import org.springframework.web.bind.annotation.*;
import ru.boris.naujava.entity.PatientTransfer;
import ru.boris.naujava.service.PatientTransferSearchService;
import ru.boris.naujava.repository.PatientTransferRepository;
import ru.boris.naujava.dto.PatientTransferView;
import java.util.List;

@RestController
@RequestMapping("/custom/patient-transfers")
public class PatientTransferRestController {
    private final PatientTransferSearchService searchService;
    private final PatientTransferRepository repository;
    public PatientTransferRestController(PatientTransferSearchService searchService, PatientTransferRepository repository) { this.searchService = searchService; this.repository = repository; }

    @GetMapping
    public List<PatientTransferView> findAll() {
        return repository.findAllForReport().stream().map(t -> new PatientTransferView(
                t.getId(), t.getPatientId(),
                t.getAmbulanceTeam() == null ? null : t.getAmbulanceTeam().getId(),
                t.getHospital() == null ? null : t.getHospital().getId(),
                t.getMedicalStaff() == null ? null : t.getMedicalStaff().getId(),
                t.getAmbulanceNumber(), t.getHospitalName(), t.getStatus(), t.getTransferTimeMinutes()
        )).toList();
    }

    @GetMapping("/findByPatientId")
    public List<PatientTransfer> findByPatientId(@RequestParam String patientId) {
        return searchService.findByPatientId(patientId);
    }

    @GetMapping("/findByHospitalName")
    public List<PatientTransfer> findByHospitalName(@RequestParam String name) {
        return searchService.findByHospitalNameUsingQuery(name);
    }

    @GetMapping("/findByStatus")
    public List<PatientTransfer> findByStatus(@RequestParam String status) {
        return searchService.findByStatus(status);
    }
}
