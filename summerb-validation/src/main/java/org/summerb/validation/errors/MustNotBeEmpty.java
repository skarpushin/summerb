package org.summerb.validation.errors;

import java.io.Serial;
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

public class MustNotBeEmpty extends ValidationError {
  @Serial private static final long serialVersionUID = 5282624254203784866L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.MUST_NOT_BE_EMPTY;

  /**
   * @deprecated used only for serialization
   */
  public MustNotBeEmpty() {}

  public MustNotBeEmpty(String propertyName) {
    super(propertyName, MESSAGE_CODE);
  }
}
