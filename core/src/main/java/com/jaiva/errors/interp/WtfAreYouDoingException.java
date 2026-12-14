package com.jaiva.errors.interp;

import com.jaiva.interpreter.scope.Scope;

import java.io.Serial;

/**
 * Exception to use for any generic errors which realisitclaly do not need
 * their own class.
 */
public final class WtfAreYouDoingException extends InterpreterException {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Constructor for when the user inputs "foo" into "bar", however "bar" expects
     * "foo" to be a specific type.
     *
     * @param s            The symbol we got
     * @param correctClass The correct class.
     * @param lineNumber   The line number this occured on.
     */
    public WtfAreYouDoingException(Scope ct, Object s, Class<?> correctClass, int lineNumber) {
        super(ct, lineNumber,
                "iwl, that's just straight up the wrong type input. "
                        + "(You entered a " + friendlyName(s.getClass()) + " but i needed a "
                        + friendlyName(correctClass.getSimpleName()) + ")");
    }

    /**
     * Constructor for custom "wtf" errors.
     *
     * @param s          The message to send.
     * @param lineNumber The line it occured at.
     */
    public WtfAreYouDoingException(Scope ct, String s, int lineNumber) {
        super(ct, lineNumber, s);
    }

}
