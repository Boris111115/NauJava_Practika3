package ru.boris.naujava.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.boris.naujava.entity.Hospital;
import ru.boris.naujava.entity.PatientTransfer;
import ru.boris.naujava.entity.Patient;
import ru.boris.naujava.entity.AmbulanceTeam;
import ru.boris.naujava.entity.MedicalStaff;
import ru.boris.naujava.dto.NewHospitalTransferRequest;
import ru.boris.naujava.exception.ResourceNotFoundException;
import ru.boris.naujava.repository.PatientRepository;
import ru.boris.naujava.repository.AmbulanceTeamRepository;
import ru.boris.naujava.repository.MedicalStaffRepository;
import ru.boris.naujava.repository.HospitalRepository;
import ru.boris.naujava.repository.PatientTransferRepository;

@Service
public class PatientTransferTransactionService {
    private final HospitalRepository hospitalRepository;
    private final PatientTransferRepository transferRepository;
    private final PatientRepository patientRepository;
    private final AmbulanceTeamRepository teamRepository;
    private final MedicalStaffRepository staffRepository;

    public PatientTransferTransactionService(HospitalRepository hospitalRepository,
            PatientTransferRepository transferRepository, PatientRepository patientRepository,
            AmbulanceTeamRepository teamRepository, MedicalStaffRepository staffRepository) {
        this.hospitalRepository = hospitalRepository;
        this.transferRepository = transferRepository;
        this.patientRepository = patientRepository;
        this.teamRepository = teamRepository;
        this.staffRepository = staffRepository;
    }

    @Transactional
    public PatientTransfer createTransferWithHospital(NewHospitalTransferRequest request) {
        if (request.transferTimeMinutes() < 0) throw new IllegalArgumentException("Время передачи не может быть отрицательным");
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResourceNotFoundException("Пациент не найден"));
        AmbulanceTeam team = teamRepository.findById(request.ambulanceTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Бригада не найдена"));
        MedicalStaff worker = staffRepository.findById(request.medicalStaffId())
                .orElseThrow(() -> new ResourceNotFoundException("Медицинский работник не найден"));
        Hospital hospital = new Hospital();
        hospital.setName(request.hospitalName().trim());
        hospital.setAddress(request.hospitalAddress().trim());
        hospital.setPhone(request.phone());
        hospital.setSpecialization(request.specialization());
        Hospital savedHospital = hospitalRepository.save(hospital);

        PatientTransfer transfer = new PatientTransfer();
        transfer.setPatient(patient);
        transfer.setAmbulanceTeam(team);
        transfer.setHospital(savedHospital);
        transfer.setMedicalStaff(worker);
        transfer.setPatientId(patient.getId().toString());
        transfer.setAmbulanceNumber(team.getVehicleNumber());
        transfer.setHospitalName(savedHospital.getName());
        transfer.setStatus(request.status().trim());
        transfer.setTransferTimeMinutes(request.transferTimeMinutes());
        return transferRepository.saveAndFlush(transfer);
    }

    @Transactional
    public PatientTransfer createTransferWithHospital(String patientId, String ambulanceNumber,
            String hospitalName, String hospitalAddress, String status, int transferTimeMinutes) {
        if (patientId == null || patientId.isBlank()) throw new IllegalArgumentException("ID пациента не может быть пустым");
        if (hospitalName == null || hospitalName.isBlank()) throw new IllegalArgumentException("Название больницы не может быть пустым");
        if (hospitalAddress == null || hospitalAddress.isBlank()) throw new IllegalArgumentException("Адрес больницы не может быть пустым");
        if (status == null || status.isBlank()) throw new IllegalArgumentException("Статус передачи не может быть пустым");
        if (transferTimeMinutes < 0) throw new IllegalArgumentException("Время передачи не может быть отрицательным");

        Hospital hospital = new Hospital();
        hospital.setName(hospitalName.trim());
        hospital.setAddress(hospitalAddress.trim());
        Hospital savedHospital = hospitalRepository.save(hospital);

        PatientTransfer transfer = new PatientTransfer();
        transfer.setPatientId(patientId.trim());
        transfer.setAmbulanceNumber(ambulanceNumber);
        transfer.setHospitalName(savedHospital.getName());
        transfer.setStatus(status.trim());
        transfer.setTransferTimeMinutes(transferTimeMinutes);
        transfer.setHospital(savedHospital);
        return transferRepository.saveAndFlush(transfer);
    }
}
