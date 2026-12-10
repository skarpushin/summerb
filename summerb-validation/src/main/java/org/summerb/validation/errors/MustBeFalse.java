package org.summerb.validation.errors;

import java.io.Serial;
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

public class MustBeFalse extends ValidationError {
  @Serial private static final long serialVersionUID = 2318205306618490190L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.MUST_BE_FALSE;

  /**
   * @deprecated used only for serialization
   */
  public MustBeFalse() {}

  public MustBeFalse(String propertyName) {
    super(propertyName, MESSAGE_CODE);
  }
}
