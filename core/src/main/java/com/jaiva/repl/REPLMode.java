package com.jaiva.repl;

/**
 * REPLMode is an enumeration that represents the mode of the REPL
 * (Read-Eval-Print Loop);
 */
enum REPLMode {
    /**
     * Standard mode of the REPL, where it evaluates and prints the result of the
     * input.
     */
    STANDARD(0),
    /**
     * Mode of the REPL that prints the token representation of the input without
     * evaluating it.
     */
    PRINT_TOKEN(1);

    /**
     * The integer value representing the mode.
     */
    private final int mode;

    /**
     * Constructor for REPLMode.
     *
     * @param mode The integer value representing the mode.
     */
    REPLMode(int mode) {
        this.mode = mode;
    }

    /**
     * Returns the integer value representing the mode.
     *
     * @return The integer value representing the mode.
     */
    public int getMode() {
        return mode;
    }

    /**
     * Converts an integer to the corresponding REPLMode enumeration.
     *
     * @param mode The integer value representing the mode.
     * @return The corresponding REPLMode enumeration.
     */
    public REPLMode toEnum(int mode) {
        for (REPLMode m : REPLMode.values()) {
            if (m.getMode() == mode) {
                return m;
            }
        }
        return STANDARD;
    }
}
