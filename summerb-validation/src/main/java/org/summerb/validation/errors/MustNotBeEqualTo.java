package org.summerb.validation.errors;

import java.io.Serial;
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

public class MustNotBeEqualTo extends ValidationError {
  @Serial private static final long serialVersionUID = 255121807437076870L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.MUST_NOT_BE_EQUAL;

  /**
   * @deprecated used only for serialization
   */
  public MustNotBeEqualTo() {}

  public MustNotBeEqualTo(String propertyName, Object value) {
    super(propertyName, MESSAGE_CODE, value);
  }
}
