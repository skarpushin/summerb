package org.summerb.methodCapturers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.summerb.validation.testDtos.Bean;

class PropertyNameResolverImplTest {

  private final PropertyNameResolverImpl<Bean> f = new PropertyNameResolverImpl<>();

  @Test
  void test_constructor() {
    assertThrows(
        IllegalArgumentException.class, () -> new PropertyNameResolverCachedImpl<Bean>(null));
  }

  @Test
  void test_iae() {
    assertThrows(
        IllegalArgumentException.class,
        () -> PropertyNameResolverImpl.getPropertyNameFromGetterName((Method) null));
    assertThrows(
        IllegalArgumentException.class,
        () -> PropertyNameResolverImpl.getPropertyNameFromGetterName((String) null));

    assertThrows(IllegalArgumentException.class, () -> f.resolve(null));
  }

  @Test
  void test_getPropertyNameFromGetterName() {
    assertEquals("string1", PropertyNameResolverImpl.getPropertyNameFromGetterName("getString1"));
    assertEquals("bValue1", PropertyNameResolverImpl.getPropertyNameFromGetterName("isbValue1"));
    assertEquals(
        "string1", PropertyNameResolverImpl.getPropertyNameFromGetterName(getMethod("getString1")));
    assertThrows(
        IllegalArgumentException.class,
        () -> PropertyNameResolverImpl.getPropertyNameFromGetterName("toString"));
  }

  @Test
  void test_resolve() {
    // valid - get
    assertEquals("iValue1", f.resolve(Bean::getiValue1));
    assertEquals("bValue2", f.resolve(Bean::getbValue2));
    assertEquals("string1", f.resolve(Bean::getString1));

    // valid - is
    assertEquals("bValue1", f.resolve(Bean::isbValue1));
  }

  @Test
  void test_resolve_rejects_arbitrary_lambda() {
    // arbitrary lambda expression resolves to synthetic "lambda$..." method which can't be
    // introspected
    assertThrows(IllegalArgumentException.class, () -> f.resolve(x -> null));

    // ...even when such lambda throws -- resolution is not possible either way
    assertThrows(
        IllegalArgumentException.class,
        () ->
            f.resolve(
                x -> {
                  throw new IllegalStateException("test");
                }));
  }

  @Test
  void test_resolve_rejects_non_getter_names() {
    // method with non-getter name
    assertThrows(IllegalArgumentException.class, () -> f.resolve(Bean::toString));
  }

  @Test
  void test_resolve_allTypes() {
    PropertyNameResolverImpl<RowWithAllTypes> resolver = new PropertyNameResolverImpl<>();
    assertEquals("pBoolean", resolver.resolve(RowWithAllTypes::ispBoolean));
    assertEquals("pByte", resolver.resolve(RowWithAllTypes::getpByte));
    assertEquals("pChar", resolver.resolve(RowWithAllTypes::getpChar));
    assertEquals("pDouble", resolver.resolve(RowWithAllTypes::getpDouble));
    assertEquals("pFloat", resolver.resolve(RowWithAllTypes::getpFloat));
    assertEquals("pInt", resolver.resolve(RowWithAllTypes::getpInt));
    assertEquals("pLong", resolver.resolve(RowWithAllTypes::getpLong));
    assertEquals("pShort", resolver.resolve(RowWithAllTypes::getpShort));

    assertEquals("wBoolean", resolver.resolve(RowWithAllTypes::getwBoolean));
    assertEquals("wByte", resolver.resolve(RowWithAllTypes::getwByte));
    assertEquals("wCharacter", resolver.resolve(RowWithAllTypes::getwCharacter));
    assertEquals("wDouble", resolver.resolve(RowWithAllTypes::getwDouble));
    assertEquals("wFloat", resolver.resolve(RowWithAllTypes::getwFloat));
    assertEquals("wInteger", resolver.resolve(RowWithAllTypes::getwInteger));
    assertEquals("wLong", resolver.resolve(RowWithAllTypes::getwLong));
    assertEquals("wShort", resolver.resolve(RowWithAllTypes::getwShort));
    assertEquals("pString", resolver.resolve(RowWithAllTypes::getpString));
  }

  @Test
  void test_resolve_withCachedImpl() {
    PropertyNameResolverCachedImpl<Bean> cached =
        new PropertyNameResolverCachedImpl<>(new PropertyNameResolverImpl<>());
    assertEquals("string1", cached.resolve(Bean::getString1));
    assertEquals("string1", cached.resolve(Bean::getString1));
    assertEquals("iValue1", cached.resolve(Bean::getiValue1));
  }

  private Method getMethod(String name) {
    for (Method method : Bean.class.getDeclaredMethods()) {
      if (method.getName().equals(name)) {
        return method;
      }
    }
    throw new IllegalArgumentException("Method not found: " + name);
  }
}
