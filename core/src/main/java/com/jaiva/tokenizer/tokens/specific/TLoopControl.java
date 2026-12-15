package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.tok.CatchAllException;
import com.jaiva.errors.tok.TokenizerException;
import com.jaiva.lang.Keywords;
import com.jaiva.tokenizer.tokens.TStatement;
import com.jaiva.tokenizer.tokens.Token;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * Represents a loop control statement such as {@code voetsek!} or
 * {@code nevermind!}
 */
public final class TLoopControl extends TokenDefault<TLoopControl> implements TStatement {
    /**
     * The type of the loop control statement.
     */
    private final Keywords.LoopControl type;

    /**
     * Constructor for TLoopControl
     *
     * @param type The type of the loop control statement.
     * @param ln   The line number.
     */
    public TLoopControl(@NotNull String type, int ln) throws TokenizerException {
        super("TLoopControl", ln);
        if (type.equals(Keywords.LC_CONTINUE)) {
            this.type = Keywords.LoopControl.CONTINUE;
        } else if (type.equals(Keywords.LC_BREAK)) {
            this.type = Keywords.LoopControl.BREAK;
        } else {
            throw new CatchAllException("So we're in LoopControl but not correctly?", ln);
        }
        json();
    }

    public void json() {
        json.set("loopType", type.toString());
    }

    /**
     * Converts this token to the default {@link Token}
     *
     * @return {@link Token} with a T value of {@link TLoopControl}
     */
    @NotNull
    @Contract("->new")
    public Token<TLoopControl> toToken() {
        return new Token<>(this);
    }

    public Keywords.LoopControl getType() {
        return type;
    }
}
