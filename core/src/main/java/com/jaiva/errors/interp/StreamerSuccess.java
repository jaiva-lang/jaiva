package com.jaiva.errors.interp;

import com.jaiva.interpreter.scope.Scope;

import java.io.Serial;

public final class StreamerSuccess extends InterpreterException {
    @Serial
    private static final long serialVersionUID = 1L;

    public StreamerSuccess(String message, int lineNumber, Scope scope) {
        super(scope, lineNumber, message);
    }
}
