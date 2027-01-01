package com.jaiva.interpreter;

import com.jaiva.tokenizer.tokens.specific.TokenDefault;
import org.jetbrains.annotations.Nullable;

public class IState {
    private Object switchStatementReplacement = null;
    private boolean usableReplacement = false;

    @Nullable
    public Object getSwitchStatementReplacement() {
        return switchStatementReplacement;
    }

    public boolean isUsableReplacement() {
        return usableReplacement;
    }

    protected void setSwitchStatementReplacement(@Nullable Object switchStatementReplacement) {
        this.switchStatementReplacement = switchStatementReplacement;
    }

    protected void setUsableReplacement(boolean usableReplacement) {
        this.usableReplacement = usableReplacement;
    }
}
