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

import com.google.common.base.Preconditions;
import java.lang.invoke.SerializedLambda;
import java.lang.reflect.Method;

/**
 * Reference impl of {@link PropertyNameResolver} is based on introspection of serializable lambdas:
 * when a method reference like {@code SomePojo::getName} is passed as a {@link
 * SerializableFunction}, the compiler makes it {@link java.io.Serializable} and generates a
 * synthetic {@code writeReplace()} method which can be used to obtain {@link SerializedLambda} and
 * thus the name of the referenced method. No proxies and no bytecode generation are involved.
 *
 * <p>NOTE: Only method references to getters (methods named with either "get" or "is" prefix) are
 * supported. Arbitrary lambda expressions can't be introspected and will be rejected with {@link
 * IllegalArgumentException}
 *
 * @param <T> type of POJO for which the instance of this class will be able to determine names of
 *     properties invoked via getters
 */
public class PropertyNameResolverImpl<T> implements PropertyNameResolver<T> {

  @Override
  public String resolve(SerializableFunction<T, ?> methodReference) {
    Preconditions.checkArgument(methodReference != null, "methodReference required");
    String implMethodName = getImplMethodName(methodReference);
    return getPropertyNameFromGetterName(implMethodName);
  }

  /**
   * Obtain the name of the method referenced by the given method reference or serializable lambda
   */
  protected String getImplMethodName(SerializableFunction<?, ?> methodReference) {
    String implMethodName = getSerializedLambda(methodReference).getImplMethodName();
    if (implMethodName.startsWith("lambda$")) {
      throw new IllegalArgumentException(
          "Only method references like SomePojo::getName are supported, but an arbitrary lambda "
              + "expression was provided (synthetic method: "
              + implMethodName
              + ") which can't be introspected");
    }
    return implMethodName;
  }

  /**
   * Extract the {@link SerializedLambda} behind the given method reference or serializable lambda
   * by reflectively invoking its synthetic {@code writeReplace()} method.
   *
   * <p>It may look suspicious that {@code writeReplace} is a synthetic method: it is not declared
   * in any Java source file and it is not a part of any public API, so it seems like it might be an
   * implementation detail which could be silently removed or changed by a particular JRE/JDK
   * implementation. In fact its existence is required by public specifications of the Java
   * platform, which makes this reflection dependable across implementations and versions:
   *
   * <ul>
   *   <li>JLS 4.9 and 15.27.4 state that when the target type of a lambda expression or method
   *       reference is a functional interface type which is a subtype of {@code
   *       java.io.Serializable} (which is exactly what {@link SerializableFunction} provides), then
   *       "special run-time support for serialization is triggered" and "the resulting object will
   *       automatically be an instance of a serializable class". I.e. making the functional
   *       interface {@link java.io.Serializable} is the documented language mechanism which makes
   *       the compiler generate a serializable lambda
   *   <li>Public Java SE API docs of {@link java.lang.invoke.LambdaMetafactory#altMetafactory} --
   *       which is the bootstrap method that the compiler-generated {@code invokedynamic} call
   *       sites of serializable lambdas refer to -- require that "When FLAG_SERIALIZABLE is set in
   *       flags, the function objects will implement Serializable, and will have a {@code
   *       writeReplace} method that returns an appropriate {@link SerializedLambda}". The docs of
   *       {@link SerializedLambda} likewise address "implementors of serializable lambdas, such as
   *       compilers or language runtime libraries" about ensuring this behavior
   * </ul>
   *
   * <p>As a consequence, any Java SE-compliant runtime implementation (OpenJDK and all of its
   * derivatives like Oracle JDK, Eclipse Temurin, Amazon Corretto, Azul Zulu, Liberica, GraalVM, as
   * well as IBM OpenJ9), starting from Java 8 (2014, when lambdas were introduced) and up through
   * the most recent releases, must generate classes for serializable lambdas and method references
   * with this exact {@code writeReplace} method. It can't be silently removed: it is the mechanism
   * which Java serialization of serializable lambdas (a documented language feature) relies upon,
   * and the quoted contract is verifiably identical in the OpenJDK sources of JDK 8, JDK 17 and the
   * latest JDK releases.
   *
   * <p>Regarding {@code setAccessible(true)}: the generated {@code writeReplace} is private, and
   * reflective access to it is exactly how the JDK's own serialization machinery obtains the
   * serialized form. The lambda class is defined by the same class loader, in the same package and
   * module as the capturing class (i.e. the class where the method reference is written), so in the
   * library's regular classpath usage (unnamed module) the access always succeeds. In a
   * hypothetical strict JPMS setup, where the capturing class belongs to a named module that does
   * not open its packages, it fails fast and is reported as {@link IllegalArgumentException} with
   * an explanatory message.
   */
  protected SerializedLambda getSerializedLambda(SerializableFunction<?, ?> methodReference) {
    try {
      Method writeReplace = methodReference.getClass().getDeclaredMethod("writeReplace");
      writeReplace.setAccessible(true);
      return (SerializedLambda) writeReplace.invoke(methodReference);
    } catch (Exception e) {
      throw new IllegalArgumentException(
          "Failed to introspect method reference "
              + methodReference
              + ". Note: only serializable method references and lambdas are supported",
          e);
    }
  }

  public static String getPropertyNameFromGetterName(Method method) {
    Preconditions.checkArgument(method != null, "Method required");
    return getPropertyNameFromGetterName(method.getName());
  }

  public static String getPropertyNameFromGetterName(String methodName) {
    Preconditions.checkArgument(methodName != null, "methodName required");
    if (methodName.startsWith("get")) {
      return methodName.substring(3, 4).toLowerCase() + methodName.substring(4);
    } else if (methodName.startsWith("is")) {
      return methodName.substring(2, 3).toLowerCase() + methodName.substring(3);
    } else {
      throw new IllegalArgumentException(
          "Method "
              + methodName
              + " does not conform to getters naming convention -- must start with either \"get\" or \"is\"");
    }
  }
}
