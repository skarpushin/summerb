package org.summerb.validation.errors;

import java.io.Serial;
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

public class MustNotStartWith extends ValidationError {
  @Serial private static final long serialVersionUID = 627529742498471905L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.MUST_NOT_START_WITH;

  /**
   * @deprecated used only for serialization
   */
  public MustNotStartWith() {}

  public MustNotStartWith(String propertyName, String subString) {
    super(propertyName, MESSAGE_CODE, subString);
  }
}
