package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.tokenizer.jdoc.JDoc;
import com.jaiva.tokenizer.tokens.Token;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

/**
 * Represents a boolean variable such as {@code maak isTrue <- true};
 */
public final class TBooleanVar extends TUnknownScalar<Object, TBooleanVar> {

    public TBooleanVar(String name, boolean value, int ln,  JDoc customToolTip) throws JaivaException {
        super(name, value, ln, customToolTip);
        this.value = value;
        json();
    }

    /**
     * Constructor for TBooleanVar
     *
     * @param name  The name of the variable.
     * @param value The value of the variable.
     * @param ln    The line number.
     */
    public TBooleanVar(String name, Object value, ArrayList<String> mods, int ln) throws JaivaException {
        super(name, value, mods, ln);
        this.value = value;
        json();
    }

    @Override
    public void json() {
        json.set("value", value);
    }

    /**
     * Converts this token to the default {@link Token}
     *
     * @return {@link Token} with a T value of {@link TBooleanVar}
     */
    @NotNull
    @Contract("->new")
    @Override
    public Token<TBooleanVar> toToken() {
        return new Token<>(this);
    }
}
