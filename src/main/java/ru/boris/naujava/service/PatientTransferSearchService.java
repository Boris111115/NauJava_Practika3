package ru.boris.naujava.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.boris.naujava.entity.PatientTransfer;
import ru.boris.naujava.repository.PatientTransferCriteriaRepository;
import ru.boris.naujava.repository.PatientTransferRepository;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PatientTransferSearchService {
    private final PatientTransferRepository repository;
    private final PatientTransferCriteriaRepository criteriaRepository;

    public PatientTransferSearchService(PatientTransferRepository repository,
                                        PatientTransferCriteriaRepository criteriaRepository) {
        this.repository = repository;
        this.criteriaRepository = criteriaRepository;
    }

    public List<PatientTransfer> findByPatientId(String patientId) {
        if (patientId == null || patientId.isBlank()) throw new IllegalArgumentException("Укажите ID пациента");
        return repository.findByPatientId(patientId.trim());
    }

    public List<PatientTransfer> findByHospitalNameUsingQuery(String name) {
        validate(name);
        return repository.findByHospitalNameUsingQuery(name.trim());
    }

    public List<PatientTransfer> findByHospitalNameUsingCriteria(String name) {
        validate(name);
        return criteriaRepository.findByHospitalName(name.trim());
    }

    public List<PatientTransfer> findByStatus(String status) {
        validate(status);
        return repository.findByStatus(status.trim());
    }

    private void validate(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Параметр не должен быть пустым");
    }
}
