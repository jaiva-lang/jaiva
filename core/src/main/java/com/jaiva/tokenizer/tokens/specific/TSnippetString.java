package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.tokenizer.tokens.TValue;
import com.jaiva.tokenizer.tokens.Token;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

/**
 * Similar to a string, but has >- before the quotes and also can have %{@literal <>}% stuff.
 * Like {@code >-"Hello %<name>%!"}
 */
public final class TSnippetString extends TokenDefault<TSnippetString> implements TValue {

    private final String originalStr;
    private final ArrayList<Object> order = new ArrayList<>();
    private final ArrayList<TokenDefault> snippets = new ArrayList<>();

    public TSnippetString(String contents, int line) {
        super("TSnippetString", line);
        originalStr = contents;
    }

    @NotNull
    @Override
    public Token<TSnippetString> toToken() {
        return new Token<>(this);
    }

    @Override
    public void json() throws JaivaException {
        json.set("originalString", originalStr);
    }
}
