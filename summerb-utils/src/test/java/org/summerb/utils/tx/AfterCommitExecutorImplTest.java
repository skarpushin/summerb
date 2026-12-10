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
package org.summerb.utils.tx;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Tests drive {@link TransactionSynchronizationManager} directly: {@code initSynchronization} opens
 * an artificial transaction scope, and the registered {@link TransactionSynchronization} is invoked
 * manually to emulate commit/rollback the same way {@code AbstractPlatformTransactionManager} does.
 * Resource unbinding/rebinding is used to emulate a nested {@code REQUIRES_NEW} transaction, the
 * same way transaction suspend/resume does.
 */
public class AfterCommitExecutorImplTest {
  private final AfterCommitExecutorImpl executor = new AfterCommitExecutorImpl();

  @AfterEach
  public void tearDown() {
    // NOTE: TSM.clear() resets synchronizations but not the resource map, so resources
    // bound by a previous test would leak into the next one unless unbound explicitly.
    // Keys are snapshotted because unbindResourceIfPossible mutates the resource map
    new ArrayList<>(TransactionSynchronizationManager.getResourceMap().keySet())
        .forEach(TransactionSynchronizationManager::unbindResourceIfPossible);
    TransactionSynchronizationManager.clear();
  }

  @Test
  public void testExpectRunnableExecutedImmediatelyWhenNoTransactionIsActive() {
    List<String> executed = new ArrayList<>();

    executor.postpone(() -> executed.add("r1"));
    executor.execute(() -> executed.add("r2"));

    assertEquals(List.of("r1", "r2"), executed);
  }

  @Test
  public void testExpectPostponedRunnablesExecutedOnCommitInOrder() {
    List<String> executed = new ArrayList<>();
    TransactionSynchronizationManager.initSynchronization();

    executor.postpone(() -> executed.add("r1"));
    executor.postpone(() -> executed.add("r2"));
    assertEquals(List.of(), executed);

    List<TransactionSynchronization> synchronizations =
        TransactionSynchronizationManager.getSynchronizations();
    assertEquals(1, synchronizations.size());

    synchronizations.get(0).afterCommit();
    assertEquals(List.of("r1", "r2"), executed);

    // Second afterCommit must not run already drained runnables again
    synchronizations.get(0).afterCommit();
    assertEquals(List.of("r1", "r2"), executed);
  }

  @Test
  public void testExpectPostponedRunnablesNotExecutedOnRollbackAndStateCleanedUp() {
    List<String> executed = new ArrayList<>();
    TransactionSynchronizationManager.initSynchronization();

    executor.postpone(() -> executed.add("r1"));
    List<TransactionSynchronization> firstTxSyncs =
        TransactionSynchronizationManager.getSynchronizations();

    firstTxSyncs.get(0).afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
    assertEquals(List.of(), executed);
    assertNull(TransactionSynchronizationManager.getResource(AfterCommitExecutorImpl.SYNC_KEY));

    // State must be cleaned up: a new transaction gets its own fresh synchronization
    TransactionSynchronizationManager.clearSynchronization();
    TransactionSynchronizationManager.initSynchronization();
    executor.postpone(() -> executed.add("r2"));
    List<TransactionSynchronization> secondTxSyncs =
        TransactionSynchronizationManager.getSynchronizations();

    assertEquals(1, secondTxSyncs.size());
    assertNotSame(firstTxSyncs.get(0), secondTxSyncs.get(0));

    secondTxSyncs.get(0).afterCommit();
    assertEquals(List.of("r2"), executed);
  }

  @Test
  public void testExpectExceptionInOneRunnableDoesNotStopOthers() {
    List<String> executed = new ArrayList<>();
    TransactionSynchronizationManager.initSynchronization();

    executor.postpone(
        () -> {
          throw new IllegalStateException("BOOM");
        });
    executor.postpone(() -> executed.add("r2"));

    assertDoesNotThrow(
        () -> TransactionSynchronizationManager.getSynchronizations().get(0).afterCommit());
    assertEquals(List.of("r2"), executed);
  }

  @Test
  public void testExpectNestedTransactionRunnablesAreIsolated() {
    List<String> executed = new ArrayList<>();
    TransactionSynchronizationManager.initSynchronization();

    String outerUuid = executor.getTransactionUuid();
    executor.postpone(() -> executed.add("outer"));
    TransactionSynchronization outerSync =
        TransactionSynchronizationManager.getSynchronizations().get(0);

    // Simulate inner REQUIRES_NEW transaction: suspend outer transaction state
    Object outerResource =
        TransactionSynchronizationManager.unbindResource(AfterCommitExecutorImpl.SYNC_KEY);
    TransactionSynchronizationManager.clearSynchronization();
    TransactionSynchronizationManager.initSynchronization();

    String innerUuid = executor.getTransactionUuid();
    assertNotEquals(outerUuid, innerUuid);
    executor.postpone(() -> executed.add("inner"));

    // Inner commit runs only the inner runnable
    List<TransactionSynchronization> innerTxSyncs =
        TransactionSynchronizationManager.getSynchronizations();
    assertEquals(1, innerTxSyncs.size());
    innerTxSyncs.get(0).afterCommit();
    assertEquals(List.of("inner"), executed);
    innerTxSyncs.get(0).afterCompletion(TransactionSynchronization.STATUS_COMMITTED);
    TransactionSynchronizationManager.clearSynchronization();

    // Resume outer transaction: its runnable is still postponed, uuid is still the same
    TransactionSynchronizationManager.bindResource(AfterCommitExecutorImpl.SYNC_KEY, outerResource);
    TransactionSynchronizationManager.initSynchronization();
    TransactionSynchronizationManager.registerSynchronization(outerSync);
    assertEquals(outerUuid, executor.getTransactionUuid());

    outerSync.afterCommit();
    assertEquals(List.of("inner", "outer"), executed);
    outerSync.afterCompletion(TransactionSynchronization.STATUS_COMMITTED);
  }

  @Test
  public void testExpectTransactionUuidStableWithinTransactionAndRandomOutside() {
    String uuidBeforeTx = executor.getTransactionUuid();
    String uuidBeforeTx2 = executor.getTransactionUuid();
    assertNotEquals(uuidBeforeTx, uuidBeforeTx2);

    TransactionSynchronizationManager.initSynchronization();
    String uuidInTx = executor.getTransactionUuid();
    assertEquals(uuidInTx, executor.getTransactionUuid());
    assertNotEquals(uuidBeforeTx, uuidInTx);

    // The next transaction gets a new uuid
    TransactionSynchronizationManager.getSynchronizations()
        .get(0)
        .afterCompletion(TransactionSynchronization.STATUS_COMMITTED);
    TransactionSynchronizationManager.clearSynchronization();
    TransactionSynchronizationManager.initSynchronization();

    assertNotEquals(uuidInTx, executor.getTransactionUuid());
  }
}
