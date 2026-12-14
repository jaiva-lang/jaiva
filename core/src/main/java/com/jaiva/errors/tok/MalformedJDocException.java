package com.jaiva.errors.tok;

/**
 * Exception to throw when invalid Jaiva Documentation is written for a given symbol.
 * It will throw the line number of the symbol with the malformed JDoc as we can never
 * know the line number of a comment.
 */
public final class MalformedJDocException extends TokenizerException {
    private static final long serialVersionUID = 1L;

    /**
     * Exception thrown to indicate a symbol's malformed JDoc
     *
     * @param lineNumber the Line number
     */
    public MalformedJDocException(int lineNumber) {
        super(lineNumber, "This symbol contains invalid JDoc code");
    }

    public MalformedJDocException(int lineNumber, String message) {
        super(lineNumber, message);
    }
}
