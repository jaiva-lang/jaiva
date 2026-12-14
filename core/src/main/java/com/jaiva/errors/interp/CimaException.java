package com.jaiva.errors.interp;

import com.jaiva.interpreter.scope.Scope;
import com.jaiva.tokenizer.tokens.specific.TThrowError;

import java.io.Serial;

/**
 * Exception to use when the user wants to throw an error.
 */
public final class CimaException extends InterpreterException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Default Constructor
     *
     * @param message    The message the user wants to print.
     * @param lineNumber The line number where we can find the {@link TThrowError}
     */
    public CimaException(Scope ct, String message, int lineNumber) {
        super(ct, lineNumber, "Ight. Stopped program. Reason: " + message);
    }
}
