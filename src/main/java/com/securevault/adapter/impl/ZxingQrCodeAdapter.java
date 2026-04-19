package com.securevault.adapter.impl;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.securevault.adapter.QrCodeAdapter;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import org.springframework.stereotype.Component;

@Component
public class ZxingQrCodeAdapter implements QrCodeAdapter {

    @Override
    public byte[] generatePng(String content, int width, int height) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, width, height);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", outputStream);
            return outputStream.toByteArray();
        } catch (WriterException | java.io.IOException ex) {
            throw new IllegalStateException("Unable to generate QR code", ex);
        }
    }

    @Override
    public String toBase64DataUri(String content, int width, int height) {
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(generatePng(content, width, height));
    }
}
