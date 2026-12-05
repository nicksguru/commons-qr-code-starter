# QrCodeUtils

`guru.nicks.commons.qrcode.utils.QrCodeUtils` — module `qr-code-starter`.

Static utility class for generating QR codes with ZXing. Use it to produce a raw `BitMatrix`, a PNG written to any
`OutputStream` (e.g. a servlet response), or terminal-friendly ASCII art.

## Overview

- `generateQrCode(String, int, int)` encodes content into a ZXing `BitMatrix` of the requested pixel size.
- `generateQrCode(String, int, int, OutputStream)` writes the same QR code to a stream in PNG format.
- `toAscii(BitMatrix)` renders a bit matrix as multi-line ASCII text (handy for logs and terminals).
- All methods are static; ZXing `WriterException` / stream `IOException` are wrapped into `IllegalArgumentException`.

## Quick Start

```java
import guru.nicks.commons.qrcode.utils.QrCodeUtils;

import jakarta.servlet.http.HttpServletResponse;

public void writeQrCode(HttpServletResponse response) throws java.io.IOException {
    response.setContentType("image/png");
    QrCodeUtils.generateQrCode("https://example.com/confirm?token=abc123", 250, 250,
            response.getOutputStream());
}
```

## Examples

### PNG to a stream

Encodes the content, converts the matrix to an image and writes it as PNG. Set the `Content-Type` header to
`image/png` when writing to an HTTP response.

```java
import guru.nicks.commons.qrcode.utils.QrCodeUtils;

import java.io.FileOutputStream;
import java.io.OutputStream;

try (OutputStream out = new FileOutputStream("qr.png")) {
    QrCodeUtils.generateQrCode("https://example.com", 300, 300, out);
}
```

### Bit matrix for custom rendering

Use the `BitMatrix` overload when you need the raw matrix — e.g. to write a file, embed into a `BufferedImage`, or
feed another renderer.

```java
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import guru.nicks.commons.qrcode.utils.QrCodeUtils;

import java.nio.file.Path;

BitMatrix matrix = QrCodeUtils.generateQrCode("https://example.com", 300, 300);
MatrixToImageWriter.writeToPath(matrix, "PNG", Path.of("qr.png"));
```

### ASCII output

Renders the matrix with half-block characters, so the result prints well in terminals and logs; the returned string
contains newlines.

```java
import com.google.zxing.common.BitMatrix;
import guru.nicks.commons.qrcode.utils.QrCodeUtils;

BitMatrix matrix = QrCodeUtils.generateQrCode("https://example.com", 20, 20);
System.out.println(QrCodeUtils.toAscii(matrix));
```

## Notes

- **ASCII size limits:** the matrix should preferably be 20x20; per the Javadoc, 200x200 causes array index errors in
  the terminal renderer.
- **Exceptions:** QR encoding failures (`WriterException`) and stream write failures (`IOException`) are rethrown as
  `IllegalArgumentException` with the original cause attached.
- **Static only:** the class is a Lombok `@UtilityClass` — do not instantiate it.

## See Also

- [Module README](../../../../../../README.md)
