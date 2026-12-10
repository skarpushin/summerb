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
package integr.org.summerb.properties.impl.dao.impl;

import static org.junit.jupiter.api.Assertions.*;

import io.zonky.test.db.AutoConfigureEmbeddedDatabase;
import io.zonky.test.db.AutoConfigureEmbeddedDatabase.DatabaseType;
import io.zonky.test.db.AutoConfigureEmbeddedDatabase.RefreshMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.annotation.ProfileValueSourceConfiguration;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;
import org.summerb.properties.PropertiesConfig;
import org.summerb.properties.impl.dao.StringIdAliasDao;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {EmbeddedDbConfig.class, PropertiesConfig.class})
@ProfileValueSourceConfiguration()
@Transactional
@AutoConfigureEmbeddedDatabase(type = DatabaseType.MARIADB, refresh = RefreshMode.BEFORE_CLASS)
public class StringIdAliasDaoImplTest {
  @Autowired
  @Qualifier("appAliasDao")
  protected StringIdAliasDao stringIdAliasDao;

  @Test
  public void testFindAliasName_expectNameWillBeFoundForExistingAlias() {
    // Note: createAliasFor is REQUIRES_NEW, so created rows are committed right away
    // even though the test itself is transactional and will roll back
    String name1 = "StringIdAliasDaoImplTest.findAliasName.existing1";
    String name2 = "StringIdAliasDaoImplTest.findAliasName.existing2";
    stringIdAliasDao.createAliasFor(name1);
    stringIdAliasDao.createAliasFor(name2);

    Long alias1 = stringIdAliasDao.findAliasFor(name1);
    Long alias2 = stringIdAliasDao.findAliasFor(name2);
    assertNotNull(alias1);
    assertNotNull(alias2);
    assertNotEquals(alias1, alias2);

    // Make sure each alias id resolves back to its own name
    assertEquals(name1, stringIdAliasDao.findAliasName(alias1));
    assertEquals(name2, stringIdAliasDao.findAliasName(alias2));
  }

  @Test
  public void testFindAliasName_expectNullForNonExistentAlias() {
    // Safe because the db is refreshed before the class and generated ids are small
    assertNull(stringIdAliasDao.findAliasName(987654321L));
  }
}
