package ru.boris.naujava.dto;

public record PatientTransferView(
        Long id,
        String patientId,
        Long ambulanceTeamId,
        Long hospitalId,
        Long medicalStaffId,
        String ambulanceNumber,
        String hospitalName,
        String status,
        int transferTimeMinutes) {
}
