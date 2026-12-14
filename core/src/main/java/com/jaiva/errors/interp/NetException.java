package com.jaiva.errors.interp;

import com.jaiva.interpreter.scope.Scope;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

/**
 * Net related
 */
public final class NetException extends InterpreterException {
    public NetException(Scope ct, int lineNumber, @NotNull IOException ioException) {
        super(ct, lineNumber, ioException.getMessage());
    }
}
