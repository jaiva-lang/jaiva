package com.jaiva.errors.load;

/**
 * Trying to fetch the path or description from the library's symbols.
 */
public final class LibraryMetadataException extends LoadException {
    public LibraryMetadataException(String message, int ln) {
        super("Failed to fetch metadata from library, " + message, ln);
    }
}
