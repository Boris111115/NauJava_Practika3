package ru.boris.naujava.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.boris.naujava.dto.NewHospitalTransferRequest;
import ru.boris.naujava.entity.PatientTransfer;
import ru.boris.naujava.service.PatientTransferTransactionService;

@RestController
@RequestMapping("/custom/patient-transfers")
public class PatientTransferWithHospitalController {
    private final PatientTransferTransactionService service;
    public PatientTransferWithHospitalController(PatientTransferTransactionService service) { this.service = service; }

    @PostMapping("/with-new-hospital")
    @ResponseStatus(HttpStatus.CREATED)
    public PatientTransfer create(@Valid @RequestBody NewHospitalTransferRequest request) {
        return service.createTransferWithHospital(request);
    }
}
