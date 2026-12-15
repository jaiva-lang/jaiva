package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.errors.tok.MalformedSyntaxException;
import com.jaiva.lang.Chars;
import com.jaiva.tokenizer.TConfig;
import com.jaiva.tokenizer.tokens.TValue;
import com.jaiva.tokenizer.tokens.Token;
import com.jaiva.utils.Find;
import com.jaiva.utils.generic.BracePairs;
import io.github.yetnt.utils.tuple.SamePair;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

/**
 * Similar to a string, but has >- before the quotes and also can have %{@literal <>}% stuff.
 * Like {@code >-"Hello %<name>%!"}
 */
public final class TSnippetString extends TokenDefault<TSnippetString> implements TValue {

    private final String originalStr;
    /**
     * THe array of string + integer indexes. The integers correspond to the indexes of the values
     * found with {@link #getSnippets()}
     */
    private final ArrayList<Object> order = new ArrayList<>();
    /**
     * The actual parsed snippets.
     */
    private final ArrayList<Object> snippets = new ArrayList<>();

    public final boolean isNormalString;

    public TSnippetString(@NotNull String contents, int line, TConfig config) throws JaivaException {
        super("TSnippetString", line);

        String string = contents.substring(Chars.SNIPPET_STRING.length()+1, contents.length()-1);
        string = string.replace("`", "\"");
        BracePairs bracePairs = Find.bracePairs(string, new SamePair<>(
                Chars.SNIPPET_STRING_START, Chars.SNIPPET_STRING_END
        ));

        if ( !bracePairs.unclosedBraces().isEmpty() )
            throw new MalformedSyntaxException("Unclosed snippet string input found! do something dawg wtf.", line);

        // danglingClose is fine, that's part of the string.

        originalStr = contents;

        json();

        if (bracePairs.closedPairs().isEmpty()) {
            isNormalString = true;
            order.add(string);
            return;
        }

        isNormalString = false;

        if (bracePairs.closedPairs().stream().anyMatch(pair ->
                bracePairs.closedPairs().stream().anyMatch(otherPair ->
                        otherPair.getFirst() < pair.getFirst() &&
                                otherPair.getSecond() > pair.getSecond()
                )
        ))
            throw new MalformedSyntaxException("You tryna nest snippet string syntax inside itself?? the fuck??", line);

        ArrayList<SamePair<Integer>> closedPairs = bracePairs.closedPairs();
        for (int i = 0; i < closedPairs.size(); i++) {
            SamePair<Integer> pair = closedPairs.get(i);
            SamePair<Integer> prev = i == 0 ? null :  closedPairs.get(i-1);
            int open = pair.getFirst();
            int close = pair.getSecond();

            if (prev == null) {
                if (open != 0) order.add(string.substring(0, open));
            } else order.add(string.substring(prev.getSecond()+2, open));


            snippets.add(Token.processContext(string.substring(open+2, close), line, config));
            order.add(i);
        }

        if (!bracePairs.closedPairs().isEmpty()) {
            // add the last one if it isnt the end
            SamePair<Integer> last = bracePairs.closedPairs().getLast();
            if (last.getSecond() != string.length() - 2)
                order.add(string.substring(last.getSecond() + 2));
        }

    }

    @NotNull
    @Override
    public Token<TSnippetString> toToken() {
        return new Token<>(this);
    }

    @Override
    public void json() throws JaivaException {
        json.set("snippets", snippets);
        json.set("order", order);
        json.set("originalString", originalStr);
    }

    public ArrayList<Object> getOrder() {
        return order;
    }

    public ArrayList<Object> getSnippets() {
        return snippets;
    }
}
