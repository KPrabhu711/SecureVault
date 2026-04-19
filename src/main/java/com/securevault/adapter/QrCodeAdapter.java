package com.securevault.adapter;

public interface QrCodeAdapter {

    byte[] generatePng(String content, int width, int height);

    String toBase64DataUri(String content, int width, int height);
}
