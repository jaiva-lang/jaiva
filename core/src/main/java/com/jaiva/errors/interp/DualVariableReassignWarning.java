package com.jaiva.errors.interp;

import com.jaiva.interpreter.scope.Scope;
import com.jaiva.interpreter.symbol.var.BaseVariable;

import java.io.Serial;

/**
 * Exception to throw to warn the user, about the consequences of setting both
 * the array and scalar value of a variable.
 */
public final class DualVariableReassignWarning extends InterpreterException {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * DualVariableReassignWarning Constructor
     *
     * @param s          The base variable the user is trying to set.
     * @param lineNumber The line number this occured on.
     */
    public DualVariableReassignWarning(Scope ct, BaseVariable s, int lineNumber) {
        // tokenizer.
        super(ct, lineNumber, s.name
                + " has already been defined as either an array or some value. Do not reassign it as vice versa. If you know what you are doing however, place a ~ after the variable name in the declaration.");
    }

}
