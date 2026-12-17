package ru.boris.naujava.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.boris.naujava.entity.PatientTransfer;
import ru.boris.naujava.repository.PatientTransferRepository;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientTransferServiceImplTest {
    @Mock private PatientTransferRepository repository;
    private PatientTransferServiceImpl service;
    @BeforeEach void setUp() { service = new PatientTransferServiceImpl(repository); }

    @Test void createTransferPersistsInJpa() {
        service.createTransfer(null, "P-1", "AMB-1", "Hospital", "DONE", 8);
        verify(repository).save(argThat(t -> "P-1".equals(t.getPatientId()) && t.getTransferTimeMinutes() == 8));
    }
    @Test void createRejectsBlankPatient() {
        assertThrows(IllegalArgumentException.class, () -> service.createTransfer(null, " ", "AMB", "H", "DONE", 1));
        verifyNoInteractions(repository);
    }
    @Test void createRejectsNegativeTime() {
        assertThrows(IllegalArgumentException.class, () -> service.createTransfer(null, "P", "AMB", "H", "DONE", -1));
    }
    @Test void findByIdUsesJpa() {
        PatientTransfer expected = new PatientTransfer(1L, "P", "A", "H", "DONE", 5);
        when(repository.findById(1L)).thenReturn(Optional.of(expected));
        assertSame(expected, service.findById(1L));
    }
    @Test void findByIdThrowsWhenMissing() {
        when(repository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.findById(404L));
    }
    @Test void updatePersistsChanges() {
        PatientTransfer t = new PatientTransfer(1L, "P", "A", "H", "OLD", 5);
        when(repository.findById(1L)).thenReturn(Optional.of(t));
        service.updateTransfer(1L, "P2", "A2", "H2", "DONE", 9);
        verify(repository).save(t);
        assertEquals("P2", t.getPatientId());
    }
    @Test void deleteRequiresExistingRecord() {
        when(repository.existsById(1L)).thenReturn(true);
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }
    @Test void findAllUsesJpa() {
        when(repository.findAll()).thenReturn(List.of());
        assertTrue(service.findAll().isEmpty());
    }
    @Test void delayedOnlyAboveTenMinutes() {
        when(repository.findById(1L)).thenReturn(Optional.of(new PatientTransfer(1L,"P","A","H","DONE",11)));
        when(repository.findById(2L)).thenReturn(Optional.of(new PatientTransfer(2L,"P","A","H","DONE",10)));
        assertTrue(service.isTransferDelayed(1L));
        assertFalse(service.isTransferDelayed(2L));
    }
}
