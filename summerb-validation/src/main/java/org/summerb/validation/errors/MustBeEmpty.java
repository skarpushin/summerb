package org.summerb.validation.errors;

import java.io.Serial;
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

public class MustBeEmpty extends ValidationError {
  @Serial private static final long serialVersionUID = 7898423826957092069L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.MUST_BE_EMPTY;

  /**
   * @deprecated used only for serialization
   */
  public MustBeEmpty() {}

  public MustBeEmpty(String propertyName) {
    super(propertyName, MESSAGE_CODE);
  }
}
