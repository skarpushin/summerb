package org.summerb.validation.errors;

import java.io.Serial;
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

public class MustBeEqualTo extends ValidationError {
  @Serial private static final long serialVersionUID = -3143603791745615037L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.MUST_BE_EQUAL_TO;

  /**
   * @deprecated used only for serialization
   */
  public MustBeEqualTo() {}

  public MustBeEqualTo(String propertyName, Object expectedValue) {
    super(propertyName, MESSAGE_CODE, expectedValue);
  }
}
