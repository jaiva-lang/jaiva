package com.jaiva.errors.interp;

import com.jaiva.interpreter.Primitives;
import com.jaiva.interpreter.scope.Scope;
import com.jaiva.tokenizer.tokens.specific.TFuncCall;

import java.io.Serial;
import java.util.HashMap;

/**
 * Exception to throw when an error happens trying to parse a function call or
 * something related to that.
 */
public final class WeirdAhhFunctionException extends InterpreterException {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * When a function name does not resolve to a string that can actualy be used
     * in the vfs HashMap.
     * <p>
     * (When we parse a {@link TFuncCall}, due to the nature of functional
     * programming, it may have layers in it's name which are a bunch of layered
     * calls or whatever, {@link Primitives} tries to recursively parse this name
     * into something we can use. If we can't get it to a string, we trhow this
     * exception as the vfs {@link HashMap} only uses strings.)
     *
     * @param tFuncCall The weird function in question.
     */
    public WeirdAhhFunctionException(Scope ct, TFuncCall tFuncCall) {
        super(ct, tFuncCall.getLineNumber(),
                tFuncCall.getName() + " could NOT be resolved to a poper function name. Idk what else to tell you zawg");
    }
}
