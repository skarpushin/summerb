package org.summerb.validation.errors;

import java.io.Serial;
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

public class MustContain extends ValidationError {
  @Serial private static final long serialVersionUID = 7300082983786909455L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.MUST_CONTAIN;

  /**
   * @deprecated used only for serialization
   */
  public MustContain() {}

  public MustContain(String propertyName, String subString) {
    super(propertyName, MESSAGE_CODE, subString);
  }
}
