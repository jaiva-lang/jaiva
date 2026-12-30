package com.jaiva.tokenizer;

import com.jaiva.utils.Find;
import com.jaiva.utils.generic.BracePairs;
import io.github.yetnt.utils.tuple.Pair;
import io.github.yetnt.utils.tuple.SamePair;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;

public class LineNumberRetriever {
    private HashMap<Integer, Pair<Integer, String>> lines = new HashMap<>();

    public LineNumberRetriever() {
    }

    public HashMap<Integer, Pair<Integer, String>> getLines() {
        return lines;
    }

    public void add(int line, String lineStr, int amount) {
        lines.put(line, new Pair<>(amount, lineStr));
    }

    @NotNull
    public static LineNumberRetriever forFuncArg(
            @Nullable LineNumberRetriever previous,
            String line,
            int currentLine
    ) {
        LineNumberRetriever ret;
        ret = previous == null ? new LineNumberRetriever() :  previous;

        // check if it contains kwenza itself, then we at the start and may as well strip that away.
        BracePairs bp = Find.bracePairs(line, new SamePair<>("(", ")"));

        if (!bp.unclosedBraces().isEmpty() && line.indexOf("kwenza") < bp.unclosedBraces().getFirst().getFirst()) {
            line = line.substring(bp.unclosedBraces().getFirst().getFirst()+1);
        } else if (!bp.danglingClose().isEmpty() && line.indexOf("->") > bp.danglingClose().getFirst().getFirst()) {
            line = line.substring(0, bp.danglingClose().getFirst().getFirst());
        }

        ArrayList<String> str = Find.split(line, ',');

        if (str.stream().map(String::trim).anyMatch(String::isEmpty))
            new ArrayList<>(str).stream().map(String::trim).forEach(str::remove);

        if (str.isEmpty()) return ret;

        if (str.size() == 1) {
            ret.add(currentLine, line, 1);
        } else {
            ret.add(currentLine, line, str.size());
        }

        return ret;
    }

    @Override
    public String toString() {
        return "LineNumberRetriever{" +
                "lines=" + lines +
                '}';
    }
}
