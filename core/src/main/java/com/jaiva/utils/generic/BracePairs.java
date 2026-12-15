package com.jaiva.utils.generic;

import com.jaiva.utils.Find;
import io.github.yetnt.utils.tuple.Pair;
import io.github.yetnt.utils.tuple.SamePair;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * A record to hold the results of the {@link Find#bracePairs(String)} method.
 *
 * @param closedPairs An {@link ArrayList} of {@link SamePair} representing the start and end indices of closed brace pairs.
 * @param unclosedBraces An {@link ArrayList} of {@link Pair} where each pair contains the index and character of an unclosed brace.
 * @param danglingClose Any dangling (close) indices.
 */
public record BracePairs(
        ArrayList<SamePair<Integer>> closedPairs,
        ArrayList<Pair<Integer, String>> unclosedBraces,
        ArrayList<Pair<Integer, String>> danglingClose
) {
}
