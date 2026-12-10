package org.summerb.validation.errors;

import java.io.Serial;
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

public class MustBeInPast extends ValidationError {
  @Serial private static final long serialVersionUID = 3528806988611023493L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.MUST_BE_IN_PAST;

  /**
   * @deprecated used only for serialization
   */
  public MustBeInPast() {}

  public MustBeInPast(String propertyName) {
    super(propertyName, MESSAGE_CODE);
  }
}
