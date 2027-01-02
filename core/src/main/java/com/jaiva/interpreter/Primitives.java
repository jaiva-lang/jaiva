package com.jaiva.interpreter;

import com.jaiva.errors.interp.*;
import com.jaiva.errors.Warnings;
import com.jaiva.interpreter.runtime.IConfig;
import com.jaiva.interpreter.scope.MapValue;
import com.jaiva.interpreter.scope.Scope;
import com.jaiva.interpreter.symbol.*;
import com.jaiva.interpreter.symbol.var.BaseVariable;
import com.jaiva.interpreter.symbol.var.VariableType;
import com.jaiva.interpreter.symbol.fn.BaseFunction;
import com.jaiva.interpreter.symbol.fn.CallProperties;
import com.jaiva.interpreter.symbol.mod.DefaultModifiers;
import com.jaiva.lang.EscapeSequence;
import com.jaiva.tokenizer.jdoc.JDoc;
import com.jaiva.tokenizer.tokens.TConditional;
import com.jaiva.tokenizer.tokens.TReference;
import com.jaiva.tokenizer.tokens.TValue;
import com.jaiva.tokenizer.tokens.Token;
import com.jaiva.tokenizer.tokens.metadata.THasLineage;
import com.jaiva.tokenizer.tokens.metadata.farg.FunctionArg;
import com.jaiva.tokenizer.tokens.metadata.farg.SyntheticFuncArg;
import com.jaiva.tokenizer.tokens.specific.TokenDefault;
import com.jaiva.tokenizer.tokens.specific.*;
import io.github.yetnt.utils.builders.AnsiColour;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * The Primitives class is a utility class that provides methods for resolving
 * string operations, converting tokens to primitives, and evaluating conditions
 * for various statements in the Jaiva programming language.
 * <p>
 * It includes methods for handling arithmetic and boolean operations, as well
 * as
 * parsing and evaluating conditions in loops and if statements.
 * <p>
 */
public final class Primitives {
    /**
     * Checks if a given {@link Symbol} has a {@link SymbolConfig} annotation and prints
     * deprecation or experimental warnings if applicable.
     *
     * @param s The {@link Symbol} to check for annotations.
     */
    private static void checkSymbolAnnotation(Symbol s, int lineNumber, Scope scope, IConfig<Object> config) throws NoWarningsException {
        if (s == null) return;
        if (s.containsModifier(DefaultModifiers.META))
            Warnings.println(
                    lineNumber,
                    s.name + " has the metadata modifier, implying it's usage is discouraged as it only exists " +
                            "for tooling purposes.",
                    scope, config
            );
        Class<?> actual = s.getClass();
        SymbolConfig c = actual.getAnnotation(SymbolConfig.class);
        TokenDefault<?> token = s.token;
        JDoc doc = JDoc.from(token.getTooltip());
        if (!Objects.isNull(c) || !Objects.isNull(doc)) {
            String depStr = Objects.isNull(doc) ? "" : doc.getDeprecatedString();
            boolean probablyHasAnnotation = !Objects.isNull(c);
            if (!depStr.isEmpty() || (probablyHasAnnotation && c.deprecated())) {
                Warnings.println(
                        lineNumber,
                        s.name + " is deprecated. " + AnsiColour.printInline(depStr, AnsiColour.FONT.BOLD, AnsiColour.FONT.UNDERLINE, AnsiColour.FONT.ITALIC),
                        scope, config
                );
            }

            if (probablyHasAnnotation) {
                if (c.experimental()) {
                    Warnings.println(
                            lineNumber,
                            s.name + " is marked as experimental. Be careful!!",
                            scope, config
                    );
                }
                if (c.unsafe()) {
                    Warnings.println(
                            lineNumber,
                            s.name + " has been marked unsafe. I hope you know what you're doing.",
                            scope, config
                    );
                }
            }
        }
    }

