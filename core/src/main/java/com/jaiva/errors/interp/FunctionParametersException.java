package com.jaiva.errors.interp;

import com.jaiva.interpreter.scope.Scope;
import com.jaiva.interpreter.symbol.fn.BaseFunction;
import com.jaiva.tokenizer.tokens.specific.TFunction;

import java.io.Serial;

/**
 * Exception to throw when a function's expected amount of parameters doesn't
 * match the amount we receive.
 */
public final class FunctionParametersException extends InterpreterException {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Overload for too many or too little parameters (When it does accept
     * parameters)
     *
     * @param s          base function instance
     * @param amtGiven   the amount of parameters they gave.
     * @param lineNumber the line number this happened on
     */

    public FunctionParametersException(Scope ct, BaseFunction s, int amtGiven, int lineNumber) {
        super(ct, lineNumber, s.name + "() only needs " + ((TFunction) s.token).getArgs().size()
                + " parameter" + (amtGiven == 1 ? "" : "s") + ", and your goofy ahh gave " + amtGiven
                + ". ☠️");
    }

    /**
     * Overload when a function expects a specific amount of parameters
     *
     * @param s           base function instance
     * @param amtGiven    the amount of parameters they gave.
     * @param amtRequired the amount of parameters required
     * @param lineNumber  the line number this happened on
     */

    public FunctionParametersException(Scope ct, BaseFunction s, int amtGiven, int amtRequired, int lineNumber) {
        super(ct, lineNumber, s.name + "() needs " + amtRequired
                + " parameter" + (amtRequired == 1 ? "" : "s") + ", and your goofy ahh gave " + amtGiven
                + ". ☠️");
    }

    /**
     * Constructor for when a function takes no input
     *
     * @param s          Base function instance
     * @param lineNumber the line number this happened on
     */
    public FunctionParametersException(Scope ct, BaseFunction s, int lineNumber) {
        super(ct, lineNumber, s.name + "() takes no input, why did you give it input??");
    }

    /**
     * Exception thrown when a required parameter for a function is not defined or
     * is set to an invalid value.
     *
     * @param s          The function where the parameter is missing or invalid.
     * @param nthParam   The position converted to a string.
     * @param lineNumber The line number in the source code where the exception
     *                   occurred.
     */
    public FunctionParametersException(Scope ct, BaseFunction s, String nthParam, int lineNumber) {
        super(ct, lineNumber, "The " + nthParam + (nthParam.endsWith("1") ? "st"
                : nthParam.endsWith("2") ? "nd" : nthParam.endsWith("3") ? "rd" : "") + " parameter in " + s.name
                + "() is required. (Either you didn't set it or set it to idk)");
    }

    /**
     * Exception thrown when a function is called with an invalid parameter type.
     *
     * @param s          The function where the parameter is invalid.
     * @param nthParam   The position of the parameter in the function call.
     * @param param      The parameter that was passed in.
     * @param expected   The expected class of the paramter
     * @param lineNumber The line number in the source code where the exception
     *                   occurred.
     */
    public FunctionParametersException(Scope ct, BaseFunction s, String nthParam, Object param,
                                       Class<?> expected,
                                       int lineNumber) {
        super(ct, lineNumber, "The " + nthParam + (nthParam.endsWith("1") ? "st"
                : nthParam.endsWith("2") ? "nd" : nthParam.endsWith("3") ? "rd" : "th") + " parameter in " + s.name
                + "() is required to be a " + friendlyName(expected) + ", but you gave me a "
                + (param == null ? "null?" : friendlyName(param.getClass())) + ". Wtf bro.");
    }
}
