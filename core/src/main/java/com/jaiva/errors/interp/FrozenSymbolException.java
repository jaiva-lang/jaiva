package com.jaiva.errors.interp;

import com.jaiva.interpreter.scope.Scope;
import com.jaiva.interpreter.symbol.Symbol;

import java.io.Serial;

/**
 * Exception to throw whenever a user tries to modify a symbol.
 */
public final class FrozenSymbolException extends InterpreterException {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Base error to throw. Use this when you REALLY don't know the symbol instance.
     * This is an esolang but try be as descriptive as possible.
     *
     * @param lineNumber the line number
     */
    public FrozenSymbolException(Scope ct, int lineNumber) {
        super(ct, lineNumber, "You tried to modify a frozen symbol. Don't do that.");
    }

    /**
     * Error to throw when we know the symbol.
     *
     * @param s          The symbol in question
     * @param lineNumber the line number
     */
    public FrozenSymbolException(Scope ct, Symbol s, int lineNumber) {
        super(ct, lineNumber,
                "The symbol \"" + s.name + "\" is lowkey frozen. You can't modify it.");
    }

    /**
     * Error to throw when we know the symbol but not the line number.
     *
     * @param s The symbol in question
     */
    public FrozenSymbolException(Scope ct, Symbol s) {
        super(ct, -1, "The symbol \"" + s.name + "\" is lowkey frozen. You can't modify it.");
    }

    /**
     * Throw this overload when a user tries to modify a global symbol.
     *
     * @param s          The symbol in question
     * @param isGlobal   true
     * @param lineNumber the line number
     */
    public FrozenSymbolException(Scope ct, Symbol s, boolean isGlobal, int lineNumber) {
        super(ct, lineNumber, "Now tell me. How do you try and modify a global symbol? Specifically, \"" + s.name
                + "\". Shame be upon you!");
    }
}
