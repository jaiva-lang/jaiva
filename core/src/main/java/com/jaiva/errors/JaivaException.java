package com.jaiva.errors;

import com.jaiva.interpreter.scope.Scope;
import com.jaiva.interpreter.runtime.IConfig;
import io.github.yetnt.utils.builders.AnsiColour;

import java.util.ArrayList;

/**
 * Base class for any exceptions we run into while trying to parse or run jaiva
 * code.
 */
public abstract class JaivaException extends Exception {
    private static final long serialVersionUID = 1L;
    private final String rawMessage;
    private int lineNumber;

    /**
     * Constructor for child classes that extend of JaivaException to print with a
     * line number.
     * 
     * @param message    The mesage you wanna send.
     * @param lineNumber the line number
     */
    public JaivaException(String message, int lineNumber) {
        super(AnsiColour.print("[line " + lineNumber + "]", AnsiColour.FONT.UNDERLINE, AnsiColour.FONT.BOLD, AnsiColour.BACK.BRIGHT_BLACK)+" " + message);
        this.rawMessage = "[line " + lineNumber + "]" + " " +message;
        this.lineNumber = lineNumber;
    }


    public int getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    public JaivaException(String message) {
        super(AnsiColour.print(message, AnsiColour.FORE.RED, AnsiColour.FONT.ITALIC));
        this.rawMessage = message;
        this.lineNumber = -1;
    }

    /**
     * Retrieves the message without Console colouring
     * @return The message
     */
    public String getRawMessage() {
        return rawMessage;
    }

}
