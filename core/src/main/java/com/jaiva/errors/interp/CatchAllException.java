package com.jaiva.errors.interp;

import com.jaiva.interpreter.scope.Scope;

import java.io.Serial;

/**
 * Exception to throw for any "catch all" cases that cannot actually happen but
 * need to have an error thrown as the user can input really anything they want
 * and a switch-case/ if-else chain might not catch it, but the default:/last
 * else block might catch it, then throw this error.
 * <p>
 * Essentialy a fallback exception.
 */
public final class CatchAllException extends InterpreterException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Represents a generic exception that is not expected to occur.
     * This exception is used as a fallback for unexpected errors.
     *
     * @param message    A detailed message describing the error.
     * @param lineNumber The line number where the error occurred.
     */
    public CatchAllException(Scope ct, String message, int lineNumber) {
        super(ct, lineNumber, "This error shouldnt happen... (" + message + ")");
    }
}
