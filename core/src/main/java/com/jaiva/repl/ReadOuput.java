package com.jaiva.repl;

/**
 * ReadOuput is a class that represents the output of the REPL.
 */
class ReadOuput {
    /**
     * The output of the REPL.
     * It can be null if the REPL is in a clean exit state.
     */
    private String output = null;

    /**
     * Parameteried Constructor for ReadOuput.
     *
     * @param output The output of the REPL.
     */
    ReadOuput(String output) {
        this.output = output;
    }

    /**
     * Default Constructor for ReadOuput.
     * It sets the output to null.
     */
    ReadOuput() {
    }

    /**
     * Returns true if the REPL is in a clean exit state.
     *
     * @return true if the REPL is in a clean exit state, false otherwise.
     */
    public boolean isCleanExit() {
        return output == null;
    }

    /**
     * Returns the output of the REPL.
     *
     * @return The output of the REPL.
     */
    public String getOutput() {
        return output;
    }
}
