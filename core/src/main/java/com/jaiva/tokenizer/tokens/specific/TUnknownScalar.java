package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.lang.Chars;
import com.jaiva.tokenizer.jdoc.JDoc;
import com.jaiva.tokenizer.tokens.*;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Represents a variable where it's type can only be resolved by the interpeter
 * such as {@code maak name <- functionCall()!}; or if they made a variable but
 * didnt declare the value.
 * <p>
 *     This token is a type monster because it serves 2 purposes:
 *     <ol>
 *         <li>
 *             It's the abse class for the concrete {@link TStringVar}, {@link TBooleanVar}, {@link TNumberVar}
 *         </li>
 *         <li>
 *             It is itself also representative of a variable declration who's type cna only be determined at
 *             runtime
 *         </li>
 *     </ol>
 * </p>
 *
 * @param <Type> The type of the variable.
 * @param <K> The type of the TUnknownScalar subclass
 */
public sealed class TUnknownScalar<Type, K extends TokenDefault<K>> extends TokenDefault<K>
        implements TVariable, TParamsExtendable
        permits TBooleanVar, TStringVar, TNumberVar {
    /**
     * The value of the variable.
     */
    protected Type value;
    protected ArrayList<String> modifiers;

    /**
     * Constructor for basic.
     *
     * @param name  The name of the variable.
     * @param value The value of the variable.
     * @param ln    The line number.
     */
    public TUnknownScalar(@NotNull String name, Type value, ArrayList<String> mods, int ln) throws JaivaException {
        super(name.startsWith(Character.toString(Chars.EXPORT_SYMBOL)),
                (name.startsWith(Character.toString(Chars.EXPORT_SYMBOL))
                        ? name.replaceFirst(Pattern.quote(Character.toString(Chars.EXPORT_SYMBOL)),
                        Matcher.quoteReplacement(""))
                        : name),
                ln);
        modifiers = mods;
        this.value = value;
        json();
    }

    /**
     * Constructor for exporting globals.
     *
     * @param name  The name of the variable.
     * @param value The value of the variable.
     * @param ln    The line number.
     */
    public TUnknownScalar(String name, Type value, int ln, JDoc customToolTip) throws JaivaException {
        super(name, ln, customToolTip);
        this.value = value;
        modifiers = new ArrayList<>();
        json();
    }

    @Override
    public void json() throws JaivaException {
        if (!json.keyExists("value"))
            json.set("value", value);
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
     * @return {@link Token} with a T value of {@link TUnknownScalar}
     */
    @NotNull
    @Contract("->new")
    @Override
    public Token<K> toToken() {
        //noinspection unchecked
        return new Token<>((K) this);
    }

    @Override
    public TFuncCall get() {
        return checkObject(value);
    }

    /**
     * The value of the variable.
     */
    public Type getValue() {
        return value;
    }

    public void setValue(Type value) {
        this.value = value;
    }
}
