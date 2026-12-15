package com.jaiva.errors.interp;

import com.jaiva.interpreter.scope.Scope;
import com.jaiva.tokenizer.tokens.specific.TExpression;

import java.io.Serial;

/*
 * Exception to throw when something goes wrong during a overloaed operator calculation
 */
public final class OverloadedCalcException extends InterpreterException {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Constructor to use when the statement contains an operator which isn't a
     * string operator.
     *
     * @param st The TStatement.
     */
    public OverloadedCalcException(Scope ct, TExpression st) {
        super(ct, st.getLineNumber(),
                st.getStatement() + "A statement contains invalid operations bruv. Not telling u what tho lolol.");
    }

    /**
     * Constructor to use when a string calculation returned an error, such as
     * saying {@code "string" - 10} when the string is only 6 characters long
     *
     * @param s The TStatement.
     * @param e The Exception that got caught.
     */
    public OverloadedCalcException(Scope ct, TExpression s, Exception e) {
        super(ct, s.getLineNumber(),
                e instanceof StringIndexOutOfBoundsException
                        ? "Bro, whatever you did, it's out of the string/array's bounbds. fix it pls 🙏"
                        : "So something parsed to a negative number or you indexed too far? idk man I'm too lazy to finish writing this error.");
    }
}
