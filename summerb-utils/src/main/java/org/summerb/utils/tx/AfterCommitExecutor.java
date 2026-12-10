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

import java.util.concurrent.Executor;

/**
 * Allows postponing actions until after the current transaction is successfully committed. It also
 * implements {@link Executor} so that this bean can be used everywhere an {@link Executor} is
 * expected, i.e. as the executor of a Guava {@code EventBus}.
 *
 * <p>In some cases we need to perform certain actions only after TX is successfully committed. I.e.
 * if we're sending an async event, we need to send it only after data is successfully stored in DB
 * and will be available to other threads and processes.
 *
 * <p>And as the above description suggests, this mechanism will also allow to avoid the other
 * problem: firing an event about data that will never become visible, i.e. in case of an exception
 * and transaction rollback.
 *
 * <p>NOTE: If there is no current transaction open, this will result in immediate execution of the
 * provided runnable.
 *
 * <p>The necessity for such a mechanism was sparked by an issue we had with async data processing.
 * The transaction which saved data had not yet been completed, but we had already dispatched an
 * event via RabbitMQ whose processing started while the transaction was still in progress.
 *
 * <p><b>REQUIRES_NEW requirement</b>: if the postponed runnable performs any DB work, it must be
 * wrapped in a {@code PROPAGATION_REQUIRES_NEW} transaction. Postponed runnables are executed in
 * the afterCommit phase of the just-committed transaction. At that point the original transaction
 * has already been committed and is being completed, therefore any DB work relying on the current
 * transaction (i.e. default {@code PROPAGATION_REQUIRED} semantics) has no valid transaction to
 * participate in: such work either fails, or - worse - is silently lost because it is executed
 * outside of any transaction. Starting a new transaction via {@code REQUIRES_NEW} ensures the
 * runnable's DB work is committed independently and reliably.
 *
 * <p><b>Exception handling</b>: an {@link Exception} thrown by a postponed runnable is logged and
 * swallowed. It will not roll back the (already committed) transaction, will not propagate to the
 * code that committed the transaction, and will not prevent the remaining postponed runnables from
 * being executed. This means failures of postponed runnables are invisible to the caller: if a
 * runnable's failure must be handled somehow (i.e. retried, compensated, reported), that has to be
 * implemented inside the runnable itself. Note that {@link Error}s are not caught and may propagate
 * out of the transaction commit.
 *
 * @author sergeyk
 */
public interface AfterCommitExecutor extends Executor {
  /**
   * Postpone provided runnable until the current transaction is successfully committed. If there is
   * no transaction, runnable will be executed immediately
   *
   * @param runnable action to be postponed
   */
  void postpone(Runnable runnable);

  /**
   * Return (create if it's not yet created) a unique UUID for the current transaction. If there is
   * no transaction, a random UUID will be returned
   *
   * @return UUID of the current transaction
   */
  String getTransactionUuid();

  /** Shortcut for {@link #postpone(Runnable)} */
  @Override
  default void execute(Runnable runnable) {
    postpone(runnable);
  }
}
