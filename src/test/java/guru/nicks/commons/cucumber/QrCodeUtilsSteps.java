package guru.nicks.commons.cucumber;

import guru.nicks.commons.cucumber.world.TextWorld;
import guru.nicks.commons.qrcode.utils.QrCodeUtils;

import com.google.zxing.common.BitMatrix;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.RequiredArgsConstructor;

import java.io.ByteArrayOutputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Step definitions for testing {@link QrCodeUtils}: dimension bounds (a memory-exhaustion vector when dimensions come
 * from HTTP requests) and QR matrix / PNG generation within the bounds.
 */
@RequiredArgsConstructor
public class QrCodeUtilsSteps {

    // DI
    private final TextWorld textWorld;

    private BitMatrix generatedMatrix;
    private byte[] generatedPng;

    @When("a QR code matrix for {string} with size {int} by {int} pixels is generated")
    public void whenQrCodeMatrixIsGenerated(String content, int widthPixels, int heightPixels) {
        var throwable = catchThrowable(() ->
                generatedMatrix = QrCodeUtils.generateQrCode(content, widthPixels, heightPixels));
        textWorld.setLastException(throwable);
    }

    @When("a QR code PNG for {string} with size {int} by {int} pixels is generated")
    public void whenQrCodePngIsGenerated(String content, int widthPixels, int heightPixels) {
        var throwable = catchThrowable(() -> {
            var outputStream = new ByteArrayOutputStream();
            QrCodeUtils.generateQrCode(content, widthPixels, heightPixels, outputStream);
            generatedPng = outputStream.toByteArray();
        });
        textWorld.setLastException(throwable);
    }

    @Then("the matrix dimensions should be {int} by {int} pixels")
    public void thenMatrixDimensionsShouldBe(int widthPixels, int heightPixels) {
        assertThat(textWorld.getLastException())
                .as("lastException")
                .isNull();
        assertThat(generatedMatrix)
                .as("generatedMatrix")
                .isNotNull();
        assertThat(generatedMatrix.getWidth())
                .as("matrix width")
                .isEqualTo(widthPixels);
        assertThat(generatedMatrix.getHeight())
                .as("matrix height")
                .isEqualTo(heightPixels);
    }

    @Then("the generated image should be a valid PNG")
    public void thenGeneratedImageShouldBeValidPng() {
        assertThat(textWorld.getLastException())
                .as("lastException")
                .isNull();
        assertThat(generatedPng)
                .as("generatedPng")
                .isNotEmpty();

        // PNG magic number: 137 80 78 71 ('\211PNG')
        assertThat(new byte[]{generatedPng[0], generatedPng[1], generatedPng[2], generatedPng[3]})
                .as("PNG magic number")
                .containsExactly((byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47);
    }

}
