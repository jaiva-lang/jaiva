package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.tokenizer.tokens.*;
import com.jaiva.tokenizer.tokens.metadata.CodeRegion;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a while loop such as {@code nikhil (i > 10) -> ... <~}
 */
public final class TWhileLoop extends TokenDefault<TWhileLoop> implements TConstruct, TConditional {
    /**
     * The condition of the while loop.
     */
    private Object condition;
    /**
     * The body of the while loop.
     */
    private CodeRegion body;

    /**
     * Constructor for TWhileLoop
     *
     * @param condition The condition of the while loop.
     * @param body      The body of the while loop.
     * @param ln        The line number.
     */
    public TWhileLoop(Object condition, CodeRegion body, int ln) throws JaivaException {
        super("TWhileLoop", ln);
        this.condition = condition;
        this.body = body;
        json();
    }

    public void json() throws JaivaException {
        json.set("condition", condition);
        json.set("body", body);
    }

    /**
     * Converts this token to the default {@link Token}
     *
     * @return {@link Token} with a T value of {@link TWhileLoop}
     */
    @NotNull
    @Contract("->new")
    public Token<TWhileLoop> toToken() {
        return new Token<>(this);
    }

    @Override
    public Object getConditionToken() {
        return condition;
    }

    @NotNull
    @Contract(" -> new")
    @Override
    public ArrayList<CodeRegion> getCodeBlocks() {
        return new ArrayList<>(List.of(body));
    }

    public Object getCondition() {
        return condition;
    }

    public CodeRegion getBody() {
        return body;
    }

}