    /**
     * The bane of my existence
     * The method that turns scrambled TStatement, TFuncCall, TVarRef and primitives
     * into... primitives.
     * <p>
     * It essentially un
     * 
     * @param token the token or primitive in question
     * @param returnName Boolean flag which tells this method to only return the name of whatever you're trying to parse.
     * @param config Interpreter config
     * @param scope Context Trace
     * @return A primitive, which can be either a number, string, boolean, array, function reference or idk.
     * @throws UnknownSymbolException      when the
     *                                       TVarRef cannot be
     *                                       found.
     * @throws TExpressionResolutionException
     *                                       when
     *                                       one of the sides
     *                                       of a
     *                                       {@link TExpression}
     *                                       cannot be resolved
     *                                       to a
     *                                       primitive.
     * @throws WtfAreYouDoingException
     *                                       when you try
     *                                       use a function as
     *                                       a
     *                                       variable or a
     *                                       variable as a
     *                                       function.
     * @throws WeirdAhhFunctionException
     *                                       when the
     *                                       function name
     *                                       cannot be turned
     *                                       into a proper ting
     *                                       yknow
     */
    public static Object toPrimitive(Object token, boolean returnName,
                                     IConfig<Object> config, Scope scope)
            throws Exception {
        Object parsed = token instanceof Token<?> ? ((Token<?>) token).value() : token;
        switch (parsed) {
            case TLambda lambda -> {
                return BaseFunction.createLambda(lambda.getName(), lambda, scope);
            }
            case TExpression tExpression -> {
                // If the input is a TStatement, resolve the lhs and rhs.
                Object lhs = toPrimitive(tExpression.getlHandSide(), false, config, scope);
                String op = tExpression.getOp();
                Object rhs = toPrimitive(tExpression.getrHandSide(), false, config, scope);

                Object sTuff = PrimitivesMath.resolveOverloadedOperators(lhs, rhs, op, tExpression, scope, config);
                if (sTuff != void.class)
                    return sTuff; // it did yipeeeeeeeeeee

                // Check the input type, where input 1 is arithmetic, and 0 is boolean.
                if (tExpression.getStatementType() == 1 || (op.equals("|") || op.equals("&"))) {
                    // check input first of all
                    if (!(lhs instanceof Integer) && !(lhs instanceof Double) && !(lhs instanceof Long))
                        throw new TExpressionResolutionException(scope,
                                tExpression, "left hand side",
                                lhs.toString());
                    if (!(rhs instanceof Integer) && !(rhs instanceof Double) && !(rhs instanceof Long))
                        throw new TExpressionResolutionException(scope,
                                tExpression, "right hand side",
                                rhs.toString());

                    // For the following if, thanks to the above condition
                    // if one is an integer then the other is an integer too
                    Object v = PrimitivesMath.handleNumOperations(op, lhs, rhs, tExpression.getLineNumber(), scope);
                    if (!(v instanceof TVoidValue))
                        return v;
                } else {
                    // In this else branch, the type is boolean logic
                    switch (op) {
                        case "&&", "||" -> {
                            // if the logic operator is one of these naturally, the input has to be boolean
                            // check input first of all
                            if (!(lhs instanceof Boolean))
                                throw new TExpressionResolutionException(scope,
                                        tExpression, "left hand side",
                                        lhs.toString());
                            if (!(rhs instanceof Boolean))
                                throw new TExpressionResolutionException(scope,
                                        tExpression, "right hand side",
                                        rhs.toString());

                            switch (op) {
                                case "&&":
                                    return ((Boolean) lhs) && ((Boolean) rhs);
                                case "||":
                                    return ((Boolean) lhs) || ((Boolean) rhs);
                            }
                        }
                        case ">=", "<=", "<", ">" -> {
                            return PrimitivesMath.compareStuff(scope, tExpression, lhs, rhs, op);
                        }
                        case "=", "!=" -> {
                            // here, the inputs can be either a
                            // int, double, boolean or string.
                            // check input first of all
                            if (!(isPrimitive(lhs)))
                                throw new TExpressionResolutionException(scope,
                                        tExpression, "left hand side",
                                        lhs.toString());
                            if (!(isPrimitive(rhs)))
                                throw new TExpressionResolutionException(scope,
                                        tExpression, "right hand side",
                                        rhs.toString());

                            // for TVoidValue, set to void.class
                            // Not needed since TVoidValue.equals is overridden to just be instance check.
//                            if (rhs instanceof TVoidValue)
//                                rhs = void.class;
//                            if (lhs instanceof TVoidValue)
//                                lhs = void.class;

                            // handle ALL types.
//                            if (lhs instanceof ArrayList<?> arr && rhs instanceof ArrayList<?> arr2) {
//                                arr.equals()
//                            }
                            switch (op) {
                                case "=":
                                    return lhs.equals(rhs);
                                case "!=":
                                    return !lhs.equals(rhs);
                            }
                        }
                    }

                }
            }
            case TVarRef tVarRef -> {
                // just find the reference in the table and return whatever it is
                if (returnName) {
                    Object t = toPrimitive(tVarRef.getVarName(), returnName, config, scope);
                    if (t instanceof String)
                        return t;
                }
                MapValue v = scope.getVfs().get(tVarRef.getVarName() instanceof Token<?>
                        ? toPrimitive(tVarRef.getVarName(), true, config,
                        scope)
                        : (tVarRef).getVarName());
                Object index = (tVarRef).getIndex() == null ? null : toPrimitive(tVarRef.getIndex(), false, config, scope);
                if (index != null && (Integer) index <= -1)
                    throw new WtfAreYouDoingException(scope,
                            "Now tell me, how do you access negative data in ana array?",
                            tVarRef.getLineNumber());
                if (v == null)
                    throw new UnknownSymbolException(scope, tVarRef);
                Symbol s = symbolLineage(scope, config, v.getValue(), tVarRef);
                if (!(s instanceof BaseVariable variable)) {
                    if (s instanceof BaseFunction) {
                        if (index == null)
                            return s;
                        // in this case, index is something so we need to call the function and it
                        // SHOULD return an array.
                        // therefore, we want to call toPrimitive on it again
                        // If we got BaseFunction, that means tVarRef.varName is a TFuncCall.
                        Object ret = toPrimitive(tVarRef.getVarName(), false, config, scope);
                        if (!(ret instanceof ArrayList))
                            throw new WtfAreYouDoingException(scope,
                                    "The function you used there did not return an array, and you expect to be able to index into that?",
                                    tVarRef.getLineNumber());
                        return ((ArrayList<?>) ret).get((Integer) index) instanceof ArrayList && tVarRef.getLength()
                                ? ((ArrayList<?>) ((ArrayList<?>) ret).get((Integer) index)).size()
                                : ((ArrayList<?>) ret)
                                .get((Integer) index);
                    } else {
                        throw new WtfAreYouDoingException(scope, s, BaseVariable.class,
                                tVarRef.getLineNumber());
                    }
                }
                checkSymbolAnnotation(variable, tVarRef.getLineNumber(), scope, config);
                if (index != null && (variable.variableType == VariableType.ARRAY
                        || variable.variableType == VariableType.A_FUCKING_AMALGAMATION
                        || tVarRef.getVarName() instanceof TVarRef)) {
                    // it's an array ref, where we have an index
                    ArrayList<Object> arr = variable.a_getAll();
                    if (tVarRef.getVarName() instanceof Token) {
                        Object t = Primitives.toPrimitive(tVarRef.getVarName(), returnName,
                                config, scope);
                        if (t instanceof ArrayList) arr = (ArrayList) (t);
                        else if (t instanceof String) return t;
                    }
                    if (arr.size() <= (Integer) index)
                        throw new WtfAreYouDoingException(scope,
                                "Bro you're tryna access more data than there is in " + variable.name, tVarRef.getLineNumber());
                    return arr.get((Integer) index) instanceof ArrayList && tVarRef.getLength()
                            ? ((ArrayList<?>) arr.get((Integer) index)).size()
                            : arr
                            .get((Integer) index);
                } else if (index == null && (variable.variableType == VariableType.ARRAY
                        || variable.variableType == VariableType.A_FUCKING_AMALGAMATION)) {
                    // return the arraylist of variables. and hope something up the chain catches
                    // the array list.
                    // that's what we assume to happen since they just like passed a reference yknow.
                    return tVarRef.getLength() ? variable.a_size() : variable.a_getAll();
                } else {
                    // normal variable ref, return it
                    try {
                        if (variable.isPreferArray() && variable.a_getAll() != null) {
                            return tVarRef.getLength() ? variable.a_size() : index instanceof Integer i ? variable.a_get(i) : variable.a_getAll();
                        } else {
                            if (variable.s_get() instanceof String vs) return tVarRef.getLength() ? vs.length()
                                    : (index instanceof Integer newI) ? vs.charAt(newI) + "" : variable.s_get();
                            else
                                return variable.s_get();
                        }

                    } catch (IndexOutOfBoundsException e) {
                        // user gave an invalid index.
                        throw new WtfAreYouDoingException(scope,
                                "I don't think " + variable.name + " has a position " + index,
                                tVarRef.getLineNumber());
                    }
                }

            }
            case TSyntheticArgFuncCall syntheticArgCall -> {
                if (returnName) {
                    Object t = toPrimitive(syntheticArgCall.getFunctionName(), true, config, scope);
                    if (t instanceof String) return t;
                }

                // look at the scopes to find the function this probably is defined in.
                String name = syntheticArgCall.getFunctionName();
                TFuncCall funcCall = null;
                int lineage = syntheticArgCall.getLineageIndexAmount();
                Scope scope1 = scope;

                while (!scope1.isGlobalScope()) {
                    if (scope1.getToken() instanceof TFunction func) {
                        // I want the get.
                        Optional<FunctionArg> first = func.getArgs().stream().filter(
                                s ->
                                        s instanceof SyntheticFuncArg syn && syn.getName().equals(name)
                        ).findFirst();
                        if (first.isPresent()) {
                            if (lineage != 0) {
                                lineage = lineage - 1;
                            } else {
                                SyntheticFuncArg arg = (SyntheticFuncArg) first.get();
                                funcCall = arg.getFuncCall();
                                break;
                            }
                        }
                    }
                    scope1 = scope1.getParent();
                }

                if (funcCall == null)
                    throw new WtfAreYouDoingException(
                            scope,
                            "Brother in christ, what are you even trying to call??",
                            syntheticArgCall.getLineNumber()
                    );

                return toPrimitive(
                        funcCall,
                        false,
                        config,
                        scope
                );
            }
            case TFuncCall tFuncCall -> {
                if (returnName) {
                    Object t = toPrimitive(tFuncCall.getFunctionName(), true, config, scope);
                    if (t instanceof String)
                        return t;
                }
                Object funcName = toPrimitive(tFuncCall.getFunctionName() instanceof Token
                        ? toPrimitive(tFuncCall.getFunctionName(), true, config,
                        scope)
                        : tFuncCall.getFunctionName(), false, config, scope);

                BaseFunction function = null;
                MapValue v = null;

                if (funcName instanceof BaseFunction f)
                    function = f;
                else {
                    if (!(funcName instanceof String name))
                        throw new WeirdAhhFunctionException(scope, tFuncCall);
                    if (!(tFuncCall.getFunctionName() instanceof String)) {
                        Object j = toPrimitive(tFuncCall.getFunctionName(), false, config, scope);
                        if (j instanceof BaseFunction) function = (BaseFunction) j;
                        else return j;
                    }
                    v = scope.getVfs().get(name);
                    if (v == null)
                        throw new UnknownSymbolException(scope, tFuncCall);

                    if (tFuncCall.getFunctionName() instanceof Token) {
                        Object t = toPrimitive(tFuncCall.getFunctionName(),
                                returnName, config, scope);
                        if (t instanceof BaseFunction) function = (BaseFunction) (t);
                        else if (t instanceof String) return t;
                    }

                }

                boolean checkedLineage = false;

                if (v != null && v.getValue() instanceof BaseVariable bn) {
                    if (bn.s_get() instanceof Symbol as) {
                        Symbol sym = symbolLineage(scope, config, as, tFuncCall);
                        if (sym instanceof BaseFunction f) {
                            function = f;
                            checkedLineage = true;
                        } else
                            throw new WtfAreYouDoingException(scope,
                                    "You are trying to use the variable " + bn.name + " as a function.",
                                    tFuncCall.getLineNumber());
                    } else
                        throw new WtfAreYouDoingException(scope,
                                "You are trying to use the variable " + bn.name + " as a function.",
                                tFuncCall.getLineNumber());
                }

                function = function != null ? function : (BaseFunction) v.getValue();
                if (!checkedLineage) function = (BaseFunction) symbolLineage(scope, config, function, tFuncCall);
                checkSymbolAnnotation(function, tFuncCall.getLineNumber(), scope, config);

                ArrayList<Object> args = BaseFunction.resolveSpreadOperator(function, tFuncCall, config, scope);
                ArrayList<Object> newArgs = new ArrayList<>();

                if (function.isEvaluateParamsEarly()) {
                    if (args.size() != 1 || args.getFirst() != null) {
                        for (Object arg : args) {
                            if (arg == null)
                                newArgs.add(Token.voidValue(tFuncCall.getLineNumber()));
                            else
                                newArgs.add(toPrimitive(arg, false, config, scope));
                        }
                    }
                } else {
                    newArgs = args;
                }

                Object returnValue = function.call(
                        new CallProperties(tFuncCall, newArgs, config, scope));
                if (returnValue instanceof ThrowIfGlobalContext c) {
                    if (isPrimitive(c.c))
                        returnValue = c.c;
                    else
                        return Interpreter.throwIfGlobalContext(scope, c, tFuncCall.getLineNumber());
                }
                return returnValue instanceof String && tFuncCall.getLength()
                        ? EscapeSequence.fromEscape((String) returnValue, tFuncCall.getLineNumber()).length()
                        : returnValue instanceof ArrayList && tFuncCall.getLength() ? ((ArrayList<?>) returnValue).size()
                        : returnValue;
            }
            case TSwitchReplacement tSwitchReplacement -> {
                // see if replacement exist
                if (!config.getiState().isUsableReplacement())
                    throw new WtfAreYouDoingException(
                            scope, "Why are you use $_cav?",
                            tSwitchReplacement.getLineNumber()
                    );
                return
                        config.getiState().getSwitchStatementReplacement() == null
                                ? Token.voidValue(tSwitchReplacement.getLineNumber())
                                : toPrimitive(config.getiState().getSwitchStatementReplacement(), false, config, scope);
            }
            case TTernary ternary -> {
                // parse the condition.
                Object condition = setCondition(ternary, config, scope);

                if ((Boolean) condition)
                    return toPrimitive(ternary.getTrueExpr(), false, config, scope);
                else
                    return toPrimitive(ternary.getFalseExpr(), false, config, scope);
            }
            case TSnippetString snippetString -> {
                StringBuilder builder = new StringBuilder();
                for (Object obj : snippetString.getOrder()) {
                    if (obj instanceof String s) {
                        builder.append(s);
                    } else if (obj instanceof Integer integer) {
                        builder.append(ToString.toString(
                                toPrimitive(snippetString.getSnippets().get(integer), false, config, scope)
                        ));
                    }
                }
                return builder.toString();
            }
            default -> {
                // Primitives include: Boolean, Integer, Double, String, TVoidValue, ArrayList
                // If we got here, then
                // its not a token so its def jus a primitive, so we wanna parse it as a
                // primitive.
                // also for the above recursive call where it may already be a primitive.
                return switch (token) {
                    case String s -> EscapeSequence.fromEscape(s, -1);
                    case Integer i -> i;
                    case Long l -> l;
                    case Double d ->
                            scope.getConfig().perfectDoubles() && d == Math.rint(d)
                                ? (int) d.doubleValue() : d;
                    case TVoidValue v -> v;
                    case Boolean b -> b;
                    case BaseFunction f -> f;
                    case ArrayList a -> {
                        ArrayList<Object> parsedArr = new ArrayList<>();
                        for (Object o : a) {
                            parsedArr.add(toPrimitive(o, false, config, scope));
                        }
                        yield parsedArr;
                    }
                    default -> void.class;
                };
            }
        }
        return void.class;
    }

