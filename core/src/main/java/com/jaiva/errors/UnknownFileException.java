package com.jaiva.errors;

/**
 * <p>
 * This exception extends {@link JaivaException} and provides additional context
 * such as the file name and the line number where the error occurred.
 * </p>
 *
 * @since 1.0
 */
public final class UnknownFileException extends JaivaException {

    private static final long serialVersionUID = 1L;

    /**
     * Exception thrown when a specified file cannot be found.
     *
     * @param file the name or path of the file that could not be found
     */
    public UnknownFileException(String file) {
        super(file + " cannot be found...", -1);
    }

    public UnknownFileException(String msg, boolean cus) {
        super(msg, -1);
    }
}
