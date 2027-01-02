package com.jaiva.interpreter;

import com.jaiva.Main;
import com.jaiva.errors.interp.*;
import com.jaiva.errors.JaivaException;
import com.jaiva.errors.DebugException;
import com.jaiva.errors.Warnings;
import com.jaiva.interpreter.runtime.IConfig;
import com.jaiva.interpreter.runtime.ImportVfs;
import com.jaiva.interpreter.scope.Context;
import com.jaiva.interpreter.scope.MapValue;
import com.jaiva.interpreter.scope.Scope;
import com.jaiva.interpreter.scope.Vfs;
import com.jaiva.interpreter.symbol.fn.BaseFunction;
import com.jaiva.interpreter.symbol.var.BaseVariable;
import com.jaiva.interpreter.symbol.var.VariableType;
import com.jaiva.interpreter.symbol.Symbol;
import com.jaiva.interpreter.symbol.mod.DefaultModifiers;
import com.jaiva.interpreter.symbol.mod.ModifierValidator;
import com.jaiva.lang.Keywords;
import com.jaiva.tokenizer.tokens.*;
import com.jaiva.tokenizer.tokens.specific.TokenDefault;
import com.jaiva.tokenizer.tokens.specific.*;
import io.github.yetnt.utils.builders.AnsiColour;
import io.github.yetnt.utils.functional.consumer.ThrowableBiConsumer;
import io.github.yetnt.utils.tuple.Pair;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.*;

/**
 * The Interpreter class is one of the 3 main classes which handle Jaiva code.
 * <p>
 * It is responsible for interpreting Jaiva code and executing it.
 */
public final class Interpreter {

    /**
     * The throwIfGlobalContext method is used to check if the context is global and
     * if so, it throws an error.
     * <p>
     * This is used to handle the case where a function return or a loop control is
     * used in the global context.
     *
     * @param scope     The context of the code being interpreted.
     * @param lc         The object which caused the interuption.
     * @param lineNumber The line number of the token which caused the interuption.
     * @return Returns a new instance of the ThrowIfGlobalContext class with the
     *         given object and line number.
     * @throws WtfAreYouDoingException If the context is global
     *                                 and the object is a
     *                                 function return or a
     *                                 loop control.
     * @throws CimaException           If the context is global
     *                                 and the object is an
     *                                 error.
     */
    @NotNull
    @Contract("_, _, _ -> new")
    public static ThrowIfGlobalContext throwIfGlobalContext(Scope scope, Object lc, int lineNumber)
            throws Exception {
        if (lc instanceof ThrowIfGlobalContext) {
            lc = ((ThrowIfGlobalContext) lc).c;
        }
        if (lc instanceof DebugException dlc)
            throw dlc; // user shouldnt catch it anywhere fr.
        else if (lc instanceof Keywords.LoopControl) {
            if (scope.getCurrent() == Context.GLOBAL)
                throw new WtfAreYouDoingException(scope, "So. You tried using "
                        + (lc.toString().equals("BREAK") ? Keywords.LC_BREAK : Keywords.LC_CONTINUE)
                        + ". But like, we're not in a loop yknow? ", lineNumber);
        } else if (Primitives.isPrimitive(lc)) {
            // a function return thing then
            if (scope.getCurrent() == Context.GLOBAL)
                throw new WtfAreYouDoingException(scope,
                        "What are you trying to return out of if we're not in a function??", lineNumber);

        } else if (lc instanceof TThrowError) {
//            if (scope.current == Context.GLOBAL)
            Object message = Primitives.toPrimitive(((TThrowError) lc).getErrorMessage(), false, null, scope);
                throw new CimaException(scope, message.toString(), lineNumber);
        } else if (lc instanceof TSwitchCase && scope.getCurrent() == Context.GLOBAL) {
            throw new WtfAreYouDoingException(scope,
                    "A case for what when it never reaches a cav block??",
                    lineNumber
            );
        }
        return new ThrowIfGlobalContext(lc, lineNumber);
    }

    /**
     * The isVariableToken method checks if the given token is a variable token.
     * <p>
     * This is used to determine if the token is a variable or not.
     *
     * @param t The token to check.
     * @return Returns true if the token is a variable token, false otherwise.
     */
    public static boolean isVariableToken(Object t) {
        return t instanceof TSymbol || t instanceof TVarReassign || t instanceof TAtomicValue
                || Primitives.isPrimitive(t);
    }

