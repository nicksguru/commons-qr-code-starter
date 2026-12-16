@qr-code
Feature: QrCodeUtils
  QrCodeUtils should reject oversized dimensions before allocating the bit matrix, and generate QR code matrices and
  PNG images within the allowed bounds

  Scenario Outline: Dimensions outside the allowed range are rejected
    When a QR code matrix for "hello" with size <width> by <height> pixels is generated
    Then an exception should be thrown
    And the exception message should contain "<rejectedParameter>"
    Examples:
      | width | height | rejectedParameter |
      | 2001  | 300    | widthPixels       |
      | 300   | 2001   | heightPixels      |
      | 0     | 300    | widthPixels       |
      | 300   | -1     | heightPixels      |

  Scenario: QR code matrix and PNG are generated within bounds
    When a QR code matrix for "hello" with size 300 by 300 pixels is generated
    Then no exception should be thrown
    And the matrix dimensions should be 300 by 300 pixels
    When a QR code PNG for "hello" with size 300 by 300 pixels is generated
    Then no exception should be thrown
    And the generated image should be a valid PNG
