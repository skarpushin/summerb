package org.summerb.validation.errors;

import java.io.Serial;
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

public class MustBeInFutureOrPresent extends ValidationError {
  @Serial private static final long serialVersionUID = -2674456739344106167L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.MUST_BE_IN_FUTURE_OR_PRESENT;

  /**
   * @deprecated used only for serialization
   */
  public MustBeInFutureOrPresent() {}

  public MustBeInFutureOrPresent(String propertyName) {
    super(propertyName, MESSAGE_CODE);
  }
}
