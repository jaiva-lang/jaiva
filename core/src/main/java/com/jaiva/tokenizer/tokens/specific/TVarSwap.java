package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.errors.tok.MalformedSyntaxException;
import com.jaiva.tokenizer.tokens.TStatement;
import com.jaiva.tokenizer.tokens.Token;
import org.jetbrains.annotations.NotNull;

/**
 * Represents a variable swap. {@code a <=> b}
 */
public final class TVarSwap extends TokenDefault<TVarSwap> implements TStatement {

    private final TVarRef left;
    private final TVarRef right;

    public TVarSwap(Object left, Object right, int ln) throws JaivaException {
        super("TVarSwap", ln);
        if (
                (left instanceof Token t && t.value() instanceof TVarRef l && !l.getLength() && !l.getSpreadArr())
                        && (right instanceof Token t2 && t2.value() instanceof TVarRef r && !r.getLength() && !r.getSpreadArr())
        ) {
            this.left = l;
            this.right = r;
        } else {
            throw new MalformedSyntaxException("Whatever input you gave I genuinely don't know how I'm going to swap that. Just give references vro 🥀", ln);
        }
        json();
    }

    @NotNull
    @Override
    public Token<TVarSwap> toToken() {
        return new Token<>(this);
    }

    @Override
    public void json() throws JaivaException {
        json.set("left", left);
        json.set("right", right);
    }

    public TVarRef getLeft() {
        return left;
    }

    public TVarRef getRight() {
        return right;
    }
}
