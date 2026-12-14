package com.jaiva.errors.load;

/**
 * Trying to fetch the path or description from the library's symbols.
 */
public final class LibraryLikeGetException extends LoadException {
    public LibraryLikeGetException(String message) {
        super(message);
    }
}
