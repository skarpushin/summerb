package org.summerb.validation.errors;

import java.io.Serial;
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

public class MustMatchPattern extends ValidationError {
  @Serial private static final long serialVersionUID = -8383938049591309500L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.MUST_MATCH_PATTERN;

  /**
   * @deprecated used only for serialization
   */
  public MustMatchPattern() {}

  public MustMatchPattern(String propertyName, String messageCode) {
    super(propertyName, messageCode);
  }
}
