package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.tokenizer.jdoc.JDoc;
import com.jaiva.tokenizer.tokens.Token;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

/**
 * Represents a number variable such as {@code maak age <- 20};
 */
public final class TNumberVar extends TUnknownScalar<Object, TNumberVar> {
    /**
     * Constructor for TNumberVar
     *
     * @param name  The name of the variable.
     * @param value The value of the variable.
     * @param ln    The line number.
     */
    public TNumberVar(String name, Object value, ArrayList<String> mods, int ln) throws JaivaException {
        super(name, value, mods, ln);
        this.value = value;
        json();
    }

    /**
     * Constructor for TNumberVar (used for exporting globals.)
     *
     * @param name  The name of the variable.
     * @param value The value of the variable.
     * @param ln    The line number.
     */
    public TNumberVar(String name, Object value, int ln, JDoc customTooltip) throws JaivaException {
        super(name, value, ln, customTooltip);
        this.value = value;
        json();
    }

    @Override
    public void json() throws JaivaException {
        json.set("value", value);
    }

    /**
     * Converts this token to the default {@link Token}
     *
     * @return {@link Token} with a T value of {@link TNumberVar}
     */
    @NotNull
    @Contract("->new")
    @Override
    public Token<TNumberVar> toToken() {
        return new Token<>(this);
    }
}
