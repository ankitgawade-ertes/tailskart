package com.tailskart.admin.api;

import com.tailskart.care.domain.AppointmentRequest;
import com.tailskart.care.domain.PrescriptionRequest;
import com.tailskart.care.repository.AppointmentRequestRepository;
import com.tailskart.care.repository.PrescriptionRequestRepository;
import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.exception.ApiException;
import com.tailskart.shared.security.AuthContext;
import com.tailskart.shared.service.StorageService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/v1/admin/care")
public class AdminCareController {
    private final AppointmentRequestRepository apptRepo;
    private final PrescriptionRequestRepository rxRepo;
    private final StorageService storage;
    private final AuthContext auth;

    public AdminCareController(AppointmentRequestRepository apptRepo, PrescriptionRequestRepository rxRepo,
                               StorageService storage, AuthContext auth) {
        this.apptRepo = apptRepo;
        this.rxRepo = rxRepo;
        this.storage = storage;
        this.auth = auth;
    }

    @GetMapping("/appointments")
    public Map<String, Object> listAppointments(HttpServletRequest req, @RequestParam(required = false) Enums.AppointmentStatus status, @RequestParam(defaultValue = "1") int page) {
        auth.requireStaff(req);
        PageRequest pr = PageRequest.of(Math.max(0, page - 1), 30);
        var res = status != null ? apptRepo.findByStatusOrderByCreatedAtDesc(status, pr) : apptRepo.findAllByOrderByCreatedAtDesc(pr);
        return Map.of("appointments", res.getContent(), "total", res.getTotalElements());
    }

    @PatchMapping("/appointments/{id}")
    public Map<String, Object> updateAppointment(@PathVariable String id, @RequestBody Map<String, String> body, HttpServletRequest req) {
        auth.requireStaff(req);
        AppointmentRequest a = apptRepo.findById(id).orElseThrow(() -> ApiException.notFound("Appointment not found"));
        if (body.containsKey("status")) a.setStatus(Enums.AppointmentStatus.valueOf(body.get("status")));
        if (body.containsKey("staffNote")) a.setStaffNote(body.get("staffNote"));
        return Map.of("appointment", apptRepo.save(a));
    }

    @GetMapping("/prescriptions")
    public Map<String, Object> listPrescriptions(HttpServletRequest req, @RequestParam(required = false) Enums.PrescriptionStatus status, @RequestParam(defaultValue = "1") int page) {
        auth.requireStaff(req);
        PageRequest pr = PageRequest.of(Math.max(0, page - 1), 30);
        var res = status != null ? rxRepo.findByStatusOrderByCreatedAtDesc(status, pr) : rxRepo.findAllByOrderByCreatedAtDesc(pr);
        return Map.of("prescriptions", res.getContent(), "total", res.getTotalElements());
    }

    @PatchMapping("/prescriptions/{id}")
    public Map<String, Object> updatePrescription(@PathVariable String id, @RequestBody Map<String, String> body, HttpServletRequest req) {
        auth.requireStaff(req);
        PrescriptionRequest rx = rxRepo.findById(id).orElseThrow(() -> ApiException.notFound("Prescription not found"));
        if (body.containsKey("status")) {
            Enums.PrescriptionStatus st = Enums.PrescriptionStatus.valueOf(body.get("status"));
            rx.setStatus(st);
            if (st == Enums.PrescriptionStatus.READY_FOR_PICKUP) rx.setReadyAt(Instant.now());
            if (st == Enums.PrescriptionStatus.COLLECTED) rx.setCollectedAt(Instant.now());
        }
        if (body.containsKey("staffNote")) rx.setStaffNote(body.get("staffNote"));
        return Map.of("prescription", rxRepo.save(rx));
    }

    @GetMapping("/prescriptions/{id}/file")
    public ResponseEntity<byte[]> downloadPrescriptionFile(@PathVariable String id, HttpServletRequest req) throws IOException {
        auth.requireStaff(req);
        PrescriptionRequest rx = rxRepo.findById(id).orElseThrow(() -> ApiException.notFound("Prescription not found"));
        byte[] bytes = storage.readPrivate(rx.getFileKey());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(rx.getFileMime()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + rx.getFileName() + "\"")
                .body(bytes);
    }
}
