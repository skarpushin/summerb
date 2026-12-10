package org.summerb.validation.errors;

import java.io.Serial;
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

public class MustBeTrue extends ValidationError {
  @Serial private static final long serialVersionUID = 5725044529864502045L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.MUST_BE_TRUE;

  /**
   * @deprecated used only for serialization
   */
  public MustBeTrue() {}

  public MustBeTrue(String propertyName) {
    super(propertyName, MESSAGE_CODE);
  }
}
