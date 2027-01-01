package com.jaiva.lang;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * The Keywords class contains a set of predefined string constants
 * that represent various keywords used in JAIVA.
 * @implSpec Again similar to {@link Chars}, this could've also been a simple enum.
 * But I want you to take a nice look at {@link Keywords#IMPORT} and tell me that fits an enum.
 * Go on. I'll wait.
 * @author Lehlogonolo Poole
 */
public class Keywords {
    /**
     * The keyword for the while loop.
     */
    public static final String WHILE = "nikhil";
    /**
     * The keyword for variable declaration.
     */
    public static final String D_VAR = "maak";
    /**
     * The keyword for an if statement.
     */
    public static final String IF = "if";
    /**
     * The keyword for a shorthand if statement.
     */
    public static final String SHORTHAND_IF = "sif";
    /**
     * The keyword for an else statement.
     */
    public static final String ELSE = "mara";
    /**
     * The alternative keyword for {@code false}
     */
    public static final String FALSE = "aowa";
    /**
     * The alternative keyword for {@code true}
     */
    public static final String TRUE = "yebo";
    /**
     * The keyword for a function declaration.
     */
    public static final String D_FUNCTION = "kwenza";
    /**
     * The keyword for a function return statement.
     */
    public static final String RETURN = "khutla";
    /**
     * The keyword for a for loop.
     */
    public static final String FOR = "colonize";
    /**
     * The keyword used in a for-each loop.
     */
    public static final String FOR_EACH = "with";
    /**
     * The keyword for a try block.
     */
    public static final String TRY = "zama zama";
    /**
     * The keyword for a catch block.
     */
    public static final String CATCH = "chaai";
    /**
     * The keyword for throwing an error.
     */
    public static final String THROW = "cima";
    /**
     * The keyword for breaking out of a loop.
     */
    public static final String LC_BREAK = "voetsek";
    /**
     * The keyword for continuing to the next iteration of a loop.
     */
    public static final String LC_CONTINUE = "nevermind";
    /**
     * The keyword for an undefined value.
     */
    public static final String UNDEFINED = "idk";
    /**
     * The keyword for an import statement.
     */
    public static final ArrayList<String> IMPORT = new ArrayList<>(Arrays.asList("tsea", "tšea"));

    /**
     * The keyword used to define the else section in a ternary.
     * This is also used as the fallback case in a cav statement
     */
    public static final String TERNARY = "however";

    /**
     * The keyword to start a switch statement
     */
    public static final String SWITCH = "cav";

    /**
     * The keyword used as a case in a switch statement
     */
    public static final String CASE = "when";

    /*
     * All keywords in JAIVA.
     */
    public static final String[] all = { D_VAR, WHILE, IF, ELSE, FALSE, TRUE, D_FUNCTION, RETURN, FOR,
            TRY, CATCH, THROW, LC_BREAK, LC_CONTINUE, UNDEFINED, IMPORT.getFirst(), IMPORT.getLast(), FOR_EACH, TERNARY, "true", "false",
    SHORTHAND_IF, SWITCH, CASE };

    /**
     * LoopControl is an enum that represents the control flow of a loop.
     */
    public enum LoopControl {
        /**
         * Represents a break statement in a loop.
         */
        BREAK,
        /**
         * Represents a continue statement in a loop.
         */
        CONTINUE
    }
}