    private static Symbol symbolLineage(Scope scope, IConfig<Object> config, Symbol symbol, @NotNull TReference ref)
            throws SymbolLineageExplorerException {
        int amount = ref.getLineageIndexAmount();

        if (amount == 0) return symbol;
        if (symbol.getParentSymbol() == null)
            throw new SymbolLineageExplorerException(
                    scope, ((TokenDefault) ref).getLineNumber(), symbol
            );
        while (amount > 0) {
            if (symbol.getParentSymbol() == null)
                throw new SymbolLineageExplorerException(
                        scope,
                        ((TokenDefault) ref).getLineNumber(),
                        amount, amount-1, symbol
                );
            symbol = symbol.getParentSymbol();
            amount--;
        }
        return symbol;
    }

    /**
     * Checks if the given object is a primitive type (Boolean, Integer, Double, String, or TVoidValue).
     * @param t The object to be checked.
     * @return True if the object is a primitive type, false otherwise.
     */
    public static boolean isPrimitive(Object t) {
        return t instanceof Boolean || t instanceof Integer || t instanceof Long || t instanceof BaseFunction
                || t instanceof Double || t instanceof String || t instanceof ArrayList<?> || t instanceof TValue;
    }

    /**
     * Evaluates and sets the condition for a `TForLoop`, `TWhileLoop`,
     * `TIfStatement` and `TTernary` statement.
     *
     * @param t   The Object containing the condition to be evaluated.
     * @param config THe interpreter configuration instance
     * @param scope Scope
     * @return The evaluated condition as an `Object`. The returned value is
     *         expected
     *         to be a `Boolean`.
     * @throws Exception If the condition cannot be resolved to a `Boolean` or if
     *                   there is an error during variable handling or parsing.
     */
    @NotNull
    public static Object setCondition(TokenDefault<?> t, IConfig<Object> config, Scope scope) throws Exception {
        Object c;

        if (t instanceof TConditional conditional)
            c = conditional.getConditionToken();
        else
            c = null;


        Object condition = Interpreter.handleSymbols(c, config, scope);

        if (!(condition instanceof Boolean)) {
            assert condition != null;
            assert c != null;
            throw new TExpressionResolutionException(scope,
                    t, c instanceof Token<?>(Object value) ? (TExpression) value : ((TExpression) c),
                    "boolean", condition.getClass().getName());
        }

        return condition;
    }

}
