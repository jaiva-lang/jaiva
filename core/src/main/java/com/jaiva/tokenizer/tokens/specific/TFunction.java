package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.lang.Chars;
import com.jaiva.tokenizer.LineNumberRetriever;
import com.jaiva.tokenizer.jdoc.JDoc;
import com.jaiva.tokenizer.tokens.*;
import com.jaiva.tokenizer.tokens.metadata.CodeRegion;
import com.jaiva.tokenizer.tokens.metadata.farg.FunctionArg;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Represents a function definition such as
 * {@code kwenza addition(param1, param2) -> khutla (param1 + param2)! <~}
 * This class is
 */
public sealed class TFunction extends TokenDefault<TFunction>
        implements TSymbol, TConstruct permits TLambda {
    /**
     * The body.
     */
    private final CodeRegion body;
    /**
     * The function arguments.
     */
    private final ArrayList<FunctionArg> args;

    /**
     * Any modifiers this symbol was defined with
     */
    private ArrayList<String> modifiers = new ArrayList<>();

    /**
     * Indicates whether the function accepts variable arguments (varargs).
     */
    private final boolean varArgs;

    /**
     * Constructor for TFunction
     *
     * @param name The name of the function.
     * @param args The arguments of the function.
     * @param body The body of the function.
     * @param ln   The line number.
     */
    public TFunction(
            @NotNull String name,
            @NotNull String[] args,
            CodeRegion body, ArrayList<String> mods,
            int ln, @Nullable LineNumberRetriever lnr
    ) throws JaivaException {
        super(name.startsWith(Character.toString(Chars.EXPORT_SYMBOL)),
                "F~" + (name.startsWith(Character.toString(Chars.EXPORT_SYMBOL)) ? name
                        .replaceFirst(Pattern.quote(Character.toString(Chars.EXPORT_SYMBOL)),
                                Matcher.quoteReplacement(""))
                        : name),
                lnr == null ? ln : lnr.getStartingLine());
        modifiers = mods;
        this.args = FunctionArg.from(ln, lnr, args);
        this.varArgs = FunctionArg.isVarArgs(this.args);
        this.body = body;
        json();
    }

    /**
     * Constructor for TFunction (for exporting globals.)
     *
     * @param name          The name of the function.
     * @param args          The arguments of the function.
     * @param body          The body of the function.
     * @param ln            The line number.
     * @param customToolTip The custom tooltip for the function.
     */
    public TFunction(String name, String[] args, CodeRegion body, int ln, JDoc customToolTip) throws JaivaException {
        super("F~" + name, ln, customToolTip);
        this.args = FunctionArg.from(ln, null, args);
        this.varArgs = FunctionArg.isVarArgs(this.args);
        this.body = body;
        json();
    }

    public void json() throws JaivaException {
        json.set("args", args);
        json.set("modifiers", modifiers);
        json.set("varArgs", varArgs);
        json.nullSet("body", body);
    }

    @Override
    public ArrayList<String> getModifiers() {
        return modifiers;
    }

    @Override
    public void setModifiers(ArrayList<String> modifiers) {
        this.modifiers = modifiers;
    }

    /**
     * Converts this token to the default {@link Token}
     *
     * @return {@link Token} with a T value of {@link TFunction}
     */
    @NotNull
    @Contract("->new")
    public Token<TFunction> toToken() {
        return new Token<>(this);
    }

    /**
     * Converts this function token into a string representation of its definition,
     * including its name, arguments, and whether they are optional or varargs.
     *
     * @return A string representing the function's definition.
     */
    public String toDefinitionString() {
        StringBuilder out = new StringBuilder();
        out.append(getName()).append("(");
        for (int i = 0; i < this.args.size();i++) {
            FunctionArg arg = this.args.get(i);
            out.append(arg).append(
                    i != this.args.size() - 1 ? ", " : ""
            );
        }
        return out.append(")").toString();
    }

    @Override
    public ArrayList<CodeRegion> getCodeBlocks() {
        return new ArrayList<>(List.of(body));
    }

    /**
     * The body of the function.
     */
    public CodeRegion getBody() {
        return body;
    }

    public ArrayList<FunctionArg> getArgs() {
        return args;
    }

    public boolean isVarArgs() {
        return varArgs;
    }

}
