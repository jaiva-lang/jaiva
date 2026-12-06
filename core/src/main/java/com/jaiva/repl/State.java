package com.jaiva.repl;

/**
 * State is an enumeration that represents the state of the REPL.
 */
enum State {
    /**
     * The REPL is in a state of active execution.
     */
    ACTIVE,
    /**
     * The REPL is in a state of inactive execution.
     */
    INACTIVE,
    /**
     * The REPL is in a state of error execution.
     */
    ERROR,
    /**
     * The REPL is or will soon exit.
     */
    EXIT,
}
