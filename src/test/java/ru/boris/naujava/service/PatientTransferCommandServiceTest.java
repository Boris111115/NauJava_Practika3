package ru.boris.naujava.service;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import ru.boris.naujava.dto.PatientTransferRequest;
import ru.boris.naujava.entity.*;
import ru.boris.naujava.repository.*;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PatientTransferCommandServiceTest {
    @Test void createConnectsAllRequiredEntities() {
        PatientRepository patients=mock(PatientRepository.class); AmbulanceTeamRepository teams=mock(AmbulanceTeamRepository.class);
        HospitalRepository hospitals=mock(HospitalRepository.class); MedicalStaffRepository staff=mock(MedicalStaffRepository.class);
        PatientTransferRepository transfers=mock(PatientTransferRepository.class);
        Patient p=new Patient(); p.setFullName("Patient"); ReflectionTestUtils.setField(p, "id", 1L); AmbulanceTeam a=new AmbulanceTeam(); a.setVehicleNumber("A-1");
        Hospital h=new Hospital(); h.setName("Hospital"); MedicalStaff m=new MedicalStaff(); m.setFullName("Doctor");
        when(patients.findById(1L)).thenReturn(Optional.of(p)); when(teams.findById(2L)).thenReturn(Optional.of(a));
        when(hospitals.findById(3L)).thenReturn(Optional.of(h)); when(staff.findById(4L)).thenReturn(Optional.of(m));
        when(transfers.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
        PatientTransferCommandService service=new PatientTransferCommandService(patients,teams,hospitals,staff,transfers);
        PatientTransfer result=service.create(new PatientTransferRequest(1L,2L,3L,4L,"DONE",7));
        assertSame(p,result.getPatient()); assertSame(a,result.getAmbulanceTeam()); assertSame(h,result.getHospital()); assertSame(m,result.getMedicalStaff());
        assertEquals("A-1",result.getAmbulanceNumber()); verify(transfers).saveAndFlush(result);
    }
}
