package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.tokenizer.tokens.TAtomicValue;
import com.jaiva.tokenizer.tokens.TStatement;
import com.jaiva.tokenizer.tokens.Token;
import org.jetbrains.annotations.NotNull;

public final class TSwitchReplacement
        extends TokenDefault<TSwitchReplacement>
        implements TAtomicValue, TStatement {

    public TSwitchReplacement(int lineNumber) throws JaivaException {
        super("TSwitchReplacement", lineNumber);
        json();
    }

    @NotNull
    @Override
    public Token<TSwitchReplacement> toToken() {
        return new Token<>(this);
    }

    @Override
    public void json() throws JaivaException {

    }
}
