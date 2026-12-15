package io.github.trysac.junit_llm_evals;

import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/** Assertions and recorded-fixture replay for prompt evals. */
public final class Evals {
  /** Maximum accepted text length in characters. */
  public static final int MAX_TEXT = 100_000;

  private static final Pattern NON_WORD = Pattern.compile("[^\\p{L}\\p{N}]+");

  private static final int MAX_REGEX = 500;
  private static final Map<String, Pattern> PATTERNS =
      new java.util.concurrent.ConcurrentHashMap<>();

  private Evals() {}

  private static void check(String s) {
    Objects.requireNonNull(s, "text");
    if (s.length() > MAX_TEXT) {
      throw new EvalException("too_large", "text exceeds limit");
    }
  }

  /**
   * Tests that the answer contains the needle.
   *
   * @param answer model answer
   * @param needle expected substring
   * @return true when contained
   */
  public static boolean contains(String answer, String needle) {
    check(answer);
    Objects.requireNonNull(needle, "needle");
    return answer.contains(needle);
  }

  /**
   * Tests that a regex matches somewhere in the answer.
   *
   * @param answer model answer
   * @param regex pattern
   * @return true when found
   */
  public static boolean matches(String answer, String regex) {
    check(answer);
    Objects.requireNonNull(regex, "regex");
    if (regex.length() > MAX_REGEX) {
      throw new EvalException("bad_regex", "regular expression too long");
    }
    try {
      Pattern p = PATTERNS.computeIfAbsent(regex, Pattern::compile);
      return p.matcher(new Deadline(answer, System.nanoTime() + 2_000_000_000L)).find();
    } catch (PatternSyntaxException e) {
      throw new EvalException("bad_regex", "invalid regular expression", e);
    }
  }

  /** CharSequence that aborts matching once a deadline passes. */
  private static final class Deadline implements CharSequence {
    private final String s;
    private final long end;
    private final int from;
    private final int to;

    Deadline(String s, long end) {
      this(s, end, 0, s.length());
    }

    private Deadline(String s, long end, int from, int to) {
      this.s = s;
      this.end = end;
      this.from = from;
      this.to = to;
    }

    @Override
    public int length() {
      return to - from;
    }

    @Override
    public char charAt(int index) {
      if (System.nanoTime() > end) {
        throw new EvalException("regex_timeout", "regular expression took too long");
      }
      return s.charAt(from + index);
    }

    @Override
    public CharSequence subSequence(int a, int b) {
      return new Deadline(s, end, from + a, from + b);
    }

    @Override
    public String toString() {
      return s.substring(from, to);
    }
  }

  /**
   * Validates that the answer is JSON whose top-level object has the given fields and types.
   *
   * @param answer model answer
   * @param schema field name to type: string, number, boolean, array or object
   * @return true when valid
   */
  public static boolean jsonSchema(String answer, Map<String, String> schema) {
    check(answer);
    Objects.requireNonNull(schema, "schema");
    Object v;
    try {
      v = Json.parse(answer);
    } catch (EvalException e) {
      return false;
    }
    if (!(v instanceof Map<?, ?> m)) {
      return false;
    }
    for (Map.Entry<String, String> e : schema.entrySet()) {
      Object f = m.get(e.getKey());
      boolean ok =
          switch (e.getValue()) {
            case "string" -> f instanceof String;
            case "number" -> f instanceof Double;
            case "boolean" -> f instanceof Boolean;
            case "array" -> f instanceof java.util.List;
            case "object" -> f instanceof Map;
            default -> throw new EvalException("bad_schema", "unknown type");
          };
      if (!ok) {
        return false;
      }
    }
    return true;
  }

  /**
   * Loads recorded fixtures from a properties file (case id = answer).
   *
   * @param path fixture file
   * @return fixtures by case id
   */
  public static Map<String, String> loadFixtures(java.nio.file.Path path) {
    java.util.Properties p = new java.util.Properties();
    try (java.io.Reader r = java.nio.file.Files.newBufferedReader(path)) {
      p.load(r);
    } catch (java.io.IOException e) {
      throw new EvalException("fixture_io", "cannot read fixtures", e);
    }
    Map<String, String> out = new TreeMap<>();
    p.forEach((k, v) -> out.put((String) k, (String) v));
    return out;
  }

  /**
   * Runs a suite over recorded fixtures and enforces the pass-rate threshold.
   *
   * @param checks assertion per case id
   * @param fixtures recorded answers
   * @param threshold required pass rate
   * @return the report
   */
  public static String runSuite(
      Map<String, java.util.function.Predicate<String>> checks,
      Map<String, String> fixtures,
      double threshold) {
    Map<String, Boolean> results = new TreeMap<>();
    checks.forEach((id, c) -> results.put(id, c.test(replay(fixtures, id))));
    return report(results, threshold);
  }

  /**
   * Tests the maximum length.
   *
   * @param answer model answer
   * @param max maximum length
   * @return true when within the limit
   */
  public static boolean maxLength(String answer, int max) {
    check(answer);
    if (max < 0) {
      throw new EvalException("bad_limit", "max must not be negative");
    }
    return answer.length() <= max;
  }

  /**
   * Deterministic Jaccard similarity of word sets.
   *
   * @param a first text
   * @param b second text
   * @return similarity in [0, 1]
   */
  public static double similarity(String a, String b) {
    check(a);
    check(b);
    Set<String> x = words(a);
    Set<String> y = words(b);
    if (x.isEmpty() && y.isEmpty()) {
      return 1.0;
    }
    Set<String> inter = new HashSet<>(x);
    inter.retainAll(y);
    Set<String> union = new HashSet<>(x);
    union.addAll(y);
    return (double) inter.size() / union.size();
  }

  private static Set<String> words(String s) {
    Set<String> out = new HashSet<>();
    NON_WORD.splitAsStream(s.toLowerCase(Locale.ROOT)).filter(w -> !w.isEmpty()).forEach(out::add);
    return out;
  }

  /**
   * Replays a recorded answer; never calls a model.
   *
   * @param fixtures recorded answers by case id
   * @param caseId case id
   * @return the recorded answer
   */
  public static String replay(Map<String, String> fixtures, String caseId) {
    Objects.requireNonNull(fixtures, "fixtures");
    String v = fixtures.get(caseId);
    if (v == null) {
      throw new EvalException("missing_fixture", "no recorded fixture for case");
    }
    return v;
  }

  /**
   * Builds a deterministic report and enforces the pass-rate threshold.
   *
   * @param results pass flags by case id, in iteration order
   * @param threshold required pass rate in [0, 1]
   * @return the report text
   */
  public static String report(Map<String, Boolean> results, double threshold) {
    Objects.requireNonNull(results, "results");
    if (threshold < 0 || threshold > 1) {
      throw new EvalException("bad_threshold", "threshold must be within 0..1");
    }
    StringBuilder sb = new StringBuilder();
    int pass = 0;
    for (Map.Entry<String, Boolean> e : new TreeMap<>(results).entrySet()) {
      sb.append(e.getKey()).append(e.getValue() ? ": pass\n" : ": fail\n");
      if (e.getValue()) {
        pass++;
      }
    }
    double rate = results.isEmpty() ? 1.0 : (double) pass / results.size();
    sb.append(String.format(Locale.ROOT, "pass-rate: %.2f", rate));
    if (rate < threshold) {
      throw new EvalException("below_threshold", sb.toString());
    }
    return sb.toString();
  }
}