    /**
     * helper method that freezes symbols on creation based on the flag.
     * @param s The symbol in question
     * @param s2 The current scope.
     */
    private static void freezeIfScopeConfig(Symbol s, @NotNull Scope s2) {
        if (s2.getConfig().freezeAll()) s.freeze();
    }

    /**
     * Handles variable operations such as creation, reassignment, and primitive
     * parsing.
     * This method processes different types of tokens representing variables or
     * operations
     * on variables and updates the provided variable storage map accordingly.
     *
     * @param t      The token representing the variable or operation to handle.
     *               This
     *               can be
     *               one of several types, including TNumberVar, TBooleanVar,
     *               TStringVar,
     *               TUnknownVar, TArrayVar, or TVarReassign.
     * @param config The configuration object containing settings for the
     *               interpreter,
     *               including the file directory and import settings.
     * @return Returns the primitive value of the token if it is not a
     *         variable-related
     *         token, or null if the operation involves variable creation or
     *         reassignment.
     * @throws Exception If an error occurs during variable handling, such as
     *                   referencing
     *                   an unknown variable, attempting to reassign a frozen
     *                   variable, or
     *                   performing an invalid operation.
     */
    @Nullable
    public static Object handleSymbols(Object t, IConfig<Object> config, Scope scope)
            throws Exception {
        // fast path
        if (
                t instanceof TSymbol &&
                        config.getImportVfs().active &&
                        (!config.getImportVfs().shouldImport(((TokenDefault<?>) t).getName().replace("F~", "")))
        ) {
            return null;
        }
        if (t instanceof TSymbol symbol)
            ModifierValidator.validateModifiers(config, scope, ((TokenDefault<?>) symbol).getLineNumber(), symbol);

        switch (t) {
            case TNumberVar tNumberVar -> {
                Object number = Primitives.toPrimitive(tNumberVar.getValue(), false, config, scope);
                if (number instanceof TThrowError) {
                    throwIfGlobalContext(scope, number, tNumberVar.getLineNumber());
                }
                BaseVariable var = BaseVariable.create(((TokenDefault<?>) t).getName(), (TokenDefault<?>) t,
                        new ArrayList<>(Collections.singletonList(number)), false);
                freezeIfScopeConfig(var, scope);
                scope.getVfs().put(tNumberVar.getName(), var);
            }
            case TBooleanVar tBooleanVar -> {
                Object bool = Primitives.toPrimitive(tBooleanVar.getValue(), false, config, scope);

                if (bool instanceof TThrowError) {
                    throwIfGlobalContext(scope, bool, tBooleanVar.getLineNumber());
                }
                BaseVariable var = BaseVariable.create(((TokenDefault<?>) t).getName(), (TokenDefault<?>) t,
                        new ArrayList<>(Collections.singletonList(bool)), false);
                freezeIfScopeConfig(var, scope);
                scope.getVfs().put(tBooleanVar.getName(), var);
            }
            case TStringVar tStringVar -> {
                Object string = Primitives.toPrimitive(tStringVar.getValue(), false, config, scope);
                if (string instanceof TThrowError) {
                    throwIfGlobalContext(scope, string, tStringVar.getLineNumber());
                }
                    BaseVariable var = BaseVariable.create(((TokenDefault<?>) t).getName(), (TokenDefault<?>) t,
                        new ArrayList<>(Collections.singletonList(string)), false);
                freezeIfScopeConfig(var, scope);
                scope.getVfs().put(tStringVar.getName(), var);
            }
            case TUnknownScalar<?, ?> tUnknownScalar -> {
                Object something = Primitives.toPrimitive(tUnknownScalar.getValue(), false, config, scope);
                Symbol var;
                if (something instanceof TThrowError) {
                    throwIfGlobalContext(scope, something, tUnknownScalar.getLineNumber());
                }
                if (something instanceof BaseFunction function) {
                    // this assigns
                    function.token.setTooltip(tUnknownScalar.getTooltip());
                    function.token.json();
                    var = function;
                }
                else
                    var = BaseVariable.create(((TokenDefault<?>) t).getName(), (TokenDefault<?>) t,
                            something instanceof ArrayList ? (ArrayList) something
                                    : new ArrayList<>(Collections.singletonList(something)),
                            something instanceof ArrayList);
                freezeIfScopeConfig(var, scope);
                scope.getVfs().put(tUnknownScalar.getName(), var);
            }
            case TArrayVar tArrayVar -> {
                ArrayList<Object> arr = new ArrayList<>();
                tArrayVar.getContents().forEach(obj -> {
                    try {
                        if (obj instanceof TThrowError) {
                            throwIfGlobalContext(scope, obj, tArrayVar.getLineNumber());
                        }
                        if (obj instanceof ArrayList) {
                            arr.add(obj);
                        } else {
                            arr.add(Primitives.toPrimitive(obj, false, config, scope));
                        }
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
                BaseVariable var = BaseVariable.create(((TokenDefault<?>) t).getName(), (TokenDefault<?>) t, arr, true);
                freezeIfScopeConfig(var, scope);
                scope.getVfs().put(tArrayVar.getName(), var);
            }
            case TFunction function -> {
                if (function instanceof TLambda)
                    return Primitives.toPrimitive(t, false, config, scope);
                String name = function.getName().replace("F~", "");
                BaseFunction func = BaseFunction.createFunction(name, function);
                freezeIfScopeConfig(func, scope);
                scope.getVfs().put(name, func);
            }
            case TVarReassign tVarReassign -> {
                MapValue mapValue = scope.getVfs().get(tVarReassign.getName());
                if (mapValue == null)
                    throw new UnknownSymbolException(
                            scope, tVarReassign
                    );
                if (MapValue.isEmpty(mapValue)
                        || (mapValue.getValue() == null || !(mapValue.getValue() instanceof BaseVariable
                        || mapValue.getValue() instanceof BaseFunction)))
                    throw new UnknownSymbolException(scope, tVarReassign);

                Symbol var = mapValue.getValue();
                if (var.isFrozen)
                    throw new FrozenSymbolException(
                            scope, var, tVarReassign.getLineNumber());

                Object o = Primitives.toPrimitive(tVarReassign.getNewValue(), false,
                        config, scope);

                if (o instanceof TThrowError)
                    throwIfGlobalContext(scope, o, tVarReassign.getLineNumber());

                if (o instanceof BaseFunction func) {
                    mapValue.setValue(cloneAndLink(tVarReassign, func, mapValue.getValue()));
                } else if (var instanceof BaseVariable v) {
                    BaseVariable newV = (BaseVariable) cloneAndLink(tVarReassign, v, mapValue.getValue());
                    mapValue.setValue(newV);
                    if (o instanceof ArrayList a) newV.a_set(a, scope);
                    else newV.s_set(o, scope);
                } else {
                    // create BaseVariable instead
                    Warnings.println(tVarReassign.getLineNumber(), "Reassigning what once was a function to a variable can cause token errors and confusion. Avoid doing this.", scope, config);
                    mapValue.setValue(cloneAndLink(tVarReassign, BaseVariable.create(tVarReassign.getName(), tVarReassign,
                            o instanceof ArrayList<?> a ? (ArrayList<Object>) a : new ArrayList<>(List.of(o)), false
                    ), mapValue.getValue()));
                }
                // so hopefully this changes the instance and yeah 👍

                if (!tVarReassign.getNewModifiers().isEmpty()) {
                    HashSet<String> mods = new HashSet<>(mapValue.getValue().getModifiers());
                    mods.addAll(tVarReassign.getNewModifiers());
                    mapValue.getValue().getModifiers().clear();
                    mapValue.getValue().getModifiers().addAll(mods);
                    ModifierValidator.validateModifiers(config, scope, tVarReassign.getLineNumber(), (TSymbol) mapValue.getValue().token);

                    if (mapValue.getValue().containsModifier(DefaultModifiers.CONSTANT))
                        mapValue.getValue().freeze();
                }

            }
            default -> {
                // here its a primitive being parsed or recursively called
                // or TVarRef or TFuncCall or TStatement
                return Primitives.toPrimitive(t, false, config, scope);
            }
        }

        return null; // return null because we are not returning anything.
    }

    public static void link(@NotNull Symbol old, @NotNull Symbol newVar) {
        newVar.setParentSymbol(old);
    }

    public static Symbol cloneAndLink(@NotNull THasModifiers modifierHolder, Symbol var, Symbol oldSym) throws CloneNotSupportedException {
        if (!modifierHolder.getModifiers().isEmpty()) {
            link(oldSym.equals(var) ? var.clone() : oldSym, var);
        }
        return var;
    }

    public static Object interpret(
            @NotNull ArrayList<Token<?>> tokens,
            @NotNull Scope scope,
            @NotNull IConfig<Object> config
    ) throws Exception {
        return interpret(tokens, scope, config, false);
    }

    /**
     * The interpret method is the main method which handles the interpretation of
     * Jaiva code.
     * <p>
     * It takes a list of tokens and a context and interprets the code accordingly.
     *
     * @param tokens The list of tokens to interpret.
     * @param scope The current scope of the array list of tokens being interpreted
     * @param config The configuration object containing settings for the
     *               interpreter,
     *               including the file directory and import settings.
     * @return Returns the result of the interpretation, which can be a value or a
     *         void class.
     * @throws Exception If an error occurs during interpretation, such
     *                   as an
     *                   unknown
     *                   variable or an invalid operation.
     */
    public static Object interpret(
            @NotNull ArrayList<Token<?>> tokens,
            @NotNull Scope scope,
            @NotNull IConfig<Object> config,
            boolean useOldScopeVfs
    ) throws Exception {
        // prepare a new vfs.
        if (!useOldScopeVfs) {
            scope.setVfs(
                    config.getImportVfs().active && scope.getCurrent() == Context.GLOBAL
                            ? new Vfs()
                            : scope.getVfs()
            );
        }

        scope.setFilePath(config.getFilePath());

//        vfs = vfs != null ? vfs.clone() : vfs;

        // Step 2: go throguh eahc token
        for (Token<?> t : tokens) {
            TokenDefault<?> token = t.value();
            // first check if we're in a debug environment
            if (config.dc.active) {
                if (config.dc.getBreakpoints().contains(token.getLineNumber())) {
                    // if we are, then we pause the execution and wait for the user to continue.
                    config.dc.print(token.getLineNumber(), null, t,  scope);
                }
                if (config.dc.stepOver.equals(new Pair<>(true, false))) {
                    config.dc.print(token.getLineNumber(), null, t, scope);
                    continue;
                } else if (config.dc.stepOver.equals(new Pair<>(false, true))) {
                    config.dc.print(token.getLineNumber(), null, t, scope);
                }
            }
            if (token instanceof TVarSwap swap) {
                // they wouldn't be anything else, but better safe then sorry.
                if (
                        swap.getLeft().getVarName() instanceof String leftName
                                && swap.getRight().getVarName() instanceof String rightName
                ) {
                    MapValue left = scope.getVfs().get(leftName);
                    MapValue right = scope.getVfs().get(rightName);

                    if (left == null) throw new UnknownSymbolException(scope, swap, false);
                    if (right == null) throw new UnknownSymbolException(scope, swap, true);

                    if (left.getValue().isFrozen) throw new FrozenSymbolException(scope, left.getValue(), swap.getLineNumber());
                    if (right.getValue().isFrozen) throw new FrozenSymbolException(scope, right.getValue(), swap.getLineNumber());

                    scope.getVfs().put(leftName, right);
                    scope.getVfs().put(rightName, left);
                } else {
                    throw new WtfAreYouDoingException(scope, "Yeah nah bro how the fuck am i gon swap something without a proper name?", swap.getLineNumber());
                }
            } else if (token instanceof TVoidValue) {
                // Well, the user placed idk by itself, so i also don't know what to do with it.
                continue;
            } else if (token instanceof TImport tImport) {
                handleTImportToken(scope, config, tImport, token);
            } else if (isVariableToken(token)) {
                Object c;
                if (token instanceof TFuncCall || token instanceof TVarRef || token instanceof TLambda)
                    c = handleSymbols(t, config, scope);
                else
                    c = handleSymbols(token, config, scope);
                if (c instanceof ThrowIfGlobalContext c2)
                    return throwIfGlobalContext(scope, c2, token.getLineNumber());
                // If it returns a meaningful value, then oh well, because in this case they
                // basically called a function that returned soemthing but dont use that value.
            } else if (token instanceof TFuncReturn tFuncReturn && !config.getImportVfs().active) {
                Object c = handleSymbols(tFuncReturn.getValue(), config, scope);
                return throwIfGlobalContext(scope, c, token.getLineNumber());
            } else if (token instanceof TLoopControl loopControl && !config.getImportVfs().active) {
                Object lc = loopControl.getType();
                return throwIfGlobalContext(scope, lc, loopControl.getLineNumber());
            } else if (token instanceof TThrowError lc && !config.getImportVfs().active) {
                return throwIfGlobalContext(scope, lc, lc.getLineNumber());
            } else if (token instanceof TWhileLoop whileLoop && !config.getImportVfs().active) {
                // while loop
                Object cond = Primitives.setCondition(whileLoop, config, scope);

                boolean terminate = false;

                while ((Boolean) cond && !terminate) {
                    Object out = Interpreter.interpret(whileLoop.getBody().lines,
                            new Scope(Context.WHILE, token, scope), config);
                    if (out instanceof ThrowIfGlobalContext old) {
                        if (old.c == Keywords.LoopControl.BREAK)
                            break;
                        if (old.c == Keywords.LoopControl.CONTINUE) {
                            cond = Primitives.setCondition(whileLoop, config, scope);
                            continue;
                        }
                        ThrowIfGlobalContext checker = throwIfGlobalContext(scope, out, old.lineNumber);
                        if (checker.c == Keywords.LoopControl.BREAK)
                            break;
                        if (checker.c == Keywords.LoopControl.CONTINUE) {
                            cond = Primitives.setCondition(whileLoop, config, scope);
                            continue;
                        }
                        return checker;
                    }

                    cond = Primitives.setCondition(whileLoop, config, scope);
                }
                // while loop
            } else if (token instanceof TIfStatement ifStatement && !config.getImportVfs().active) {
                // if statement handling below
                if (!(ifStatement.getCondition() instanceof TExpression))
                    throw new WtfAreYouDoingException(scope,
                            "Okay well idk how i will check for true in " + ifStatement,
                            token.getLineNumber());
                Object cond = Primitives.setCondition(ifStatement, config, scope);

                // if if, lol i love coding
                if ((Boolean) cond) {
                    // run if code.
                    Object out = Interpreter.interpret(ifStatement.getBody().lines,
                            new Scope(Context.IF, token, scope), config);
                    if (out instanceof ThrowIfGlobalContext g)
                        return throwIfGlobalContext(scope, out, g.lineNumber);

                } else {
                    // check for else branches first
                    boolean runElseBlock = true;
                    for (TIfStatement elseIf : ifStatement.getElseIfs()) {
                        if (!(elseIf.getCondition() instanceof TExpression))
                            throw new WtfAreYouDoingException(scope,
                                    "Okay well idk how i will check for true in " + elseIf, token.getLineNumber());
                        Object cond2 = Primitives.setCondition(elseIf, config, scope);
                        if ((Boolean) cond2) {
                            // run else if code.
                            Object out = Interpreter.interpret(elseIf.getBody().lines,
                                    new Scope(Context.ELSE, token, scope), config);
                            if (out instanceof ThrowIfGlobalContext g) {
                                return throwIfGlobalContext(scope, out, g.lineNumber);
                            }
                            runElseBlock = false;
                            break;
                        }
                    }
                    if (runElseBlock && ifStatement.getElseBody() != null) {
                        // run else block.
                        Object out = Interpreter.interpret(ifStatement.getElseBody().lines,
                                new Scope(Context.ELSE, token, scope), config);
                        if (out instanceof ThrowIfGlobalContext g) {
                            return throwIfGlobalContext(scope, out, g.lineNumber);
                        }
                    }
                }
                // if statement handling above
            } else if (token instanceof TSwitch ts && !config.getImportVfs().active) {

                Object value = Primitives.toPrimitive(
                        ts.getValue(), false,
                        config, scope
                );

                config.getiState().setUsableReplacement(true);

                Scope scope1 = new Scope(Context.SWITCH, token, scope);
                scope1.setContextSensitive(value);
                Object out = Interpreter.interpret(ts.getCases().lines,
                        scope1, config);

                if (out instanceof ThrowIfGlobalContext g) {
                    if (!(g.c instanceof TSwitchCase))
                        return throwIfGlobalContext(scope, out, g.lineNumber);
                }

                if (ts.isShouldProduceValue() && ts.getEndStatement() instanceof Token<?> t2)
                    interpret(new ArrayList<>(List.of(t2)), scope, config);

                config.getiState().setUsableReplacement(false);
                config.getiState().setSwitchStatementReplacement(null);

            } else if (token instanceof TSwitchCase tSwitchCase && !config.getImportVfs().active) {

//                if (scope.getCurrent()!=Context.SWITCH||scope.getContextSensitive() == null)
//                    throw new WtfAreYouDoingException(scope, "u aint even in like cav", tSwitchCase.getLineNumber());

                Scope scope1 = scope;
                while (scope1.getCurrent() != Context.GLOBAL) {
                    scope1 = scope1.getParent();
                    if (scope1.getCurrent() == Context.SWITCH)
                        break;
                }
                Object v = scope1.getContextSensitive();
                boolean success = false;
                ArrayList<Object> parsed = new ArrayList<>();
                for (Object obj : tSwitchCase.getCompareWith()) {
                    Object primitive = Primitives.toPrimitive(obj, false, config, scope);
                    if (tSwitchCase.getEqualityType() == TSwitchCase.EqualityType.LENGTH_EQUALS) {
                        if (!(primitive instanceof Long || primitive instanceof Integer))
                            throw new WtfAreYouDoingException(
                                    scope,
                                    "Length version uses a, you guessed it, integer!",
                                    tSwitchCase.getLineNumber()
                            );
                    }
                    parsed.add(primitive);
                }

                if (!tSwitchCase.isDefaultCase()) {
                    success = switch (tSwitchCase.getEqualityType()) {
                        case EQUALS -> parsed.stream().anyMatch(s -> s.equals(v));
                        case NOT_EQUALS -> parsed.stream().noneMatch(s -> s.equals(v));
                        case LENGTH_EQUALS -> {
                            if (v instanceof ArrayList<?> a)
                                yield parsed.stream().anyMatch(s -> s.equals(a.size()));
                            else if (v instanceof String str)
                                yield parsed.stream().anyMatch(s -> s.equals(str.length()));
                            else
                                throw new WtfAreYouDoingException(
                                        scope,
                                        "Yeah we can get the length of a " + InterpreterException.friendlyName(v.getClass()),
                                        tSwitchCase.getLineNumber()
                                );

                        }
                    };
                } else success = true;

                if (success) {
                    if (
                            tSwitchCase.getExecute() instanceof TAtomicValue
                                    || Primitives.isPrimitive(tSwitchCase.getExecute())
                            || (
                                    tSwitchCase.getExecute() instanceof ArrayList<?> a
                                            && (a.getFirst() instanceof TAtomicValue||Primitives.isPrimitive(a.getFirst()))
                            )
                    ) {
                        Object execute = tSwitchCase.getExecute();
                        if (execute instanceof ArrayList<?> a) {
                            execute = a.getFirst();
                        }
                        config.getiState().setSwitchStatementReplacement(
                                Primitives.toPrimitive(
                                        execute,
                                        false,
                                        config, scope
                                )
                        );
                    } else {

                        ArrayList<Token<?>> toks = null;
                        try {
                            toks = tSwitchCase.getExecute() instanceof ArrayList<?> t2
                                    && t2.getFirst() instanceof Token
                                    ? (ArrayList<Token<?>>) tSwitchCase.getExecute()
                                    : new ArrayList<>(List.of((Token<?>) tSwitchCase.getExecute()));
                        } catch (Exception e) {
                            throw new WtfAreYouDoingException(
                                    scope, "Brother You should put a statement in the when neh.",
                                    tSwitchCase.getLineNumber()
                            );
                        }
                        Interpreter.interpret(toks, scope, config);
                    }

                    if (tSwitchCase.isShortCircuit())
                        return throwIfGlobalContext(scope, tSwitchCase, tSwitchCase.getLineNumber());
                }

            } else if (token instanceof TForLoop tForLoop && !config.getImportVfs().active) {
                // for loop
                handleSymbols(tForLoop.getVariable(), config, scope);
                Object vObject = scope.getVfs().get(tForLoop.getVariable().getName()).getValue();
                if (!(vObject instanceof BaseVariable v))
                    throw new WtfAreYouDoingException(scope, vObject, BaseVariable.class,
                            tForLoop.getLineNumber());
                if (tForLoop.getArray() != null && tForLoop.getIncrement() == null && tForLoop.getCondition() == null) {
                    // for each
                    MapValue mapValue = scope.getVfs().get(tForLoop.getArray().getVarName());
                    if (mapValue == null || !((mapValue.getValue()) instanceof BaseVariable))
                        throw new UnknownSymbolException(scope, tForLoop.getArray());
                    BaseVariable arr = (BaseVariable) mapValue.getValue();

                    if (arr.variableType != VariableType.ARRAY
                            && arr.variableType != VariableType.A_FUCKING_AMALGAMATION
                            && !(arr.s_get() instanceof String))
                        throw new WtfAreYouDoingException(scope,
                                "Ayo that variable argument on " + tForLoop.getLineNumber() + " gotta be an array.",
                                token.getLineNumber());

                    List<Object> list = (arr.s_get() instanceof String)
                            // Type String[] of the last argument to method asList(Object...) doesn't
                            // exactly match the vararg parameter type. Cast to Object[] to confirm the
                            // non-varargs invocation, or pass individual arguments of type Object for a
                            // varargs invocation.
                            ? Arrays.asList(((String) arr.s_get()).split(""))
                            : arr.a_getAll();

                    for (Object o : list) {
                        v.s_set(o, scope);
                        Object out = Interpreter.interpret(tForLoop.getBody().lines,
                                new Scope(Context.FOR, token, scope), config);
                        if (out instanceof ThrowIfGlobalContext g) {
                            if (g.c == Keywords.LoopControl.BREAK)
                                break;
                            if (g.c == Keywords.LoopControl.CONTINUE)
                                continue;
                            return throwIfGlobalContext(scope, out, g.lineNumber);
                        }
                    }
                } else {
                    // normal for loop.
                    assert tForLoop.getIncrement() != null;
                    Object increment =
                            tForLoop.getIncrement() instanceof String tF
                                    ? tF.charAt(0)
                                    : tForLoop.getIncrement();
                    ThrowableBiConsumer<
                            Object, Scope, InterpreterException
                            > consumer = v.variableType == VariableType.ARRAY ?  v::a_objSet : v::s_set;

                    Object cond = Primitives.setCondition(tForLoop, config, scope);
                    while ((Boolean) cond) {

                        Object out = Interpreter.interpret(tForLoop.getBody().lines,
                                new Scope(Context.FOR, token, scope), config);
                        if (out instanceof ThrowIfGlobalContext g) {
                            if (g.c == Keywords.LoopControl.BREAK)
                                break;
                            if (g.c == Keywords.LoopControl.CONTINUE) {
                                handleColonzieLoopIncrementExpresion(
                                        consumer, increment, v, config, scope
                                );
                                cond = Primitives.setCondition(tForLoop, config, scope);
                                continue;
                            }
                            return throwIfGlobalContext(scope, out, g.lineNumber);
                        }
                        handleColonzieLoopIncrementExpresion(
                                consumer, increment, v, config, scope
                        );
                        cond = Primitives.setCondition(tForLoop, config, scope);
                    }
                }

                scope.getVfs().remove(v.name);
                // for loop
            } else if (token instanceof TTryCatch throwError && !config.getImportVfs().active) {

                Vfs errorVfs = scope.getVfs().clone();
//                errorVfs.entrySet().removeIf(vf -> !vf.getKey().contains("error"));

                String varName = "error";

                try {
                    Object out = Interpreter.interpret(throwError.getTryBlock().lines,
                            new Scope(Context.TRY, token, scope), config);
                    if (out instanceof ThrowIfGlobalContext g) {
                        if (g.c instanceof Keywords
                                || isVariableToken(g.c)) {
                            return throwIfGlobalContext(scope, out, g.lineNumber);
                        } else if (g.c instanceof TThrowError err) {
                            scope.getVfs().put(varName,
                                    BaseVariable.create(
                                            varName,
                                            new TStringVar(
                                                    varName, err.getErrorMessage().toString(),
                                                    new ArrayList<>(List.of("const")),
                                                    err.getLineNumber()),
                                            new ArrayList<>(Collections.singletonList(
                                                    err.getErrorMessage())),
                                            false));
                            Object out2 = Interpreter.interpret(throwError.getCatchBlock().lines,
                                    new Scope(Context.CATCH, token, scope),
                                    config);
                            scope.getVfs().remove(varName);
                            if (out2 instanceof ThrowIfGlobalContext g2)
                                return throwIfGlobalContext(scope, out2, g2.lineNumber);

                            // return void.class;
                        }
                    }
                } catch (JaivaException e) {
                    // catch any exception, and call the catch block with the error.

                    String string = AnsiColour.remove(e.getMessage());
                    scope.getVfs().put(varName,
                            BaseVariable.create(
                                    varName,
                                    new TStringVar(
                                            varName, string,
                                            new ArrayList<>(List.of("const")),
                                            throwError.getCatchBlock().lineNumber),
                                    new ArrayList<>(Collections.singletonList(
                                            string)),
                                    false));
                    Object out2 = Interpreter.interpret(throwError.getCatchBlock().lines,
                            new Scope(Context.CATCH, token, scope), config); // line
                    // 542
                    scope.getVfs().remove(varName);
                    if (out2 instanceof ThrowIfGlobalContext g2) {
                        return throwIfGlobalContext(scope, out2, g2.lineNumber);
                    }

                    // return void.class;
                }
            }
            // return contextValue;
        }
        // System.out.println("heyy");

        if (config.dc.active && scope.getCurrent() == Context.GLOBAL)
            // if we're in the global context, then we end the debugging session.
            config.dc.endOfFile(scope);

        if (config.getImportVfs().active) {
            Vfs v = new Vfs(scope.getVfs());
            v.forEach((key, m) -> {
                if (m.getVisibility() == TImport.ImportVisibility.PRIVATE) scope.getVfs().remove(key);
            });
            return v;
        }

        return config.isREPL() ? scope.getVfs() : void.class;
    }

    public static void handleTImportToken(@NotNull Scope scope, @NotNull IConfig<Object> config, @NotNull TImport tImport, TokenDefault<?> token) throws Exception {
        //                Globals g = new Globals(config);

        if (config.getImportVfs().active && tImport.getVisibility() == TImport.ImportVisibility.PRIVATE)
            return;

        Path importPath = Path.of(tImport.getFilePath());

        boolean isLib = tImport.isLib();
        String fileName = tImport.getFileName();
        int lineNumber = tImport.getLineNumber();
        ArrayList<String> symbols = tImport.getSymbols();

        Vfs vfsFromFile
                = importHandle(scope, config, fileName, isLib, importPath, lineNumber, symbols, token);
        if (vfsFromFile == null) return;

        new HashMap<>(vfsFromFile).forEach((key, m) -> {
            if (!m.getValue().token.isExportSymbol() || scope.getGlobals().getUniqueVfs().containsKey(key))
                vfsFromFile.remove(key);
        });

        vfsFromFile.forEach(
                (_, m) ->
                        m.setVisibility(tImport.getVisibility())
        );

        scope.getVfs().putAll(vfsFromFile);
    }

    @Nullable
    public static Vfs importHandle(@NotNull Scope scope, @NotNull IConfig<Object> config, String fileName, boolean isLib, Path importPath, int lineNumber, ArrayList<String> symbols, TokenDefault<?> token) throws Exception {
        Vfs vfsFromFile;
        if (scope.getGlobals().builtInGlobals.containsKey(fileName) && isLib)
            vfsFromFile = scope.getGlobals().builtInGlobals.get(fileName)
                    .load(config, scope.getGlobals());
        else {
            vfsFromFile = getVfsFromFile(scope, config, importPath, lineNumber, symbols, token);
            if (vfsFromFile == null) return null;
        }

        if (!symbols.isEmpty())
            vfsFromFile.entrySet().removeIf(e -> !symbols.contains(e.getKey()));

        return vfsFromFile;
    }

    @Nullable
    public static Vfs getVfsFromFile(@NotNull Scope scope, @NotNull IConfig<Object> config, @NotNull Path importPath, int lineNumber, ArrayList<String> symbols, TokenDefault<?> token) throws Exception {
        Vfs vfsFromFile;
        // Check if the path is not absolute
        if (!importPath.isAbsolute())
            // Resolve it relative to the current file's directory,
            // then normalise to tidy up any relative path elements.
            importPath = config.getFileDirectory().resolve(importPath).normalize();

        importPath = importPath.toAbsolutePath();

        ArrayList<Token<?>> tks;
        try {
            tks = Main.parseTokens(importPath.toString(), true);
        } catch (JaivaException e) {
            throw new TseaException(scope, lineNumber, e);
        }

        if (tks.isEmpty()) return null;

        IConfig<Object> newConfig = new IConfig<>(config.getSanitisedArgs(), importPath.toString());

        newConfig.setImportVfs(new ImportVfs(true, symbols)); // This tells the interpreter to only parse exported symbols. (Functions
        // and variables)

        try {
            vfsFromFile = ((Vfs) Interpreter.interpret(tks, new Scope(Context.IMPORT, token, scope), newConfig));
        } catch (JaivaException e) {
            throw new TseaException(scope, lineNumber, e);
        }

        if ((vfsFromFile == null))
            // error? maybe not yet but throw.
            throw new CatchAllException(scope,
                    importPath
                            + " either had nothing to export or something went horribly wrong.",
                    lineNumber);
        // continue;
        return vfsFromFile;
    }

    public static void handleColonzieLoopIncrementExpresion(
            ThrowableBiConsumer<
                                Object, Scope, InterpreterException
                                > consumer, Object in, BaseVariable v, IConfig<Object> config, Scope scope
            ) throws Exception{

        Object val;
        if (in instanceof Character c) {
            val = switch (v.s_get()) {
                case Integer i -> i + (c == '+' ? 1 : -1);
                case Long i -> i + (c == '+' ? 1 : -1);
                case Double i -> i + (c == '+' ? 1 : -1);
                case null, default -> throw new WtfAreYouDoingException(
                        scope, "did you just try to increment " + v.name + " when it's not even a" +
                        " number?", v.token.getLineNumber()
                );
            };
        } else {
            val = Primitives.toPrimitive(
                    in, false, config, scope
            );
        }

        consumer.apply(val, scope);
    }
}
