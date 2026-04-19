package com.securevault.adapter.impl;

import com.lowagie.text.Document;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfWriter;
import com.securevault.adapter.PdfAdapter;
import com.securevault.dto.CertificateViewDto;
import com.securevault.exception.PdfExportException;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import org.springframework.stereotype.Component;

@Component
public class OpenPdfAdapter implements PdfAdapter {

    @Override
    public byte[] generateCertificatePdf(CertificateViewDto certificate, String qrImageDataUri) {
        try {
            Document document = new Document(new Rectangle(595, 842), 48, 48, 48, 48);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, outputStream);
            document.open();
            document.add(new Paragraph("SecureVault Academic Credential", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22)));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Certificate ID: " + certificate.getCertificateId()));
            document.add(new Paragraph("Student Name: " + certificate.getStudentName()));
            document.add(new Paragraph("Student Identifier: " + certificate.getStudentIdentifier()));
            document.add(new Paragraph("Course Name: " + certificate.getCourseName()));
            document.add(new Paragraph("Institution: " + certificate.getInstitutionName()));
            document.add(new Paragraph("Issue Date: " + certificate.getIssueDate()));
            document.add(new Paragraph("Year Of Issue: " + certificate.getYearOfIssue()));
            document.add(new Paragraph("Status: " + certificate.getStatus().name()));
            if (certificate.getRevokeReason() != null) {
                document.add(new Paragraph("Revocation Reason: " + certificate.getRevokeReason()));
            }
            document.add(new Paragraph("Integrity Note: This certificate is protected using SHA-256 hashing and RSA-based digital signing."));
            document.add(new Paragraph(" "));
            byte[] qr = Base64.getDecoder().decode(qrImageDataUri.substring(qrImageDataUri.indexOf(',') + 1));
            Image qrImage = Image.getInstance(qr);
            qrImage.scaleAbsolute(140, 140);
            document.add(qrImage);
            document.close();
            return outputStream.toByteArray();
        } catch (Exception ex) {
            throw new PdfExportException("Unable to export certificate as PDF", ex);
        }
    }
}
