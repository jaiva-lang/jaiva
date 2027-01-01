package com.jaiva.tokenizer;

import com.jaiva.errors.tok.CatchAllException;
import com.jaiva.lang.Comments;
import com.jaiva.utils.Find;
import com.jaiva.utils.generic.BracePairs;
import io.github.yetnt.utils.tuple.Pair;
import io.github.yetnt.utils.tuple.SamePair;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

public final class LineNumberRetriever {
    private final int startingLine;
    private HashMap<Integer, Pair<Integer, String>> lines = new HashMap<>();

    public LineNumberRetriever(int startingLine) {
        this.startingLine = startingLine;
    }

    public HashMap<Integer, Pair<Integer, String>> getLines() {
        return lines;
    }

    public void add(int line, String lineStr, int amount) {
        lines.put(line, new Pair<>(amount, lineStr));
    }

    @Nullable
    public String getLastLine(int ln) {
        Optional<Pair<Integer, String>> find =
                Optional.ofNullable(lines.get(ln-1));
        return find.map(Pair::getSecond).orElse(null);
    }

    @NotNull
    public static LineNumberRetriever forFuncArg(
            @Nullable LineNumberRetriever previous,
            @NotNull String line,
            int currentLine
    ) {
        LineNumberRetriever ret;
        ret = previous == null ? new LineNumberRetriever(currentLine) :  previous;

        if (line.trim().startsWith("@"))
            return ret;

        // check if it contains kwenza itself, then we at the start and may as well strip that away.
        BracePairs bp = Find.bracePairs(line, new SamePair<>("(", ")"));

        if (!bp.unclosedBraces().isEmpty() && line.indexOf("kwenza") < bp.unclosedBraces().getFirst().getFirst())
            line = line.substring(bp.unclosedBraces().getFirst().getFirst()+1);
        else if (!bp.danglingClose().isEmpty() && line.indexOf("->") > bp.danglingClose().getFirst().getFirst())
            line = line.substring(0, bp.danglingClose().getFirst().getFirst());

        ArrayList<String> str = Find.split(line, ',');

        if (str.stream().map(String::trim).anyMatch(String::isEmpty))
            new ArrayList<>(str).stream().map(String::trim).forEach(str::remove);

        if (str.isEmpty()) return ret;

        int sz = str.size() == 1 ? 1 : str.size();

        if (
                ret.getLastLine(currentLine) != null && !ret.getLastLine(currentLine).trim().endsWith(",")
                && !line.trim().startsWith(",")
        ) sz--;

        if (sz == 0) return ret;

        ret.add(currentLine, line, sz);

        return ret;
    }

    public HashMap<Integer, Integer> toSimplifiedMap() {
        return lines.entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        s -> s.getValue().getFirst(),
                        (_, e) -> e,
                        HashMap::new
                ));
    }

    @NotNull
    public ArrayList<Integer> toIntMap() {
        ArrayList<Integer> ret = new ArrayList<>();
        toSimplifiedMap().forEach((key, value) -> {
            while (value != 0) {
                ret.add(key);
                value--;
            }
        });
        return ret;
    }

    @Override
    public String toString() {
        return "LineNumberRetriever{" +
                "lines=" + toSimplifiedMap() +
                '}';
    }

    public int getStartingLine() {
        return startingLine;
    }
}
