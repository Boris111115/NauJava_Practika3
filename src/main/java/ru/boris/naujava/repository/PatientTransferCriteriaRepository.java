package ru.boris.naujava.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import org.springframework.stereotype.Repository;
import ru.boris.naujava.entity.PatientTransfer;
import java.util.List;

@Repository
public class PatientTransferCriteriaRepository {
    @PersistenceContext private EntityManager entityManager;

    public List<PatientTransfer> findByPatientId(String patientId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<PatientTransfer> query = cb.createQuery(PatientTransfer.class);
        Root<PatientTransfer> transfer = query.from(PatientTransfer.class);
        query.select(transfer).where(cb.equal(transfer.get("patientId"), patientId));
        return entityManager.createQuery(query).getResultList();
    }

    public List<PatientTransfer> findByPatientEntityId(Long patientId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<PatientTransfer> query = cb.createQuery(PatientTransfer.class);
        Root<PatientTransfer> transfer = query.from(PatientTransfer.class);
        query.select(transfer).where(cb.equal(transfer.get("patient").get("id"), patientId));
        return entityManager.createQuery(query).getResultList();
    }

    public List<PatientTransfer> findByStatus(String status) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<PatientTransfer> query = cb.createQuery(PatientTransfer.class);
        Root<PatientTransfer> transfer = query.from(PatientTransfer.class);
        query.select(transfer).where(cb.equal(transfer.get("status"), status));
        return entityManager.createQuery(query).getResultList();
    }

    public List<PatientTransfer> findByHospitalName(String name) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<PatientTransfer> query = cb.createQuery(PatientTransfer.class);
        Root<PatientTransfer> transfer = query.from(PatientTransfer.class);
        Join<Object, Object> hospital = transfer.join("hospital", JoinType.LEFT);
        Expression<String> hospitalName = cb.coalesce(hospital.<String>get("name"), transfer.<String>get("hospitalName"));
        query.select(transfer).where(cb.like(cb.lower(hospitalName), "%" + name.trim().toLowerCase() + "%"));
        return entityManager.createQuery(query).getResultList();
    }
}
