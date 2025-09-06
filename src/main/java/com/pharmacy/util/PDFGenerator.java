package com.pharmacy.util;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.property.TextAlignment;
import com.itextpdf.layout.property.UnitValue;
import com.pharmacy.model.OrderItem;

public class PDFGenerator {

    public static String generateOrderReceipt(
            int orderId,
            Integer prescriptionId,
            String doctorName,
            String deliveryAddress,
            List<OrderItem> items,
            BigDecimal subtotal,
            BigDecimal consultationFee) throws IOException {

        String fileName = "Order_" + orderId + "_Receipt.pdf";
        String filePath = System.getProperty("user.home") + File.separator + fileName;

        // Create directory if it doesn't exist
        File directory = new File(System.getProperty("user.home"));
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // Use try-with-resources to ensure resources are closed properly
        try (PdfWriter writer = new PdfWriter(filePath);
                PdfDocument pdf = new PdfDocument(writer)) {

            Document document = new Document(pdf, PageSize.A4);
            document.setMargins(36, 36, 36, 36);

            // Fonts
            PdfFont fontRegular = PdfFontFactory.createFont();
            PdfFont fontBold = PdfFontFactory.createFont();

            // Header
            Paragraph header = new Paragraph("MEDIKE PHARMACY")
                    .setFont(fontBold)
                    .setFontSize(20)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(header);

            Paragraph subheader = new Paragraph("Order Receipt")
                    .setFont(fontBold)
                    .setFontSize(14)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(subheader);

            document.add(new Paragraph("\n"));

            // Order details
            Table orderDetails = new Table(UnitValue.createPercentArray(new float[] { 30, 70 }));
            orderDetails.setWidth(UnitValue.createPercentValue(100));

            // Date
            orderDetails.addCell(createCell("Date:", fontBold, TextAlignment.LEFT));
            orderDetails.addCell(createCell(
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    fontRegular, TextAlignment.LEFT));

            // Order ID
            orderDetails.addCell(createCell("Order ID:", fontBold, TextAlignment.LEFT));
            orderDetails.addCell(createCell(String.valueOf(orderId), fontRegular, TextAlignment.LEFT));

            // Prescription ID
            orderDetails.addCell(createCell("Prescription ID:", fontBold, TextAlignment.LEFT));
            orderDetails.addCell(createCell(
                    prescriptionId != null ? prescriptionId.toString() : "N/A",
                    fontRegular, TextAlignment.LEFT));

            // Doctor
            orderDetails.addCell(createCell("Doctor:", fontBold, TextAlignment.LEFT));
            orderDetails.addCell(createCell(doctorName, fontRegular, TextAlignment.LEFT));

            document.add(orderDetails);

            document.add(new Paragraph("\n"));

            // Delivery address
            Paragraph addressHeader = new Paragraph("Delivery Address:")
                    .setFont(fontBold)
                    .setFontSize(12);
            document.add(addressHeader);

            Paragraph address = new Paragraph(deliveryAddress)
                    .setFont(fontRegular)
                    .setFontSize(10);
            document.add(address);

            document.add(new Paragraph("\n"));

            // Items table
            Paragraph itemsHeader = new Paragraph("Order Items:")
                    .setFont(fontBold)
                    .setFontSize(12);
            document.add(itemsHeader);

            Table itemsTable = new Table(UnitValue.createPercentArray(new float[] { 40, 15, 20, 25 }));
            itemsTable.setWidth(UnitValue.createPercentValue(100));

            // Table header
            itemsTable.addHeaderCell(createHeaderCell("Medicine", fontBold));
            itemsTable.addHeaderCell(createHeaderCell("Quantity", fontBold));
            itemsTable.addHeaderCell(createHeaderCell("Price", fontBold));
            itemsTable.addHeaderCell(createHeaderCell("Total", fontBold));

            // Table data
            for (OrderItem item : items) {
                String medicineName = item.getMedicine().getName();
                int quantity = item.getQuantity();
                BigDecimal price = item.getPricePerUnit();
                BigDecimal total = price.multiply(new BigDecimal(quantity));

                itemsTable.addCell(createCell(medicineName, fontRegular, TextAlignment.LEFT));
                itemsTable.addCell(createCell(String.valueOf(quantity), fontRegular, TextAlignment.CENTER));
                itemsTable.addCell(createCell(formatCurrency(price), fontRegular, TextAlignment.RIGHT));
                itemsTable.addCell(createCell(formatCurrency(total), fontRegular, TextAlignment.RIGHT));
            }

            document.add(itemsTable);

            document.add(new Paragraph("\n"));

            // Total section
            Table totalsTable = new Table(UnitValue.createPercentArray(new float[] { 75, 25 }));
            totalsTable.setWidth(UnitValue.createPercentValue(100));

            // Subtotal
            totalsTable.addCell(createCell("Subtotal:", fontRegular, TextAlignment.RIGHT).setBorder(Border.NO_BORDER));
            totalsTable
                    .addCell(createCell(formatCurrency(subtotal), fontRegular, TextAlignment.RIGHT)
                            .setBorder(Border.NO_BORDER));

            // Consultation fee
            totalsTable
                    .addCell(createCell("Consultation Fee:", fontRegular, TextAlignment.RIGHT)
                            .setBorder(Border.NO_BORDER));
            totalsTable.addCell(
                    createCell(formatCurrency(consultationFee), fontRegular, TextAlignment.RIGHT)
                            .setBorder(Border.NO_BORDER));

            // Total
            totalsTable.addCell(createCell("Total:", fontBold, TextAlignment.RIGHT)
                    .setBorderTop(new SolidBorder(ColorConstants.BLACK, 1))
                    .setBorderBottom(Border.NO_BORDER)
                    .setBorderLeft(Border.NO_BORDER)
                    .setBorderRight(Border.NO_BORDER));
            totalsTable.addCell(createCell(formatCurrency(subtotal.add(consultationFee)), fontBold, TextAlignment.RIGHT)
                    .setBorderTop(new SolidBorder(ColorConstants.BLACK, 1))
                    .setBorderBottom(Border.NO_BORDER)
                    .setBorderLeft(Border.NO_BORDER)
                    .setBorderRight(Border.NO_BORDER));

            document.add(totalsTable);

            document.add(new Paragraph("\n"));

            // Payment information
            Paragraph paymentHeader = new Paragraph("Payment Information:")
                    .setFont(fontBold)
                    .setFontSize(12);
            document.add(paymentHeader);

            Table paymentDetails = new Table(UnitValue.createPercentArray(new float[] { 30, 70 }));
            paymentDetails.setWidth(UnitValue.createPercentValue(100));

            // Payment method
            paymentDetails
                    .addCell(
                            createCell("Payment Method:", fontRegular, TextAlignment.LEFT).setBorder(Border.NO_BORDER));
            paymentDetails
                    .addCell(createCell("Credit Card", fontRegular, TextAlignment.LEFT).setBorder(Border.NO_BORDER));

            // Status
            paymentDetails.addCell(createCell("Status:", fontRegular, TextAlignment.LEFT).setBorder(Border.NO_BORDER));
            paymentDetails
                    .addCell(createCell("COMPLETED", fontRegular, TextAlignment.LEFT).setBorder(Border.NO_BORDER));

            // Transaction ID
            paymentDetails
                    .addCell(
                            createCell("Transaction ID:", fontRegular, TextAlignment.LEFT).setBorder(Border.NO_BORDER));
            paymentDetails.addCell(
                    createCell("TX" + System.currentTimeMillis(), fontRegular, TextAlignment.LEFT)
                            .setBorder(Border.NO_BORDER));

            document.add(paymentDetails);

            document.add(new Paragraph("\n\n"));

            // Footer
            Paragraph footer = new Paragraph("Thank you for your order!")
                    .setFont(fontBold)
                    .setFontSize(12)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(footer);

            Paragraph contactInfo = new Paragraph("For any inquiries, please contact us at support@medike.com")
                    .setFont(fontRegular)
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(contactInfo);

            // Close the document explicitly
            document.close();
        }

        return filePath;
    }

    private static Cell createCell(String text, PdfFont font, TextAlignment alignment) {
        Cell cell = new Cell();
        cell.add(new Paragraph(text).setFont(font).setFontSize(10));
        cell.setTextAlignment(alignment);
        cell.setPadding(5);
        return cell;
    }

    private static Cell createHeaderCell(String text, PdfFont font) {
        Cell cell = new Cell();
        cell.add(new Paragraph(text).setFont(font).setFontSize(10));
        cell.setTextAlignment(TextAlignment.CENTER);
        cell.setPadding(5);
        cell.setBackgroundColor(new DeviceRgb(220, 220, 220));
        return cell;
    }

    private static String formatCurrency(BigDecimal amount) {
        return NumberFormat.getCurrencyInstance().format(amount);
    }
}