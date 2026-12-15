package com.jaiva.errors.interp;

import com.jaiva.interpreter.scope.Scope;
import com.jaiva.tokenizer.tokens.specific.TFuncCall;
import com.jaiva.tokenizer.tokens.specific.TVarReassign;
import com.jaiva.tokenizer.tokens.specific.TVarRef;
import com.jaiva.tokenizer.tokens.specific.TVarSwap;
import org.jetbrains.annotations.NotNull;

import java.io.Serial;

/**
 * Exception to throw when the user tries using a symbol that wasn't defined in
 * the current context.
 */
public final class UnknownSymbolException extends InterpreterException {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Constructor to use when we're tryig to use a variable, so we've got a
     * {@link TVarRef} instance
     *
     * @param s The variable reference.
     */
    public UnknownSymbolException(Scope ct, TVarRef s) {
        super(ct, s.getLineNumber(), "Lowkey can't find symbol named " + s.getVarName()
                + " that you used anywhere. It prolly aint in this block's scope fr.");
    }

    /**
     * Constructor used by one of the global functions which can use a string name
     * in place of a variable reference.
     *
     * @param name       The variable name
     * @param lineNumber The line this occured on.
     */
    public UnknownSymbolException(Scope ct, String name, int lineNumber) {
        super(ct, lineNumber, "Lowkey can't find the variable named " + name
                + " that you used anywhere. It prolly aint in this block's scope fr.");
    }

    /**
     * Constructor to use when the variable the user is trying to reassign to (so a
     * {@link TVarReassign}) doesn't exist.
     *
     * @param s The variable reassignment token
     */
    public UnknownSymbolException(Scope ct, TVarReassign s) {
        super(ct, s.getLineNumber(), "Lowkey can't find the symbol named " + s.getName()
                + " that you're trying to reassign anywhere. It prolly aint in this block's scope fr.");
    }

    /**
     * Constructor to use when the function the user is trying to call (so a
     * {@link TFuncCall}), doesn't exist.
     *
     * @param s The function call token.
     */
    public UnknownSymbolException(Scope ct, TFuncCall s) {
        super(ct, s.getLineNumber(), "Lowkey can't find the function named " + s.getFunctionName()
                + " that you used anywhere. It prolly aint in this block's scope fr.");
    }

    public UnknownSymbolException(Scope scope, @NotNull TVarSwap swap, boolean b) {
        super(scope, swap.getLineNumber(),
                "Lowkey can't find the symbol named " +
                        (b? swap.getLeft().getVarName() : swap.getRight().getVarName())
                + " that you are trying to swap with. It prolly aint in this block's scope fr."
        );
    }
}
