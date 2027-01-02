package com.jaiva.interpreter.scope;

import com.jaiva.interpreter.Interpreter;
import com.jaiva.interpreter.libs.BaseLibrary;
import com.jaiva.interpreter.libs.LibrarySymbol;
import com.jaiva.interpreter.runtime.IConfig;
import com.jaiva.interpreter.symbol.fn.BaseFunction;
import com.jaiva.interpreter.symbol.fn.DefinedFunction;
import com.jaiva.interpreter.symbol.mod.DefaultModifiers;
import com.jaiva.interpreter.symbol.mod.ModifierValidator;
import com.jaiva.interpreter.symbol.var.BaseVariable;
import com.jaiva.interpreter.symbol.Symbol;
import com.jaiva.tokenizer.tokens.THasModifiers;
import com.jaiva.tokenizer.tokens.TSymbol;
import com.jaiva.tokenizer.tokens.Token;
import com.jaiva.tokenizer.tokens.specific.*;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * "vfs" stands for Variable FunctionS. It's a class that extends HashMap and in term inherits all it's properties.
 * <p>
 *     A vfs instance, holds all the symbols defined in the specific context that the user can use.
 * </p>
 * <p>
 *     The {@link String} is the identifier of a specific symbol in the given scope. Like a nickname, it is not
 *     the symbol's actual name, but what the user has to refer to in order to call the function/use the variable.
 *     e.g.: The symbol named {@code "function"} could have the identifier {@code "foo"}. Calling {@code foo()} will call
 *     the said {@code "function"}. However many times (unless frozen, see {@link Symbol#isFrozen}) the identifier is changed,
 *     it still references the exact same function that it was defined as.
 * </p>
 * <p>
 *     A vfs instance, is usually created only by {@link Scope} as all symbols are scoped constructs.
 *     The only "exceptions" (haha get it), would be {@link BaseLibrary} which creates
 *     a vfs instance to put all the globals into.
 * </p>
 * <p>
 * So much documentation, might as well call this an accumulation. HMM, bars.
 */
public final class Vfs extends LinkedHashMap<String, MapValue> {

    // If any sorting methods appear. They are absolutely unused and need to be removed. TODO: Remove fucking sorting why would you need to sort ever?

    /**
     * Calls {@link HashMap#HashMap()} creating an empty hash map for vfs.
     */
    public Vfs() {
        super();
    }

    /**
     * Creates a new Vfs Object with the given HashMap.
     * @param vfs Given Vfs.
     */
    public Vfs(LinkedHashMap<String, MapValue> vfs) {
        this.putAll(vfs);
    }

    /**
     * Same as {@link HashMap#put(Object, Object)} however this method wraps the Symbol in a MapValue for you.
     * @param key The key
     * @param sym The symbol
     * @return The previous value associated with the key or null. See documentation for {@link HashMap#put(Object, Object)}
     */
    public MapValue put(String key, Symbol sym) {
        return put(key, new MapValue(sym));
    }

    @Override
    public MapValue put(String key, MapValue value) {
        if (containsKey(key)) {
            Symbol oldSym = get(key).getValue();
            Symbol newSym = value.getValue();
            Interpreter.link(oldSym, newSym);
        }
        return super.put(key, value);
    }

    @Override
    public Vfs clone() {
        return (Vfs) super.clone();
    }

    /**
     * Unlike {@link HashMap#clone()} which creates a shallow copy of itself and not the contents.
     * This goes through the trouble by doing that for you. (Creates a full copy of every {@link MapValue} and
     * {@link com.jaiva.interpreter.symbol.Symbol} that's in it.
     * @return An exact copy of this instance with every element being a copy.
     */
    @NotNull
    @Contract(" -> new")
    public Vfs fullCopy() {
        LinkedHashMap<String, MapValue> vfs = new LinkedHashMap<>();
        super.forEach((s, mv) -> {
            try {
                vfs.put(s, new MapValue(mv.getValue().clone()));
            } catch (CloneNotSupportedException e) {
                throw new RuntimeException(e);
            }
        });

        return new Vfs(vfs);
    }

    /**
     * Converts the Vfs into a list of tokens containing every symbol's token.
     * @return An ArrayList of tokens.
     */
    @NotNull
    public ArrayList<Token<?>> toTokenList() {
        ArrayList<Token<?>> tokens = new ArrayList<>();
        this.forEach((s, mv) -> tokens.add(mv.getValue().token.toToken()));
        return tokens;
    }

    /**
     * Sorts the keys of the Vfs in alphabetical order.
     */
    public void sortKeys() {
        ArrayList<String> keys = new ArrayList<>(this.keySet());
        keys.sort(String::compareTo);
        HashMap<String, MapValue> sorted = new HashMap<>();
        for (String key : keys) {
            sorted.put(key, this.get(key));
        }
        this.clear();
        this.putAll(sorted);
    }

    public void putAsSymbolName(@NotNull LibrarySymbol symbol) {
        symbol.aliases().forEach(alias -> put(alias, symbol.symbol()));
    }



    @NotNull
    public static ToolingReady fromFile(@NotNull ArrayList<Token<?>> tokens) throws Exception {
        Vfs vfs = new Vfs();
        Vfs meta = new Vfs();
        HashMap<String, Vfs> exportedMap = new HashMap<>();
        for (Token<?> token : tokens) {
            if (token.value() instanceof TSymbol || token.value() instanceof TImport) {
                TokenDefault<?> t = token.value();
                if (
                        t.isExportSymbol() ||
                                (
                                        t instanceof THasModifiers th
                                        && ModifierValidator.tokenHasMod(
                                                th,
                                                DefaultModifiers.META.getInstance()
                                        )
                                )
                ) {
                    switch (t) {
                        case TFunction func -> {
                            String name = func.getName().substring(2);
                            DefinedFunction function = BaseFunction.createFunction(name, func);
                            if (
                                    ModifierValidator.tokenHasMod(
                                            func,
                                            DefaultModifiers.META.getInstance()
                                    )
                            ) meta.put(name, function);
                            else vfs.put(name, function);
                        }
                        case TUnknownScalar<?, ?> scalar -> {

                            BaseVariable sym = new BaseVariable(scalar.getName(), scalar, scalar.getValue());
                            if (
                                    ModifierValidator.tokenHasMod(
                                            scalar,
                                            DefaultModifiers.META.getInstance()
                                    )
                            ) meta.put(scalar.getName(), sym);
                            else vfs.put(scalar.getName(), sym);
                        }
                        case TImport t2 when t2.getVisibility() == TImport.ImportVisibility.PUBLIC -> {
                            IConfig<Object> iconfig = new IConfig<>();
                            Scope scope = new Scope(iconfig);
                            Interpreter.handleTImportToken(scope, iconfig, t2, t2);
                            Vfs other = scope.getVfs();
                            Vfs actual = new Vfs();
                            other.forEach((k, v) -> {
                                if (!scope.getGlobals().getUniqueVfs().containsKey(k))
                                    actual.put(k, v);
                            });
                            exportedMap.put(t2.getOrig(), actual);
                        }
                        default -> {
                            // can only be TArrayVar now
                            TArrayVar var = (TArrayVar) t;
                            BaseVariable sym = new BaseVariable(t.getName(), t, var.getContents());
                            if (
                                    ModifierValidator.tokenHasMod(
                                            var,
                                            DefaultModifiers.META.getInstance()
                                    )
                            ) meta.put(t.getName(), sym);
                            else vfs.put(t.getName(), sym);
                        }
                    }
                }
            }
        }
        return new ToolingReady(vfs, exportedMap).setMeta(meta);
    }
}
