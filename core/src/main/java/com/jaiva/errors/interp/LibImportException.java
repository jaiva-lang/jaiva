package com.jaiva.errors.interp;

import com.jaiva.interpreter.scope.Scope;

import java.io.Serial;

/**
 * Exception thrown on start up if external libraries could not be loaded.
 */
public final class LibImportException extends InterpreterException {

    @Serial
    private static final long serialVersionUID = 1L;

    public LibImportException(Scope ct, String lib) {
        super(ct, -1, "The library " + lib + " could not be imported. yeah neh. (prolly aint ur fault)");
    }
}
