package com.jaiva.errors.interp;

import com.jaiva.interpreter.scope.Scope;

import java.io.Serial;

/**
 * Exception thrown when something occurs due to a Java implementation failing
 */
public final class ImplementationException extends InterpreterException {

    @Serial
    private static final long serialVersionUID = 1L;

    public ImplementationException(Scope ct, int linNumber, String err) {
        super(ct, linNumber, err + " (This is not the fault of the user.)");
    }
}
