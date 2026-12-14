package com.jaiva.errors.load;

import com.jaiva.errors.JaivaException;
import io.github.yetnt.utils.builders.AnsiColour;

/**
 * Generic loading exceptions usually library related where we might or might not have a line number
 */
public sealed class LoadException extends JaivaException permits
        ExportException, InvalidLibraryClassException,
        LibraryAnnotationException, LibraryLikeGetException,
        LibraryMetadataException {
    public LoadException(String message) {
        this(message, -1);
    }
    public LoadException(String message, int lineNumber) {
        super(AnsiColour.print(message, AnsiColour.FONT.BOLD, AnsiColour.FONT.ITALIC, AnsiColour.FORE.BRIGHT_RED), lineNumber);
    }

}
