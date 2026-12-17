package ru.boris.naujava.web;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.boris.naujava.entity.Patient;
import ru.boris.naujava.repository.PatientRepository;

import java.time.LocalDate;
import java.util.List;

@Controller
public class PatientViewController {

    private final PatientRepository repository;

    public PatientViewController(PatientRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

    @GetMapping("/patients/view")
    public String list(@RequestParam(required = false) String q, Model model) {
        List<Patient> patients = (q == null || q.isBlank())
                ? repository.findAll()
                : repository.findByFullNameContainingIgnoreCase(q.trim());

        model.addAttribute("patients", patients);
        model.addAttribute("totalPatients", repository.count());
        model.addAttribute("search", q == null ? "" : q);

        return "patients";
    }

    @GetMapping("/patients/new")
    public String createForm(Model model) {
        model.addAttribute("pageTitle", "Добавление пациента");
        return "patient-form";
    }

    @GetMapping("/patients/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Patient patient = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пациент не найден"));

        model.addAttribute("patient", patient);
        model.addAttribute("pageTitle", "Редактирование пациента");

        return "patient-form";
    }

    @PostMapping("/patients/save")
    public String save(
            @RequestParam(required = false) Long id,
            @RequestParam String fullName,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthDate,
            @RequestParam(required = false) String insuranceNumber,
            @RequestParam(required = false) String bloodType,
            RedirectAttributes redirectAttributes) {

        if (fullName == null || fullName.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Укажите ФИО пациента.");
            return id == null
                    ? "redirect:/patients/new"
                    : "redirect:/patients/" + id + "/edit";
        }

        Patient patient = (id == null)
                ? new Patient()
                : repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пациент не найден"));

        patient.setFullName(fullName.trim());
        patient.setBirthDate(birthDate);
        patient.setInsuranceNumber(insuranceNumber);
        patient.setBloodType(bloodType);

        repository.save(patient);

        redirectAttributes.addFlashAttribute("success", "Данные пациента сохранены.");
        return "redirect:/patients/view";
    }

    @PostMapping("/patients/{id}/delete")
    public String delete(@PathVariable Long id,
                         RedirectAttributes redirectAttributes) {
        repository.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Пациент удалён.");
        return "redirect:/patients/view";
    }
}