package ru.boris.naujava.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.boris.naujava.entity.PatientTransfer;
import ru.boris.naujava.entity.Report;
import ru.boris.naujava.entity.ReportStatus;
import ru.boris.naujava.exception.ResourceNotFoundException;
import ru.boris.naujava.repository.PatientTransferRepository;
import ru.boris.naujava.repository.ReportRepository;
import ru.boris.naujava.repository.UserRepository;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Service
public class ReportService {
    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final PatientTransferRepository transferRepository;
    private final Executor reportExecutor;

    public ReportService(ReportRepository reportRepository, UserRepository userRepository,
                         PatientTransferRepository transferRepository,
                         @Qualifier("reportExecutor") Executor reportExecutor) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.transferRepository = transferRepository;
        this.reportExecutor = reportExecutor;
    }

    @Transactional
    public Long createReport() {
        Report report = new Report();
        report.setStatus(ReportStatus.CREATED);
        return reportRepository.saveAndFlush(report).getId();
    }

    public CompletableFuture<Void> generateReportAsync(Long reportId) {
        // Coordinator uses the common pool; two independent DB operations use reportExecutor.
        return CompletableFuture.runAsync(() -> generateReport(reportId));
    }

    @Transactional(readOnly = true)
    public Report getReport(Long reportId) {
        return reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Отчёт не найден: " + reportId));
    }

    private void generateReport(Long reportId) {
        long totalStart = System.nanoTime();
        try {
            CompletableFuture<Timed<Long>> users = CompletableFuture.supplyAsync(() -> timed(userRepository::count), reportExecutor);
            CompletableFuture<Timed<List<PatientTransfer>>> transfers = CompletableFuture.supplyAsync(
                    () -> timed(transferRepository::findAllForReport), reportExecutor);
            CompletableFuture.allOf(users, transfers).join();
            Timed<Long> userResult = users.join();
            Timed<List<PatientTransfer>> transferResult = transfers.join();
            long totalMillis = (System.nanoTime() - totalStart) / 1_000_000;
            String html = buildHtml(userResult.value(), transferResult.value(), userResult.elapsedMillis(),
                    transferResult.elapsedMillis(), totalMillis);
            saveCompleted(reportId, html);
        } catch (Exception ex) {
            String message = ex.getCause() != null && ex.getCause().getMessage() != null
                    ? ex.getCause().getMessage() : ex.getMessage();
            saveError(reportId, message == null ? "Неизвестная ошибка" : message);
        }
    }

    private <T> Timed<T> timed(java.util.concurrent.Callable<T> operation) {
        long start = System.nanoTime();
        try {
            T value = operation.call();
            return new Timed<>(value, (System.nanoTime() - start) / 1_000_000);
        } catch (Exception ex) {
            throw new java.util.concurrent.CompletionException(ex);
        }
    }

    @Transactional
    protected void saveCompleted(Long id, String html) {
        Report report = reportRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Отчёт не найден: " + id));
        report.setContent(html);
        report.setStatus(ReportStatus.COMPLETED);
        reportRepository.save(report);
    }

    @Transactional
    protected void saveError(Long id, String message) {
        reportRepository.findById(id).ifPresent(report -> {
            report.setStatus(ReportStatus.ERROR);
            report.setContent("<!doctype html><html lang='ru'><meta charset='UTF-8'><body><h1>Ошибка формирования отчёта</h1><p>"
                    + escapeHtml(message) + "</p></body></html>");
            reportRepository.save(report);
        });
    }

    private String buildHtml(long usersCount, List<PatientTransfer> transfers,
                             long usersElapsed, long transfersElapsed, long totalElapsed) {
        StringBuilder html = new StringBuilder("<!doctype html><html lang='ru'><head><meta charset='UTF-8'><title>Статистический отчёт</title></head><body>");
        html.append("<h1>Статистический отчёт приложения</h1><table>")
                .append("<tr><th>Количество пользователей</th><td>").append(usersCount).append("</td></tr>")
                .append("<tr><th>Время подсчёта пользователей</th><td>").append(usersElapsed).append(" мс</td></tr>")
                .append("<tr><th>Время получения передач</th><td>").append(transfersElapsed).append(" мс</td></tr>")
                .append("<tr><th>Общее время формирования</th><td>").append(totalElapsed).append(" мс</td></tr></table>")
                .append("<h2>Передачи пациентов</h2><table><tr><th>ID</th><th>ID пациента</th><th>Бригада</th><th>Больница</th><th>Статус</th><th>Минуты</th></tr>");
        for (PatientTransfer t : transfers) {
            html.append("<tr><td>").append(t.getId()).append("</td><td>").append(escapeHtml(t.getPatientId()))
                    .append("</td><td>").append(escapeHtml(t.getAmbulanceNumber())).append("</td><td>")
                    .append(escapeHtml(t.getHospitalName())).append("</td><td>").append(escapeHtml(t.getStatus()))
                    .append("</td><td>").append(t.getTransferTimeMinutes()).append("</td></tr>");
        }
        return html.append("</table></body></html>").toString();
    }

    private String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private record Timed<T>(T value, long elapsedMillis) {}
}
