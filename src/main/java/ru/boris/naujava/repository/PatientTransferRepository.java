package ru.boris.naujava.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import ru.boris.naujava.entity.PatientTransfer;
import java.util.List;

@RepositoryRestResource(path = "patient-transfers")
public interface PatientTransferRepository extends JpaRepository<PatientTransfer, Long> {
    List<PatientTransfer> findByPatientId(String patientId);
    List<PatientTransfer> findByPatient_Id(Long patientId);

    @Query("""
        SELECT t FROM PatientTransfer t LEFT JOIN t.hospital h
        WHERE LOWER(COALESCE(h.name, t.hospitalName)) LIKE LOWER(CONCAT('%', :name, '%'))
        """)
    List<PatientTransfer> findByHospitalNameUsingQuery(@Param("name") String name);

    List<PatientTransfer> findByStatus(String status);

    @EntityGraph(attributePaths = {"patient", "ambulanceTeam", "hospital", "medicalStaff"})
    @Query("SELECT t FROM PatientTransfer t")
    List<PatientTransfer> findAllForReport();
}
