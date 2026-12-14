package com.jaiva.errors.load;

/**
 * Exception for when external libraries do not confirm to annotation rules.
 */
public final class LibraryAnnotationException extends LoadException {
    public LibraryAnnotationException(Class<?> clazz) {
        super(clazz.getCanonicalName() + " does not have the required library annotation .(use @PublicLibrary)");
    }

    public LibraryAnnotationException(String message) {
        super(message);
    }
}
