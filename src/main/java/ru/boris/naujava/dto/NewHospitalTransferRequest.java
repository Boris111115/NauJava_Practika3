package ru.boris.naujava.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NewHospitalTransferRequest(
        @NotNull Long patientId,
        @NotNull Long ambulanceTeamId,
        @NotNull Long medicalStaffId,
        @NotBlank String hospitalName,
        @NotBlank String hospitalAddress,
        String phone,
        String specialization,
        @NotBlank String status,
        @Min(0) int transferTimeMinutes) {}
