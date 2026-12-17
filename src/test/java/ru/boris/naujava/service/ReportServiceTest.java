package ru.boris.naujava.service;

import org.junit.jupiter.api.Test;
import ru.boris.naujava.entity.Report;
import ru.boris.naujava.entity.ReportStatus;
import ru.boris.naujava.repository.PatientTransferRepository;
import ru.boris.naujava.repository.ReportRepository;
import ru.boris.naujava.repository.UserRepository;
import java.lang.reflect.Field;
import java.util.Optional;
import java.util.concurrent.Executor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReportServiceTest {
    @Test void asyncReportFinishesAsCompleted() throws Exception {
        ReportRepository reports = mock(ReportRepository.class);
        UserRepository users = mock(UserRepository.class);
        PatientTransferRepository transfers = mock(PatientTransferRepository.class);
        Report report = new Report();
        Field id = Report.class.getDeclaredField("id"); id.setAccessible(true); id.set(report, 15L);
        when(reports.findById(15L)).thenReturn(Optional.of(report));
        when(users.count()).thenReturn(3L);
        when(transfers.findAllForReport()).thenReturn(java.util.List.of());
        Executor executor = java.util.concurrent.Executors.newFixedThreadPool(2);
        try {
            ReportService service = new ReportService(reports, users, transfers, executor);
            service.generateReportAsync(15L).join();
            assertEquals(ReportStatus.COMPLETED, report.getStatus());
            assertTrue(report.getContent().contains("Количество пользователей"));
            verify(reports).save(report);
        } finally {
            if (executor instanceof java.util.concurrent.ExecutorService es) es.shutdownNow();
        }
    }
}
