package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.errors.tok.TokenizerException;
import com.jaiva.lang.EscapeSequence;
import com.jaiva.tokenizer.jdoc.JDoc;
import com.jaiva.tokenizer.tokens.Token;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

/**
 * Represents a string variable such as {@code maak name <- "John"};
 */
public final class TStringVar extends TUnknownScalar<String, TStringVar> {

    /**
     * Constructor for TStringVar
     *
     * @param name  The name of the variable.
     * @param value The value of the variable.
     * @param ln    The line number.
     */
    public TStringVar(String name, String value, ArrayList<String> mods, int ln) throws JaivaException {
        super(name, value, mods, ln);
        this.value = value;
        json();
    }

    /**
     * Constructor for TStringVar (for exporting globals.)
     *
     * @param name  The name of the variable.
     * @param value The value of the variable.
     * @param ln    The line number.
     */
    public TStringVar(String name, String value, int ln, JDoc customToolTip) throws JaivaException {
        super(name, value, ln, customToolTip);
        this.value = value;
        json();
    }

    @Override
    public void json() throws TokenizerException {
        // fromEscape converts jaiva escape sequences to standrd escape sequences
        json.set("value", EscapeSequence.fromEscape(value, getLineNumber()));
    }

    /**
     * Converts this token to the default {@link Token}
     *
     * @return {@link Token} with a T value of {@link TStringVar}
     */
    @NotNull
    @Contract("->new")
    @Override
    public Token<TStringVar> toToken() {
        return new Token<>(this);
    }
}
