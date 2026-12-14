package com.jaiva.errors.interp;

import com.jaiva.interpreter.scope.Scope;
import io.github.yetnt.utils.builders.AnsiColour;

/**
 * Exception thrown when an exception is thrown by either the tokenizer or interpreter while its trying
 * to parse an import. The inner exception is wrapped by this exception so the user still gets
 * nice output.
 */
public final class TseaException extends InterpreterException {
    public TseaException(Scope ct, int lineNumber, Exception exception) {
        this(ct, lineNumber, "Couldn't import symbols! " +
                AnsiColour.print("(" + AnsiColour.remove(exception.getMessage()) + ")", AnsiColour.FONT.UNDERLINE)
        );
    }

    public TseaException(Scope ct, int lineNumber, String msg) {
        super(ct, lineNumber, msg);
    }
}
