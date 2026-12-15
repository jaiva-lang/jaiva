package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.tokenizer.tokens.TValue;
import com.jaiva.tokenizer.tokens.Token;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * Represents a "null" value such as {@code maak name <- idk!} which is the same
 * as not defining a value at all.
 */
public final class TVoidValue extends TokenDefault<TVoidValue> implements TValue {

    /**
     * Constructor for TVoidValue
     *
     * @param ln The line number.
     */
    public TVoidValue(int ln) {
        super("TVoidValue", ln);
    }

    /**
     * Converts this token to the default {@link Token}
     *
     * @return {@link Token} with a T value of {@link TVoidValue}
     */
    @NotNull
    @Contract("->new")
    public Token<TVoidValue> toToken() {
        return new Token<>(this);
    }

    @Override
    public void json() throws JaivaException {

    }

    @Override
    public String toString() {
        return "idk";
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof TVoidValue;
    }
}
