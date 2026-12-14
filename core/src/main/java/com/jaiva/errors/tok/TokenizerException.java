package com.jaiva.errors.tok;

import com.jaiva.errors.JaivaException;
import io.github.yetnt.utils.builders.AnsiColour;

/**
 * Base Syntax Error Exception.
 */
public abstract sealed class TokenizerException extends JaivaException permits
        MalformedSyntaxException, CatchAllException,
        FileOrDirectoryNotFoundException, MalformedJDocException,
        TypeMismatchException {
    private static final long serialVersionUID = 1L;

    /**
     * Defualt constructor
     * 
     * @param message THe message.
     */
    public TokenizerException(int lineNumber, String message) {
        super(AnsiColour.print(message, AnsiColour.FONT.BOLD, AnsiColour.FONT.ITALIC, AnsiColour.FORE.RED), lineNumber);
    }
}