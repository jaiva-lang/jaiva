package com.jaiva.tokenizer.tokens.metadata;

import com.jaiva.errors.JaivaException;
import com.jaiva.errors.tok.MalformedSyntaxException;
import com.jaiva.tokenizer.TConfig;
import com.jaiva.tokenizer.Tokenizer;
import com.jaiva.tokenizer.tokens.Token;
import com.jaiva.tokenizer.tokens.specific.TFuncCall;
import com.jaiva.tokenizer.tokens.specific.TUnknownScalar;
import com.jaiva.tokenizer.tokens.specific.TVarRef;
import com.jaiva.utils.Find;
import com.jaiva.utils.generic.BracePairs;
import io.github.yetnt.utils.builders.SimpleJSON;
import io.github.yetnt.utils.tuple.Pair;
import io.github.yetnt.utils.tuple.SamePair;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashSet;

public final class SyntheticFuncArg extends FunctionArg {

    private final TFuncCall funcCall;
    private final int lineNumber;
    private ArrayList<TUnknownScalar<?, ?>> symbols = new ArrayList<>();

    public SyntheticFuncArg(String str, int lineNumber) throws JaivaException {
        super();
        this.lineNumber = lineNumber;
        Pair<String, ArrayList<String>> psi = Tokenizer.symbolModifiers(
                str,
                Find.bracePairs(str, new SamePair<>("[", "]")),
                lineNumber
        );

        String actual = psi.getFirst().trim();

        if (!actual.startsWith("F~"))
            throw new MalformedSyntaxException(
                    "Synthetic function argument requires F~ syntax at the start. I don't make the rules. Well I do. Lol",
                    lineNumber
            );

        actual = actual.substring(2);
        boolean optional = false;
        if (actual.endsWith("?")) {
            optional = true;
            actual = actual.substring(0, actual.length()-1);
        }

        SamePair<Integer> pairs = Find.lastOutermostBracePair(str);
        SamePair<Integer> last = Find.lastOutermostBracePair(
                Find.bracePairs(actual, new SamePair<>("(", ")"))
        );
        if (pairs == null || last == null)
            throw new MalformedSyntaxException(
                    "So your synthetic function argument has no () braces..?",
                    lineNumber
            );


        StringBuilder finalStr = new StringBuilder();
        String nme = actual.substring(0, last.getFirst());
        finalStr.append(nme).append("(");
        String args = actual.substring(last.getFirst()+1, last.getSecond());
        ArrayList<Boolean> ignore = new ArrayList<>();

        ArrayList<String> s2 = Find.split(args, ',');

        for (int i = 0; i < s2.size(); i++) {
            String s = s2.get(i);
            ignore.add(s.endsWith("#"));
            if (s.endsWith("#")) {
                s = s.substring(0, s.length() - 1);
            }
            finalStr.append(s);
            if (i != s2.size() - 1)
                finalStr.append(", ");
            else
                finalStr.append(")");
        }

        Object obj = Token.processContext(
                finalStr.toString(),
                lineNumber,
                new TConfig("")
        );

        if (obj instanceof Token<?>(Object value) && value instanceof TFuncCall tFuncCall) {
            if (!(tFuncCall.getFunctionName() instanceof String name))
                throw new MalformedSyntaxException(
                        "... Not supporting nested calls in synthetic args yet.",
                        lineNumber
                );

            ArrayList<Object> tFuncCallArgs = tFuncCall.getArgs();
            for (int i = 0; i < tFuncCallArgs.size(); i++) {
                Object obj2 = tFuncCallArgs.get(i);
                if (obj2 instanceof Token<?>)
                    obj2 = ((Token<?>) obj2).value();
                if (obj2 instanceof TFuncCall tFuncCallArg) {
                    if (!(tFuncCallArg.getFunctionName() instanceof String name2))
                        throw new MalformedSyntaxException(
                                "... Not supporting nested calls in synthetic args yet.",
                                lineNumber
                        );
                    if (
                            symbols.stream().noneMatch(s -> s.getName().equals(name2))
                                    && !ignore.get(i)
                    )
                        symbols.add(makeFrom(name2));
                } else if (obj2 instanceof TVarRef tVarRef) {
                    if (!(tVarRef.getVarName() instanceof String name2))
                        throw new MalformedSyntaxException(
                                "... Not supporting nested calls in synthetic args yet.",
                                lineNumber
                        );
                    if (
                            symbols.stream().noneMatch(s -> s.getName().equals(name2))
                                    && !ignore.get(i)
                    )
                        symbols.add(makeFrom(name2));
                } else {
                    throw new MalformedSyntaxException(
                            "What the hell input is that it gotta be a function call or var ref",
                            lineNumber
                    );
                }
            }

            getModifiers().addAll(psi.getSecond());

            this.functional = true;
            this.name = name;
            this.optional = optional;
            this.varArgs = false;
            this.originalString = str;
            this.funcCall = tFuncCall;

            return;
        }

        throw new MalformedSyntaxException(
                "Idk what the fuck to even say",
                lineNumber
        );

    }

    private TUnknownScalar<?, ?> makeFrom(String name) throws JaivaException {
        return (TUnknownScalar<?, ?>) Tokenizer.processVariable(
                "maak [alt] " + name,
                lineNumber,
                new TConfig("")
        ).value();
    }

    @NotNull
    @Override
    public SimpleJSON toJson() throws Exception {
        SimpleJSON j = super.toJson();
        j.set("symbols", symbols);
        j.set("funcCall", funcCall);
        j.set("lineNumber", lineNumber);
        return j;
    }

    @Override
    public String toString() {
        return "F~" + funcCall.getOriginalCall();
    }

    public TFuncCall getFuncCall() {
        return funcCall;
    }

    public ArrayList<TUnknownScalar<?, ?>> getSymbols() {
        return symbols;
    }
}
