package org.summerb.validation.errors;

import java.io.Serial;
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

public class MustHaveText extends ValidationError {
  @Serial private static final long serialVersionUID = 8910920019747001781L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.MUST_HAVE_TEXT;

  /**
   * @deprecated used only for serialization
   */
  public MustHaveText() {}

  public MustHaveText(String propertyName) {
    super(propertyName, MESSAGE_CODE);
  }
}
