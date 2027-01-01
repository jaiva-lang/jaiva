package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.tokenizer.tokens.TConstruct;
import com.jaiva.tokenizer.tokens.Token;
import com.jaiva.tokenizer.tokens.metadata.CodeRegion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class TSwitch
        extends TokenDefault<TSwitch>
        implements TConstruct {

    private final boolean shouldProduceValue;
    @Nullable
    private final Object endStatement;
    private final Object value;
    private final CodeRegion cases;

    public TSwitch(Object value, @Nullable Object endStatement, CodeRegion cases, int lineNumber) throws Exception {
        super("TSwitch", lineNumber);
        this.cases = cases;
        this.value = value;
        if (endStatement == null) {
            shouldProduceValue = false;
            this.endStatement = null;
        } else {
            shouldProduceValue = true;
            this.endStatement = endStatement;
        }
        json();
    }

    @Override
    public void json() throws JaivaException {
        json.set("shouldProduceValue", shouldProduceValue);
        json.set("value", value);
        json.nullSet("endStatement", endStatement);
        json.set("body", cases);
    }

    @NotNull
    @Override
    public Token<TSwitch> toToken() {
        return new Token<>(this);
    }

    public CodeRegion getCases() {
        return cases;
    }

    public Object getValue() {
        return value;
    }

    public boolean isShouldProduceValue() {
        return shouldProduceValue;
    }

    @Nullable
    public Object getEndStatement() {
        return endStatement;
    }

    @Override
    public ArrayList<CodeRegion> getCodeBlocks() {
        return new ArrayList<>(List.of(cases));
    }
}
