package com.jaiva.errors.interp;

import com.jaiva.interpreter.scope.Scope;

import java.io.Serial;

/**
 * Exception thrown when symbol modifiers are mutally exclusive but are used together anyway
 */
public final class SymbolModifiersException extends InterpreterException {

    @Serial
    private static final long serialVersionUID = 1L;

    public SymbolModifiersException(Scope ct, int lineNumber, String mod1, String mod2) {
        super(ct, lineNumber, "The modifiers \"" + mod1 + "\" and \"" + mod2 + "\" are mutually excluse bro. u cant use em together.");
    }
}
