package io.github.trysac.junit_llm_evals;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Tests of {@link Evals}. */
class EvalsTest {

  @Test
  void assertions() {
    assertTrue(Evals.contains("hello world", "world"));
    assertFalse(Evals.contains("hello", "x"));
    assertTrue(Evals.matches("abc123", "\\d+"));
    assertEquals(
        "bad_regex", assertThrows(EvalException.class, () -> Evals.matches("a", "(")).code());
    assertTrue(Evals.maxLength("abc", 3));
    assertFalse(Evals.maxLength("abcd", 3));
    assertThrows(EvalException.class, () -> Evals.maxLength("a", -1));
    assertThrows(EvalException.class, () -> Evals.contains("a".repeat(Evals.MAX_TEXT + 1), "a"));
  }

  @Test
  void schemaAndSuite() {
    Map<String, String> s = Map.of("a", "string", "n", "number");
    assertTrue(Evals.jsonSchema("{\"a\":\"x\",\"n\":1,\"z\":[true,null,{}]}", s));
    assertFalse(Evals.jsonSchema("{\"a\":1,\"n\":1}", s));
    assertFalse(Evals.jsonSchema("{bad", s));
    assertFalse(Evals.jsonSchema("[1]", s));
    assertTrue(
        Evals.jsonSchema(
            "{\"b\":true,\"l\":[],\"o\":{}}", Map.of("b", "boolean", "l", "array", "o", "object")));
    assertThrows(EvalException.class, () -> Evals.jsonSchema("{\"a\":1}", Map.of("a", "x")));
    assertThrows(EvalException.class, () -> Evals.matches("a", "a".repeat(501)));
    Map<String, String> fx = Map.of("c1", "good answer", "c2", "bad");
    Map<String, java.util.function.Predicate<String>> checks = new LinkedHashMap<>();
    checks.put("c1", a -> Evals.contains(a, "good"));
    checks.put("c2", a -> Evals.contains(a, "good"));
    assertEquals("c1: pass\nc2: fail\npass-rate: 0.50", Evals.runSuite(checks, fx, 0.5));
    assertEquals(
        "below_threshold",
        assertThrows(EvalException.class, () -> Evals.runSuite(checks, fx, 1)).code());
    assertThrows(
        EvalException.class,
        () -> Evals.loadFixtures(java.nio.file.Path.of("does-not-exist.properties")));
  }

  @Test
  void similarity() {
    assertEquals(1.0, Evals.similarity("", "!"));
    assertEquals(1.0, Evals.similarity("The Cat", "cat the"));
    assertEquals(0.5, Evals.similarity("a b", "a c b d"));
    assertEquals(0.0, Evals.similarity("a", "b"));
  }

  @Test
  void replayAndReport() {
    Map<String, String> fx = Map.of("c1", "ok");
    assertEquals("ok", Evals.replay(fx, "c1"));
    assertEquals(
        "missing_fixture", assertThrows(EvalException.class, () -> Evals.replay(fx, "c2")).code());
    Map<String, Boolean> r = new LinkedHashMap<>();
    r.put("b", false);
    r.put("a", true);
    assertEquals("a: pass\nb: fail\npass-rate: 0.50", Evals.report(r, 0.5));
    assertEquals(
        "below_threshold", assertThrows(EvalException.class, () -> Evals.report(r, 0.9)).code());
    assertThrows(EvalException.class, () -> Evals.report(r, 2));
    assertEquals("pass-rate: 1.00", Evals.report(Map.of(), 1));
  }
}
