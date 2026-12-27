package com.jaiva.interpreter.symbol.var;

import com.jaiva.tokenizer.tokens.specific.TokenDefault;

import java.util.ArrayList;

/**
 * A class that represents a user-defined variable.
 */
public final class DefinedVariable extends BaseVariable {
    /**
     * Constructs a new DefinedVariable instance with the specified name, token,
     * and scalar value.
     *
     * @param name   the name of the variable
     * @param t      the token associated with the variable
     * @param scalar the scalar value of the variable
     */
    DefinedVariable(String name, TokenDefault<?> t, Object scalar) {
        super(name, t, scalar);
    }

    /**
     * Constructs a new DefinedVariable instance with the specified name, token,
     * and array value.
     *
     * @param name the name of the variable
     * @param t    the token associated with the variable
     * @param arr  the array value of the variable
     */
    DefinedVariable(String name, TokenDefault<?> t, ArrayList<Object> arr) {
        super(name, t, arr);
    }
}
