package com.jaiva.errors.tok;

import com.jaiva.tokenizer.tokens.specific.TIfStatement;

/**
 * Exception to throw when (via type inference) expect the type of some
 * expression or whatever to be a specific type, but it doesnt resolve to that.
 * An example would be the statement {@code if (10 + 3 / 5 = 2)} gets inferred
 * as a boolean as we have a boolean operation. Where is {@code if (10 + 3)}
 * would error as {@link TIfStatement} needs a boolean.
 */
public final class TypeMismatchException extends TokenizerException {

    private static final long serialVersionUID = 1L;

    /**
     * Exception thrown to indicate a type mismatch error in the code.
     *
     * @param message    A detailed message describing the type mismatch error.
     * @param lineNumber The line number in the source code where the error
     *                   occurred.
     */
    public TypeMismatchException(String message, int lineNumber) {
        super(lineNumber, message);
    }
}
