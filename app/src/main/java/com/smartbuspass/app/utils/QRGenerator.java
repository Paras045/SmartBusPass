package com.smartbuspass.app.utils;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class to generate QR code Bitmaps from pass data.
 */
public class QRGenerator {

    private static final int DEFAULT_SIZE = 512;

    /**
     * Generates a QR code Bitmap for the given content string.
     *
     * @param content The string to encode (e.g. pass ID + user ID)
     * @param size    Width and height of the output Bitmap in pixels
     * @return Bitmap containing the QR code, or null on error
     */
    public static Bitmap generateQR(String content, int size) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.MARGIN, 2);

            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size, hints);

            int width  = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();
            int[] pixels = new int[width * height];

            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    pixels[y * width + x] = bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE;
                }
            }

            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
            return bitmap;

        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Builds the QR content string from pass data.
     * Format: SBP|{passId}|{userId}|{routeId}|{validTo epoch ms}
     */
    public static String buildQRContent(String passId, String userId,
                                        String routeId, long validToMillis) {
        return "SBP|" + passId + "|" + userId + "|" + routeId + "|" + validToMillis;
    }

    /** Generates QR at the default size (512px) */
    public static Bitmap generateQR(String content) {
        return generateQR(content, DEFAULT_SIZE);
    }
}
