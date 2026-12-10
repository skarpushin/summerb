package org.summerb.validation.errors;

import java.io.Serial;
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

public class LengthMustBeGreater extends ValidationError {
  @Serial private static final long serialVersionUID = 6256485543765469657L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.LENGTH_MUST_BE_GREATER;

  /**
   * @deprecated used only for serialization
   */
  public LengthMustBeGreater() {}

  public LengthMustBeGreater(String propertyName, int boundary) {
    super(propertyName, MESSAGE_CODE, boundary);
  }
}
