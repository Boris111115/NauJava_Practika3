package ru.boris.naujava.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.boris.naujava.dto.PatientTransferRequest;
import ru.boris.naujava.entity.*;
import ru.boris.naujava.exception.ResourceNotFoundException;
import ru.boris.naujava.repository.*;

@Service
public class PatientTransferCommandService {
    private final PatientRepository patients;
    private final AmbulanceTeamRepository teams;
    private final HospitalRepository hospitals;
    private final MedicalStaffRepository staff;
    private final PatientTransferRepository transfers;

    public PatientTransferCommandService(PatientRepository patients, AmbulanceTeamRepository teams,
            HospitalRepository hospitals, MedicalStaffRepository staff, PatientTransferRepository transfers) {
        this.patients = patients; this.teams = teams; this.hospitals = hospitals;
        this.staff = staff; this.transfers = transfers;
    }

    @Transactional
    public PatientTransfer create(PatientTransferRequest request) {
        PatientTransfer transfer = new PatientTransfer();
        apply(transfer, request);
        return transfers.saveAndFlush(transfer);
    }

    @Transactional
    public PatientTransfer update(Long id, PatientTransferRequest request) {
        PatientTransfer transfer = transfers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Передача не найдена: " + id));
        apply(transfer, request);
        return transfers.saveAndFlush(transfer);
    }

    private void apply(PatientTransfer transfer, PatientTransferRequest request) {
        if (request.transferTimeMinutes() < 0) throw new IllegalArgumentException("Время передачи не может быть отрицательным");
        Patient patient = patients.findById(request.patientId()).orElseThrow(() -> new ResourceNotFoundException("Пациент не найден"));
        AmbulanceTeam team = teams.findById(request.ambulanceTeamId()).orElseThrow(() -> new ResourceNotFoundException("Бригада не найдена"));
        Hospital hospital = hospitals.findById(request.hospitalId()).orElseThrow(() -> new ResourceNotFoundException("Больница не найдена"));
        MedicalStaff worker = staff.findById(request.medicalStaffId()).orElseThrow(() -> new ResourceNotFoundException("Медицинский работник не найден"));
        transfer.setPatient(patient);
        transfer.setAmbulanceTeam(team);
        transfer.setHospital(hospital);
        transfer.setMedicalStaff(worker);
        transfer.setPatientId(patient.getId().toString());
        transfer.setAmbulanceNumber(team.getVehicleNumber());
        transfer.setHospitalName(hospital.getName());
        transfer.setStatus(request.status().trim());
        transfer.setTransferTimeMinutes(request.transferTimeMinutes());
    }

    @Transactional
    public void delete(Long id) {
        if (!transfers.existsById(id)) throw new ResourceNotFoundException("Передача не найдена: " + id);
        transfers.deleteById(id);
    }

    @Transactional(readOnly = true)
    public boolean isDelayed(Long id) {
        PatientTransfer transfer = transfers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Передача не найдена: " + id));
        return transfer.getTransferTimeMinutes() > 10;
    }
}
