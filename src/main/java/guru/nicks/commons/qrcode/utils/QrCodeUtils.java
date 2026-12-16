package guru.nicks.commons.qrcode.utils;

import am.ik.yavi.meta.ConstraintArguments;
import com.github.auties00.qr.QrTerminal;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import lombok.experimental.UtilityClass;

import java.io.IOException;
import java.io.OutputStream;

import static guru.nicks.commons.validation.dsl.ValiDsl.check;

/**
 * QR code-related utilities.
 */
@UtilityClass
public class QrCodeUtils {

    /**
     * Hard upper bound for QR code dimensions: they sometimes come straight from HTTP requests, and unbounded values
     * (e.g. 100000x100000) would allocate a huge {@link BitMatrix} (plus a buffered image) and OOM the JVM.
     */
    public static final int MAX_DIMENSION_PIXELS = 2000;

    /**
     * Generates a QR code from the given content. The result can then be transformed with {@link MatrixToImageWriter}.
     *
     * @param content      content to encode as QR code
     * @param widthPixels  QR code width, between 1 and {@link #MAX_DIMENSION_PIXELS}
     * @param heightPixels QR code height, between 1 and {@link #MAX_DIMENSION_PIXELS}
     * @throws IllegalArgumentException width or height is out of the allowed range
     */
    public static BitMatrix generateQrCode(String content, int widthPixels, int heightPixels) {
        checkDimensions(widthPixels, heightPixels);

        try {
            return new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, widthPixels, heightPixels);
        } catch (WriterException e) {
            throw new IllegalArgumentException("QR code generation error: " + e.getMessage(), e);
        }
    }

    /**
     * Generates a QR code from the given content and writes it in PNG format to the given stream. Remember to set
     * Content-Type header to {@code image/png}.
     *
     * @param content      content to encode as QR code
     * @param widthPixels  QR code width, between 1 and {@link #MAX_DIMENSION_PIXELS}
     * @param heightPixels QR code height, between 1 and {@link #MAX_DIMENSION_PIXELS}
     * @param outputStream stream to write to
     * @throws IllegalArgumentException width or height is out of the allowed range
     */
    public static void generateQrCode(String content, int widthPixels, int heightPixels, OutputStream outputStream) {
        checkDimensions(widthPixels, heightPixels);

        try {
            MatrixToImageWriter.writeToStream(generateQrCode(content, widthPixels, heightPixels), "PNG", outputStream);
        } catch (IOException e) {
            throw new IllegalArgumentException("Error writing QR code to stream: " + e.getMessage(), e);
        }
    }

    /**
     * Converts bit matrix (such as QR code) to ASCII text. The matrix size should be preferably 20x20; 200x200 causes
     * array index errors for some reason.
     *
     * @param bitMatrix created by {@link #generateQrCode(String, int, int)}
     * @return string with newlines in it
     */
    public static String toAscii(BitMatrix bitMatrix) {
        return QrTerminal.toString(bitMatrix, true);
    }

    @ConstraintArguments
    private static void checkDimensions(int widthPixels, int heightPixels) {
        check(widthPixels, _QrCodeUtilsCheckDimensionsArgumentsMeta.WIDTHPIXELS.name())
                .betweenInclusive(1, MAX_DIMENSION_PIXELS);
        check(heightPixels, _QrCodeUtilsCheckDimensionsArgumentsMeta.HEIGHTPIXELS.name())
                .betweenInclusive(1, MAX_DIMENSION_PIXELS);
    }

}
