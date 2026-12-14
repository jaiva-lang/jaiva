package com.jaiva.errors.tok;

/**
 * Exception to throw when we received malformed input.
 */
public final class MalformedSyntaxException extends TokenizerException {
    private static final long serialVersionUID = 1L;

    /**
     * Constructor to use with a custom message.
     *
     * @param message    The message.
     * @param lineNumber The line this error occured on.
     */
    public MalformedSyntaxException(String message, int lineNumber) {
        super(lineNumber, message);
    }
}
