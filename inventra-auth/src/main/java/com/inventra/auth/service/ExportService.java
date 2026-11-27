package com.inventra.auth.service;

import com.inventra.auth.dto.ReportDto;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.util.Map;
import java.io.IOException;
import java.util.List;

@Service
public class ExportService {

    public byte[] exportToCsv(ReportDto report) throws IOException {
        StringWriter writer = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader("Report Type", "Generated", "Metric", "Value"))) {
            printer.printRecord(report.getReportType(), report.getGeneratedDate());
            for (Map.Entry<String, Object> entry : report.getDataSummary().entrySet()) {
                printer.printRecord("", "", entry.getKey(), entry.getValue());
            }
        }
        return writer.toString().getBytes();
    }

    public byte[] exportToPdf(ReportDto report) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, out);
            document.open();
            document.add(new Paragraph("Inventra Inventory Report"));
            document.add(new Paragraph("Type: " + report.getReportType()));
            document.add(new Paragraph("Generated: " + report.getGeneratedDate()));
            document.add(new Paragraph("Summary:"));
            report.getDataSummary().forEach((k, v) -> {
                try {
                    document.add(new Paragraph(k + ": " + v));
                } catch (DocumentException e) {
                    // handle exception
                }
            });
            document.add(new Paragraph("Recommendations:"));
            report.getRecommendations().forEach(r -> {
                try {
                    document.add(new Paragraph("• " + r));
                } catch (DocumentException e) {
                    // handle exception
                }
            });
        } catch (DocumentException e) {
            throw new IOException("PDF generation error", e);
        } finally {
            document.close();
        }
        return out.toByteArray();
    }
}

