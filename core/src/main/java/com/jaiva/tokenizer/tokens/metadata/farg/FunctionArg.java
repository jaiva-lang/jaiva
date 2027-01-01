package com.jaiva.tokenizer.tokens.metadata.farg;

import com.jaiva.errors.JaivaException;
import com.jaiva.errors.tok.MalformedSyntaxException;
import com.jaiva.lang.Chars;
import com.jaiva.tokenizer.LineNumberRetriever;
import com.jaiva.tokenizer.NewJson;
import com.jaiva.tokenizer.Tokenizer;
import com.jaiva.tokenizer.tokens.THasModifiers;
import com.jaiva.utils.Find;
import io.github.yetnt.utils.builders.SimpleJSON;
import io.github.yetnt.utils.builders.ToJSON;
import io.github.yetnt.utils.tuple.Pair;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public sealed class FunctionArg
        implements ToJSON<SimpleJSON, Exception>, THasModifiers
        permits SyntheticFuncArg, DefaultFuncArg {

    private final FArgType type;
    protected int lineNumber;
    protected String originalString;
    protected String name;
    protected boolean varArgs;
    protected boolean optional;
    public boolean functional = false;
    protected final ArrayList<String> modifiers = new ArrayList<>();

    public FunctionArg(@NotNull String arg, int lineNumber) throws JaivaException {
        this(lineNumber, FArgType.GENERIC);
        boolean optional = arg.endsWith("?");
        if (optional)
            arg = arg.substring(0, arg.length()-1);
        this.originalString = arg;
        if (arg.contains("("))
            throw new MalformedSyntaxException(
                    "If you're 1. Trying a synthetic arg, don't forget F~, 2. Using ( in a modifier, dont.",
                    lineNumber
            );
        Pair<String,  ArrayList<String>> psi = Tokenizer.symbolModifiers(arg, lineNumber);
        String first = psi.getFirst();
        if (first.startsWith("F~")) {
            functional = true;
            first = first.substring(2);
        }
        this.varArgs = first.startsWith(Chars.ASSIGNMENT);
        this.name = varArgs ? first.substring(2) : first;
        this.optional = optional || this.varArgs;
        modifiers.addAll(psi.getSecond());
    }

    protected FunctionArg(int lineNumber, FArgType argType) {
        this.type = argType;
        this.lineNumber = lineNumber;
        this.varArgs = false;
    }

    public String getName() {
        return name;
    }

    public String getOriginalString() {
        return originalString;
    }

    public boolean isOptional() {
        return optional;
    }

    @Override
    public ArrayList<String> getModifiers() {
        return modifiers;
    }

    public boolean isVarArgs() {
        return varArgs;
    }

    @Override
    public SimpleJSON toJson() throws Exception {
        SimpleJSON json = new NewJson();
        json.set("name", name);
        json.set("lineNumber", lineNumber);
        json.set("argumentType", type.name());
        json.set("isFunctional", functional);
        json.set("modifiers", modifiers);
        json.set("optional", optional);
        json.set("originalString", originalString);
        return json;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    protected void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    @Override
    public String toString() {
        String name = (isFunctional() ? "F~" : "") + getName();
        if (varArgs) return "<-" + name + "?";
        return name + (isOptional() ? "?" : "");
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        FunctionArg that = (FunctionArg) o;
        return isVarArgs() == that.isVarArgs() && isOptional() == that.isOptional() && Objects.equals(getOriginalString(), that.getOriginalString()) && Objects.equals(getName(), that.getName()) && Objects.equals(getModifiers(), that.getModifiers());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getOriginalString(), getName(), isVarArgs(), isOptional(), getModifiers());
    }

    @NotNull
    public static ArrayList<FunctionArg> from(int lineNumber, @Nullable LineNumberRetriever lnr, @NotNull String... argz) throws JaivaException {
        ArrayList<FunctionArg> args = new ArrayList<>();
        ArrayList<Integer> realNumbers = lnr == null ? null : lnr.toIntMap();
        for (int i = 0; i < argz.length; i++) {
            String arg = argz[i];
            if (arg == null || arg.isEmpty()) continue;
            ArrayList<String> v = Find.split(arg, "<-");
            if (arg.contains("F~") && arg.endsWith(")") && !arg.contains("<-"))
                args.add(
                        new SyntheticFuncArg(
                                arg,
                                realNumbers == null ? lineNumber : realNumbers.get(i)
                        )
                );
            else if (
                    v.size() == 2 && !v.getFirst().isBlank() &&
                            !v.getFirst().trim().endsWith("]")
            )
                args.add(
                        new DefaultFuncArg(
                                arg,
                                v,
                                realNumbers == null ? lineNumber : realNumbers.get(i)
                        )
                );
            else
                args.add(
                        new FunctionArg(
                                arg,
                                realNumbers == null ? lineNumber : realNumbers.get(i)
                        )
                );
        }
//        if (lnr != null ) {
//            lnr.map(
//                    new ArrayList<>(args),
//                    FunctionArg::setLineNumber
//            );
//        }
        return args;
    }

    public static boolean isVarArgs(@NotNull ArrayList<FunctionArg> args) {
        return args.size() == 1 && args.getFirst().isVarArgs();
    }

    @NotNull
    public static List<Boolean> toIsArgOptionalArr(@NotNull ArrayList<FunctionArg> args) {
        return args.stream().map(FunctionArg::isOptional).toList();
    }

    public boolean isFunctional() {
        return functional;
    }
}
