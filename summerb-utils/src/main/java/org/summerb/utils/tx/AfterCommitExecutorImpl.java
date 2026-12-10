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

import java.util.LinkedList;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Implementation of {@link AfterCommitExecutor} based on binding state to the current transaction
 * via {@link TransactionSynchronizationManager}. Unlike the request-scoped implementations used
 * before, this class is safe to instantiate as a singleton: all state is bound to the current
 * transaction and cleaned up in the afterCompletion phase, no matter if transaction was committed
 * or rolled back.
 *
 * <p>Nested transactions (i.e. started via {@code PROPAGATION_REQUIRES_NEW}) are supported: each
 * transaction gets its own synchronization instance and, therefore, its own list of postponed
 * runnables. Runnables postponed in the inner transaction are executed when the inner transaction
 * commits, runnables postponed in the outer transaction remain postponed until the outer
 * transaction commits.
 *
 * <p>Note: postponed runnables are executed synchronously in the thread which commits the
 * transaction. See {@link AfterCommitExecutor} javadoc for the implications and requirements.
 *
 * @author sergeyk
 */
public class AfterCommitExecutorImpl implements AfterCommitExecutor {
  protected static final Logger log = LoggerFactory.getLogger(AfterCommitExecutorImpl.class);

  // Key for binding the synchronization instance to the transaction context
  static final Object SYNC_KEY = new Object();

  public AfterCommitExecutorImpl() {}

  @Override
  public void postpone(Runnable runnable) {
    if (!TransactionSynchronizationManager.isSynchronizationActive()) {
      log.debug(
          "Transaction synchronization is NOT ACTIVE. Executing runnable right now {}", runnable);
      safeRun(runnable);
      return;
    }

    TransactionSynchronizationImpl syncBlock = getOrCreateTransactionSynchronization();

    log.debug("Postponing runnable to run after commit: {}", runnable);

    // Add the current runnable to the list
    syncBlock.runnables.add(runnable);
  }

  private TransactionSynchronizationImpl getOrCreateTransactionSynchronization() {
    // 1. Get or initialize the collection of runnables for the current transaction
    TransactionSynchronizationImpl sync =
        (TransactionSynchronizationImpl) TransactionSynchronizationManager.getResource(SYNC_KEY);
    if (sync == null) {
      sync = new TransactionSynchronizationImpl();
      TransactionSynchronizationManager.bindResource(SYNC_KEY, sync);

      // 2. Register a SINGLE synchronization for the entire transaction
      TransactionSynchronizationManager.registerSynchronization(sync);
    }
    return sync;
  }

  @Override
  public String getTransactionUuid() {
    if (!TransactionSynchronizationManager.isSynchronizationActive()) {
      return buildTransactionId();
    }

    return getOrCreateTransactionSynchronization().txUuid;
  }

  public static String buildTransactionId() {
    return UUID.randomUUID().toString();
  }

  static class TransactionSynchronizationImpl implements TransactionSynchronization {
    final String txUuid = buildTransactionId();
    final LinkedList<Runnable> runnables = new LinkedList<>();

    @Override
    public void afterCommit() {
      if (runnables.isEmpty()) {
        return;
      }

      log.debug("Transaction successfully committed, executing runnables #{}", runnables.size());

      // Execute all postponed runnables. NOTE: runnables are drained from the list, so that
      // if a runnable will postpone another runnable, it will also get executed here
      Runnable runnable;
      while ((runnable = runnables.pollFirst()) != null) {
        log.debug("Executing runnable after TX commit {}", runnable);
        safeRun(runnable);
      }
    }

    @Override
    public void afterCompletion(int status) {
      // 3. Cleanup: This happens after all afterCommit hooks,
      // regardless of success or failure
      TransactionSynchronizationManager.unbindResourceIfPossible(SYNC_KEY);

      if (log.isDebugEnabled()) {
        String result = status == STATUS_COMMITTED ? "COMMITTED" : "ROLLED_BACK";
        log.debug("Transaction completed with status {}", result);
      }
    }
  }

  protected static void safeRun(Runnable runnable) {
    try {
      runnable.run();
    } catch (Throwable e) {
      log.error("Failed to execute postponed runnable {}", runnable, e);
    }
  }
}
