package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.tokenizer.tokens.TAtomicValue;
import com.jaiva.tokenizer.tokens.TConditional;
import com.jaiva.tokenizer.tokens.Token;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * Represents a ternary expression such as
 * {@code condition => expr1 however expr2}
 */
public final class TTernary extends TokenDefault<TTernary> implements TAtomicValue, TConditional {
    /**
     * The condition of the ternary expression.
     */
    private final Object condition;
    /**
     * The expression if the condition is true.
     */
    private final Object trueExpr;
    /**
     * The expression if the condition is false.
     */
    private final Object falseExpr;

    /**
     * Constructor for TTernary
     *
     * @param condition The condition of the ternary expression.
     * @param trueExpr  The expression if the condition is true.
     * @param falseExpr The expression if the condition is false.
     * @param ln        The line number.
     */
    public TTernary(Object condition, Object trueExpr, Object falseExpr, int ln) throws JaivaException {
        super("TTernary", ln);
        this.condition = condition;
        this.trueExpr = trueExpr;
        this.falseExpr = falseExpr;
        json();
    }

    public void json() throws JaivaException {
        json.set("condition", condition);
        json.set("trueExpr", trueExpr);
        json.set("falseExpr", falseExpr);
    }

    /**
     * Converts this token to the default {@link Token}
     *
     * @return {@link Token} with a T value of {@link TTernary}
     */
    @NotNull
    @Contract("->new")
    public Token<TTernary> toToken() {
        return new Token<>(this);
    }

    @Override
    public Object getConditionToken() {
        return condition;
    }

    public Object getCondition() {
        return condition;
    }

    public Object getTrueExpr() {
        return trueExpr;
    }

    public Object getFalseExpr() {
        return falseExpr;
    }

}
