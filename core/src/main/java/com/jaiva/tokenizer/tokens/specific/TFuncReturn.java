package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.tokenizer.tokens.TParamsExtendable;
import com.jaiva.tokenizer.tokens.TStatement;
import com.jaiva.tokenizer.tokens.Token;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Represents a function return which can only be defined in a function (Duh)
 * such as {@code khulta 10!}
 */
public final class TFuncReturn extends TokenDefault<TFuncReturn> implements TStatement, TParamsExtendable {
    /**
     * The value which the function should return.
     */
    @Nullable
    private final Object value;

    /**
     * Constructor for TFuncReturn
     *
     * @param value The value which the function should return.
     * @param ln    The line number.
     */
    public TFuncReturn(@Nullable  Object value, int ln) throws JaivaException {
        super("TFuncReturn", ln);
        this.value = value == null ? Token.voidValue(ln) : value;
        json();
    }

    public void json() throws JaivaException {
        json.nullSet("value", value);
    }

    /**
     * Converts this token to the default {@link Token}
     *
     * @return {@link Token} with a T value of {@link TFuncReturn}
     */
    @NotNull
    @Contract("->new")
    public Token<TFuncReturn> toToken() {
        return new Token<>(this);
    }

    @Override
    public TFuncCall get() {
        return checkObject(value);
    }

    @Nullable
    public Object getValue() {
        return value;
    }
}
