package ru.boris.naujava.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.boris.naujava.entity.PatientTransfer;
import ru.boris.naujava.repository.PatientTransferRepository;

import java.util.List;

@Service
@Transactional
public class PatientTransferServiceImpl implements PatientTransferService {
    private final PatientTransferRepository repository;

    public PatientTransferServiceImpl(PatientTransferRepository repository) {
        this.repository = repository;
    }

    @Override
    public void createTransfer(Long id, String patientId, String ambulanceNumber,
                               String hospitalName, String status, int transferTimeMinutes) {
        validate(patientId, status, transferTimeMinutes);
        if (id != null && repository.existsById(id)) {
            throw new IllegalArgumentException("Передача с таким ID уже существует");
        }
        PatientTransfer transfer = new PatientTransfer();
        transfer.setPatientId(patientId.trim());
        transfer.setAmbulanceNumber(ambulanceNumber);
        transfer.setHospitalName(hospitalName);
        transfer.setStatus(status.trim());
        transfer.setTransferTimeMinutes(transferTimeMinutes);
        repository.save(transfer);
    }

    @Override
    @Transactional(readOnly = true)
    public PatientTransfer findById(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Некорректный ID передачи");
        return repository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("Передача с id " + id + " не найдена"));
    }

    @Override
    public void updateTransfer(Long id, String patientId, String ambulanceNumber,
                               String hospitalName, String status, int transferTimeMinutes) {
        validate(patientId, status, transferTimeMinutes);
        PatientTransfer transfer = findById(id);
        transfer.setPatientId(patientId.trim());
        transfer.setAmbulanceNumber(ambulanceNumber);
        transfer.setHospitalName(hospitalName);
        transfer.setStatus(status.trim());
        transfer.setTransferTimeMinutes(transferTimeMinutes);
        repository.save(transfer);
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) throw new IllegalArgumentException("Передача не найдена");
        repository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientTransfer> findAll() { return repository.findAll(); }

    @Override
    @Transactional(readOnly = true)
    public boolean isTransferDelayed(Long id) { return findById(id).getTransferTimeMinutes() > 10; }

    private void validate(String patientId, String status, int minutes) {
        if (patientId == null || patientId.isBlank()) throw new IllegalArgumentException("ID пациента не может быть пустым");
        if (status == null || status.isBlank()) throw new IllegalArgumentException("Статус передачи не может быть пустым");
        if (minutes < 0) throw new IllegalArgumentException("Время передачи не может быть отрицательным");
    }
}
