package com.karaoke.controller;

import com.karaoke.dto.request.PaymentRequest;
import com.karaoke.dto.response.ApiResponse;
import com.karaoke.dto.response.InvoiceResponse;
import com.karaoke.service.impl.InvoiceServiceImpl;
import com.karaoke.util.InvoicePdfGenerator;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
@Tag(name = "Invoices", description = "Invoice and payment management")
@SecurityRequirement(name = "Bearer Authentication")
public class InvoiceController {

    private final InvoiceServiceImpl invoiceService;
    private final InvoicePdfGenerator pdfGenerator;

    @GetMapping
    public ResponseEntity<ApiResponse<List<InvoiceResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(invoiceService.getAll()));
    }

    @GetMapping("/{bookingId}/preview")
    public ResponseEntity<ApiResponse<InvoiceResponse>> preview(@PathVariable Long bookingId) {
        return ResponseEntity.ok(ApiResponse.ok(invoiceService.preview(bookingId)));
    }

    @PostMapping("/{bookingId}/pay")
    public ResponseEntity<ApiResponse<InvoiceResponse>> pay(@PathVariable Long bookingId,
            @Valid @RequestBody PaymentRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Payment successful", invoiceService.pay(bookingId, req)));
    }

    @GetMapping("/{bookingId}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long bookingId) {
        InvoiceResponse inv = invoiceService.getByBookingId(bookingId);
        byte[] pdf = pdfGenerator.generate(inv);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("invoice_" + bookingId + ".pdf").build());
        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }
}
