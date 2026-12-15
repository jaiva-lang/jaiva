package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.lang.Chars;
import com.jaiva.tokenizer.jdoc.JDoc;
import com.jaiva.tokenizer.tokens.TVariable;
import com.jaiva.tokenizer.tokens.Token;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Represents an array variable such as {@code maak name <-| 1, 2, 3, 4!};
 */
public final class TArrayVar extends TokenDefault<TArrayVar> implements TVariable {
    /**
     * The contents of the array variable.
     */
    private ArrayList<Object> contents;
    private ArrayList<String> modifiers = new ArrayList<>();

    /**
     * Constructor for TArrayVar
     *
     * @param name     The name of the variable.
     * @param contents The contents of the variable.
     * @param ln       The line number.
     */
    public TArrayVar(@NotNull String name, ArrayList<Object> contents,ArrayList<String> mods, int ln) {
        super(name.startsWith(Character.toString(Chars.EXPORT_SYMBOL)),
                (name.startsWith(Character.toString(Chars.EXPORT_SYMBOL))
                        ? name.replaceFirst(Pattern.quote(Character.toString(Chars.EXPORT_SYMBOL)),
                        Matcher.quoteReplacement(""))
                        : name),
                ln);
        modifiers = mods;
        this.contents = contents;
        json();
    }

    /**
     * Constructor for TArrayVar (for exporting globals.)
     *
     * @param name     The name of the variable.
     * @param contents The contents of the variable.
     * @param ln       The line number.
     */
    public TArrayVar(String name, ArrayList<Object> contents, int ln, JDoc customTooltip) {
        super(name, ln, customTooltip);
        this.contents = contents;
        json();
    }

    public void json() {
        json.set("value", contents);
        json.set("modifiers", modifiers);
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
     * @return {@link Token} with a T value of {@link TArrayVar}
     */
    @NotNull
    @Contract(" -> new")
    public Token<TArrayVar> toToken() {
        return new Token<>(this);
    }

    /**
     * The contents of the array variable.
     */
    public ArrayList<Object> getContents() {
        return contents;
    }

    public void setContents(ArrayList<Object> contents) {
        this.contents = contents;
    }
}
