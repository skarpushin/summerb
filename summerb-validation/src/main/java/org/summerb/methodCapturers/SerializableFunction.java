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
package org.summerb.methodCapturers;

import java.io.Serializable;
import java.util.function.Function;

/**
 * A {@link Function} which is also {@link Serializable}. Passing method references and lambdas as
 * this type makes the compiler generate them in a way which allows to introspect which method they
 * are referring to via {@code writeReplace()} -- see {@link PropertyNameResolverImpl}
 *
 * <p>NOTE: This type is supposed to be used ONLY for "capturing" method references like {@code
 * SomePojo::getName}. It is NOT supposed to be used for arbitrary functions
 *
 * @author Sergey Karpushin
 * @param <T> the type of the input to the function
 * @param <R> the type of the result of the function
 */
public interface SerializableFunction<T, R> extends Function<T, R>, Serializable {}
