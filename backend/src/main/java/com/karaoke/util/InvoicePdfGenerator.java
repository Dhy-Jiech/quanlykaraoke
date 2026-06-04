package com.karaoke.util;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.karaoke.dto.response.InvoiceResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Slf4j
@Component
public class InvoicePdfGenerator {

    @Value("${app.business-name:Karaoke Manager}")
    private String businessName;

    @Value("${app.business-address:}")
    private String businessAddress;

    @Value("${app.business-phone:}")
    private String businessPhone;

    private final NumberFormat currencyFmt = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
    private final DateTimeFormatter dtFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public byte[] generate(InvoiceResponse invoice) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document doc = new Document(pdfDoc);

            // Header
            Paragraph title = new Paragraph(businessName)
                    .setFontSize(20)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontColor(new DeviceRgb(33, 37, 41));
            doc.add(title);
            doc.add(new Paragraph(businessAddress)
                    .setFontSize(10).setTextAlignment(TextAlignment.CENTER));
            doc.add(new Paragraph("ĐT: " + businessPhone)
                    .setFontSize(10).setTextAlignment(TextAlignment.CENTER));
            doc.add(new Paragraph("─────────────────────────────────────────────")
                    .setTextAlignment(TextAlignment.CENTER));

            // Invoice info
            doc.add(new Paragraph("HÓA ĐƠN THANH TOÁN")
                    .setFontSize(16).setBold().setTextAlignment(TextAlignment.CENTER)
                    .setFontColor(new DeviceRgb(220, 53, 69)));
            doc.add(new Paragraph("Mã hóa đơn: #" + invoice.getId())
                    .setFontSize(11));
            doc.add(new Paragraph("Booking: #" + invoice.getBookingId())
                    .setFontSize(11));
            if (invoice.getPaidAt() != null) {
                doc.add(new Paragraph("Ngày thanh toán: " + invoice.getPaidAt().format(dtFmt))
                        .setFontSize(11));
            }
            if (invoice.getPaymentMethod() != null) {
                doc.add(new Paragraph("Phương thức: " + invoice.getPaymentMethod().name())
                        .setFontSize(11));
            }

            doc.add(new Paragraph("─────────────────────────────────────────────")
                    .setTextAlignment(TextAlignment.CENTER));

            // Table
            Table table = new Table(UnitValue.createPercentArray(new float[] { 60, 40 }))
                    .useAllAvailableWidth();

            addTableRow(table, "Tiền phòng:", formatVND(invoice.getRoomCharge()));
            addTableRow(table, "Tiền đồ ăn/uống:", formatVND(invoice.getFoodCharge()));
            if (invoice.getDiscountAmount() != null && invoice.getDiscountAmount().signum() > 0) {
                addTableRow(table, "Giảm giá:", "- " + formatVND(invoice.getDiscountAmount()));
            }
            addTableRow(table, "VAT (10%):", formatVND(invoice.getTaxAmount()));

            // Total row with highlight
            Cell labelCell = new Cell().add(new Paragraph("TỔNG CỘNG:").setBold().setFontSize(13));
            labelCell.setBackgroundColor(new DeviceRgb(33, 37, 41)).setFontColor(ColorConstants.WHITE);
            Cell amountCell = new Cell()
                    .add(new Paragraph(formatVND(invoice.getTotalAmount())).setBold().setFontSize(13));
            amountCell.setBackgroundColor(new DeviceRgb(33, 37, 41)).setFontColor(ColorConstants.WHITE)
                    .setTextAlignment(TextAlignment.RIGHT);
            table.addCell(labelCell);
            table.addCell(amountCell);

            doc.add(table);

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Cảm ơn quý khách đã sử dụng dịch vụ!")
                    .setItalic().setTextAlignment(TextAlignment.CENTER).setFontSize(12));

            doc.close();
            return baos.toByteArray();
        } catch (Exception e) {
            log.error("Error generating PDF", e);
            throw new RuntimeException("PDF generation failed: " + e.getMessage(), e);
        }
    }

    private void addTableRow(Table table, String label, String value) {
        table.addCell(new Cell().add(new Paragraph(label).setFontSize(11)));
        table.addCell(new Cell().add(new Paragraph(value).setFontSize(11).setTextAlignment(TextAlignment.RIGHT)));
    }

    private String formatVND(java.math.BigDecimal amount) {
        if (amount == null)
            return "0 ₫";
        return currencyFmt.format(amount.longValue()) + " ₫";
    }
}
