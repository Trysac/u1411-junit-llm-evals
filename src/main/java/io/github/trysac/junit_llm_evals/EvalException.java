package io.github.trysac.junit_llm_evals;

/** Base error of this library with a stable machine-readable code. */
public final class EvalException extends IllegalArgumentException {
  private static final long serialVersionUID = 1L;

  private final String code;

  /**
   * Creates the error.
   *
   * @param code stable machine-readable code
   * @param message human-readable message
   */
  public EvalException(String code, String message) {
    super(message);
    this.code = code;
  }

  /**
   * Creates the error with a cause.
   *
   * @param code stable machine-readable code
   * @param message human-readable message
   * @param cause the underlying cause
   */
  public EvalException(String code, String message, Throwable cause) {
    super(message, cause);
    this.code = code;
  }

  /**
   * Returns the stable code.
   *
   * @return the code
   */
  public String code() {
    return code;
  }
}
