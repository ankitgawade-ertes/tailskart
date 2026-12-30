package com.tailskart.care.api;

import com.tailskart.care.domain.AppointmentRequest;
import com.tailskart.care.domain.PrescriptionRequest;
import com.tailskart.care.repository.AppointmentRequestRepository;
import com.tailskart.care.repository.PrescriptionRequestRepository;
import com.tailskart.customer.domain.Customer;
import com.tailskart.shared.config.TailskartProperties;
import com.tailskart.shared.exception.ApiException;
import com.tailskart.shared.security.AuthContext;
import com.tailskart.shared.service.StorageService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/v1/care")
public class CareController {
    private final AppointmentRequestRepository apptRepo;
    private final PrescriptionRequestRepository rxRepo;
    private final StorageService storage;
    private final TailskartProperties props;
    private final AuthContext auth;

    public CareController(AppointmentRequestRepository apptRepo, PrescriptionRequestRepository rxRepo,
                          StorageService storage, TailskartProperties props, AuthContext auth) {
        this.apptRepo = apptRepo;
        this.rxRepo = rxRepo;
        this.storage = storage;
        this.props = props;
        this.auth = auth;
    }

    @GetMapping("/branches")
    public Map<String, Object> branches() {
        return Map.of("branches", props.getCareBranchList());
    }

    @PostMapping("/appointments")
    public Map<String, Object> createAppointment(@RequestBody AppointmentRequest body, HttpServletRequest req) {
        body.setId(null);
        body.setCustomerId(auth.optionalCustomerId(req));
        return Map.of("appointment", apptRepo.save(body));
    }

    @GetMapping({"/appointments", "/me/appointments"})
    public Map<String, Object> listMyAppointments(HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        return Map.of("appointments", apptRepo.findByCustomerIdOrderByCreatedAtDesc(c.getId()));
    }

    @PostMapping("/prescriptions")
    public Map<String, Object> uploadPrescription(
            @RequestParam("file") MultipartFile file,
            @RequestParam("petName") String petName,
            @RequestParam("branch") String branch,
            @RequestParam(value = "note", required = false) String note,
            HttpServletRequest req
    ) throws IOException {
        Customer c = auth.requireCustomer(req);
        if (file.isEmpty()) throw ApiException.badRequest("Prescription file is required");
        String key = storage.savePrivate(file, "prescriptions");

        PrescriptionRequest rx = new PrescriptionRequest();
        rx.setCustomerId(c.getId());
        rx.setPetName(petName);
        rx.setBranch(branch);
        rx.setNote(note);
        rx.setFileKey(key);
        rx.setFileName(file.getOriginalFilename() != null ? file.getOriginalFilename() : "prescription");
        rx.setFileMime(file.getContentType() != null ? file.getContentType() : "application/octet-stream");
        rx.setFileSize((int) file.getSize());
        return Map.of("prescription", rxRepo.save(rx));
    }

    @GetMapping("/prescriptions")
    public Map<String, Object> listMyPrescriptions(HttpServletRequest req) {
        Customer c = auth.requireCustomer(req);
        return Map.of("prescriptions", rxRepo.findByCustomerIdOrderByCreatedAtDesc(c.getId()));
    }
}
