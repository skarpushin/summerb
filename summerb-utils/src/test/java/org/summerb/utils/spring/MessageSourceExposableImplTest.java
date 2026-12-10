/*******************************************************************************
 * Copyright 2015-2025 Sergey Karpushin
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License.  You may obtain a copy
 * of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.  See the
 * License for the specific language governing permissions and limitations under
 * the License.
 ******************************************************************************/
package org.summerb.utils.spring;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class MessageSourceExposableImplTest {
  private static final Locale LOCALE = Locale.US;

  @TempDir Path tempDir;

  @Test
  public void testExpectGetAllMessagesReturnsBundleProperties() throws IOException {
    Files.writeString(bundleFile("messages"), "greeting=Hello", StandardCharsets.UTF_8);
    MessageSourceExposableImpl sut = createMessageSource("messages");

    Properties messages = sut.getAllMessages(LOCALE);

    assertEquals("Hello", messages.getProperty("greeting"));
  }

  @Test
  public void testExpectMessagesLastModifiedEqualsBundleFileMtime() throws IOException {
    Files.writeString(bundleFile("messages"), "greeting=Hello", StandardCharsets.UTF_8);
    MessageSourceExposableImpl sut = createMessageSource("messages");

    sut.getAllMessages(LOCALE);

    assertEquals(
        bundleFile("messages").toFile().lastModified(), sut.getMessagesLastModified(LOCALE));
  }

  @Test
  public void testExpectMessagesLastModifiedChangesWhenBundleFileChanges() throws IOException {
    Files.writeString(bundleFile("messages"), "greeting=Hello", StandardCharsets.UTF_8);
    MessageSourceExposableImpl sut = createMessageSource("messages");
    sut.getAllMessages(LOCALE);
    long mtimeBefore = bundleFile("messages").toFile().lastModified();
    assertEquals(mtimeBefore, sut.getMessagesLastModified(LOCALE));

    Path bundleFile = bundleFile("messages");
    Files.writeString(bundleFile, "greeting=Hello2", StandardCharsets.UTF_8);
    assertTrue(bundleFile.toFile().setLastModified(mtimeBefore + 60000));

    // getAllMessages clears the caches and rebuilds them, so the new mtime must be detected
    sut.getAllMessages(LOCALE);

    assertEquals(mtimeBefore + 60000, sut.getMessagesLastModified(LOCALE));
    assertEquals("Hello2", sut.getAllMessages(LOCALE).getProperty("greeting"));
  }

  @Test
  public void testExpectNonPositiveTimestampWhenBundleFileIsMissing() {
    // NOTE: no bundle file at all -- not merely a missing locale-specific one, because the
    // plain (default) bundle file is always used as a fallback
    MessageSourceExposableImpl sut = createMessageSource("missing-bundle");

    assertTrue(sut.getMessagesLastModified(LOCALE) <= 0);
  }

  private MessageSourceExposableImpl createMessageSource(String bundleName) {
    MessageSourceExposableImpl ret = new MessageSourceExposableImpl();
    ret.setBasename("file:" + tempDir.resolve(bundleName));
    // NOTE: 0 means refresh on every access, so the tests observe the actual file state
    ret.setCacheMillis(0);
    return ret;
  }

  private Path bundleFile(String bundleName) {
    return tempDir.resolve(bundleName + ".properties");
  }
}
