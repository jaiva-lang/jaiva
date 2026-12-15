package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.tokenizer.tokens.*;
import com.jaiva.tokenizer.tokens.metadata.CodeRegion;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a for loop, both with an iterator and a condition
 * {@code colonize i <- 0 | i < 10 | + -> ... <~} and a for each loop which
 * iterates over arrays {@code colonize el with array -> ... <~}
 */
public final class TForLoop extends TokenDefault<TForLoop> implements TConstruct, TConditional {
    /**
     * The variable used in the for loop.
     */
    private TokenDefault variable;
    /**
     * The array variable used in the for loop.
     */
    @Nullable
    private TVarRef array;
    /**
     * The condition of the for loop.
     */
    private Object condition;
    /**
     * The increment of the for loop.
     */
    @Nullable
    private Object increment;
    /**
     * The body of the for loop.
     */
    private CodeRegion body;

    /**
     * Constructor for TForLoop (for iterators)
     *
     * @param variable  The variable used in the for loop.
     * @param condition The condition of the for loop.
     * @param increment The increment of the for loop.
     * @param body      The body of the for loop.
     * @param ln        The line number.
     */
    public TForLoop(TokenDefault variable, Object condition, @NotNull Object increment, CodeRegion body, int ln) throws JaivaException {
        super("TForLoop", ln);
        this.variable = variable;
        this.condition = condition;
        this.increment = increment;
        this.body = body;
        json();
    }

    /**
     * Constructor for TForLoop (for each loop)
     *
     * @param variable The variable used in the for loop.
     * @param array    The array variable used in the for loop.
     * @param body     The body of the for loop.
     * @param ln       The line number.
     */
    public TForLoop(TokenDefault variable, @NotNull TVarRef array, CodeRegion body, int ln) throws JaivaException {
        super("TForLoop", ln);
        this.variable = variable;
        this.array = array;
        this.body = body;
        json();
    }

    public void json() throws JaivaException {
        json.set("variable", variable);
        json.nullSet("arrayVariable", array);
        json.set("condition", condition);
        json.nullSet("increment", increment);
        json.set("body", body);
    }

    /**
     * Converts this token to the default {@link Token}
     *
     * @return {@link Token} with a T value of {@link TForLoop}
     */
    @NotNull
    @Contract("->new")
    public Token<TForLoop> toToken() {
        return new Token<>(this);
    }

    @Override
    public Object getConditionToken() {
        return condition;
    }

    @Override
    public ArrayList<CodeRegion> getCodeBlocks() {
        return new ArrayList<>(List.of(body));
    }

    public TokenDefault getVariable() {
        return variable;
    }

    public void setVariable(TokenDefault variable) {
        this.variable = variable;
    }

    @Nullable
    public TVarRef getArray() {
        return array;
    }

    public Object getCondition() {
        return condition;
    }

    @Nullable
    public Object getIncrement() {
        return increment;
    }

    public CodeRegion getBody() {
        return body;
    }

}
