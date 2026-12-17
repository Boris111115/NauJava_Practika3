package ru.boris.naujava.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.boris.naujava.dto.PatientTransferRequest;
import ru.boris.naujava.entity.PatientTransfer;
import ru.boris.naujava.service.PatientTransferCommandService;
import java.util.Map;

@RestController
@RequestMapping("/custom/patient-transfers")
public class PatientTransferCommandController {
    private final PatientTransferCommandService service;
    public PatientTransferCommandController(PatientTransferCommandService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientTransfer create(@Valid @RequestBody PatientTransferRequest request) { return service.create(request); }

    @PutMapping("/{id}")
    public PatientTransfer update(@PathVariable Long id, @Valid @RequestBody PatientTransferRequest request) { return service.update(id, request); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }

    @GetMapping("/{id}/delay")
    public Map<String, Object> delay(@PathVariable Long id) {
        return Map.of("id", id, "delayed", service.isDelayed(id), "limitMinutes", 10);
    }
}
