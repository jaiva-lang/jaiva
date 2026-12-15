package com.jaiva.errors.interp;

import com.jaiva.interpreter.scope.Scope;
import com.jaiva.tokenizer.tokens.specific.TExpression;
import com.jaiva.tokenizer.tokens.specific.TIfStatement;
import com.jaiva.tokenizer.tokens.specific.TWhileLoop;
import com.jaiva.tokenizer.tokens.specific.TokenDefault;

import java.io.Serial;

/**
 * Exception to throw when a {@link TExpression} could not be resolved to a
 * meaningful value.
 */
public final class TExpressionResolutionException extends InterpreterException {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Constructor for when the lhs or rhs of a TStatement doesnt match the type of
     * the entire
     * statement.
     *
     * @param s         The tstatement
     * @param side      "lhs" or "rhs"
     * @param incorrect The .toString() of the Object we received.
     */
    public TExpressionResolutionException(Scope ct, TExpression s, String side,
                                          String incorrect) {
        super(ct, s.getLineNumber(),
                incorrect + " (the " + side + ") in (" + s.getStatement() + ") is not allowed in" +
                        (s.getOp().equals("'") || s.getOp().equals("||") || s.getOp().equals("&&") ? " a logical"
                                : s.getStatementType() == 0 ? " a comparison" : " an arithmetic")
                        + " statement.");
    }

    /**
     * Constrcutor for when when some construct (like an {@link TIfStatement} or
     * {@link TWhileLoop}) expected the input {@link TExpression} to resolve to
     * something like a boolean but it resolved to something else.
     *
     * @param outer    The construct's token which triggered the error.
     * @param s        The {@link TExpression} in question.
     * @param expected What it expected (in string form)
     * @param received What it received (in string form)
     */
    public TExpressionResolutionException(Scope ct, TokenDefault<?> outer, TExpression s,
                                          String expected, String received) {
        super(ct, s.getLineNumber(),
                "i expected (" + s.getStatement() + ") to resolve to a " + expected
                        + ". (I'm pretty sure a " + outer.getName()
                        + " does not take in a" + received + ")");
    }
}
