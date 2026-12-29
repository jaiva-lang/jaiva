package com.jaiva.tokenizer.tokens;

import com.jaiva.errors.tok.MalformedSyntaxException;
import com.jaiva.lang.Chars;
import com.jaiva.utils.Find;
import io.github.yetnt.utils.tuple.Pair;
import org.jetbrains.annotations.NotNull;

/**
 * Represents a reference type in the Jaiva language.
 * This is usually a function call or a variable reference which can have a length or be spread into an array.
 */
public interface TReference extends TAtomicValue {
    @NotNull
    static Pair<String, Integer> getNameFromSymbolLineage(@NotNull String n, int lineNumber) throws MalformedSyntaxException {
        if (n.length() < 4 || Find.countAndTruncateStart(n, String.valueOf(Chars.SYMBOL_LINEAGE)).getSecond() == 1) {
            return Find.countAndTruncateStart(n, String.valueOf(Chars.SYMBOL_LINEAGE));
        } else {
            if (n.indexOf(Chars.SYMBOL_LINEAGE) == -1)
                return new Pair<>(n, 0);

            if (n.indexOf(Chars.SYMBOL_LINEAGE) == n.lastIndexOf(Chars.SYMBOL_LINEAGE)) {
                throw new MalformedSyntaxException(
                        "Gang if ur gonna be specific about the linage amount it looks like \\4\\var. Dumby.",
                        lineNumber
                );
            }
            String s = n.substring(
                    n.indexOf(Chars.SYMBOL_LINEAGE), n.lastIndexOf(Chars.SYMBOL_LINEAGE)
            );
            String index = s.substring(1, s.length() - 1);
            Integer i = Integer.parseInt(index);

            return new Pair<>(n.substring(n.lastIndexOf(Chars.SYMBOL_LINEAGE)+1), i);
        }
    }

    /**
     * Indicates whether the reference has a length called on it via the ~ operator.
     * @return A boolean indicating if length is called.
     */
    boolean getLength();

    /**
     * Indicates whether the reference is being spread into an array via the ::: operator.
     * @return A boolean indicating if the reference is spread into an array.
     */
    boolean getSpreadArr();
    int getLineageIndexAmount();
}
