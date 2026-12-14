package com.jaiva.errors.interp;

import com.jaiva.errors.Warnings;
import com.jaiva.interpreter.scope.Scope;

import java.io.Serial;

/**
 * Exception thrown if the current scope is not allowed to print warnings.
 * This is used by {@link Warnings} to throw errors instead of print.
 */
public final class NoWarningsException extends InterpreterException {

    @Serial
    private static final long serialVersionUID = 1L;

    public NoWarningsException(Scope ct, int linNumber, String err) {
        super(ct, linNumber, err);
    }
}
