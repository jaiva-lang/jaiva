package com.jaiva.interpreter.symbol.fn;

import com.jaiva.errors.JaivaException;
import com.jaiva.errors.interp.UnknownSymbolException;
import com.jaiva.errors.interp.WtfAreYouDoingException;
import com.jaiva.interpreter.*;
import com.jaiva.interpreter.libBuilders.func.FunctionBuilder;
import com.jaiva.interpreter.scope.Context;
import com.jaiva.interpreter.scope.MapValue;
import com.jaiva.interpreter.scope.Scope;
import com.jaiva.interpreter.scope.Vfs;
import com.jaiva.interpreter.symbol.var.BaseVariable;
import com.jaiva.interpreter.symbol.Symbol;
import com.jaiva.interpreter.symbol.mod.DefaultModifiers;
import com.jaiva.lang.EscapeSequence;
import com.jaiva.tokenizer.tokens.metadata.farg.DefaultFuncArg;
import com.jaiva.tokenizer.tokens.metadata.farg.FunctionArg;
import com.jaiva.tokenizer.tokens.Token;
import com.jaiva.tokenizer.tokens.metadata.farg.SyntheticFuncArg;
import com.jaiva.tokenizer.tokens.specific.*;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;

/**
 * A function
 * that is defined by the user at runtime.
 */
public sealed class DefinedFunction extends BaseFunction permits LinkedFunction, Lambda {

    DefinedFunction(String name, TFunction token) {
        super(name, token);
    }

    DefinedFunction(FunctionBuilder functionBuilder) {
        super(functionBuilder);
    }

    @Override
    public Object call(@NotNull CallProperties callProperties)
            throws Exception {
        // tFuncCall contains the the token, we pass it for any extra checks we need to
        // do later.
        // params contains the input for the function.
        // this DefinedFunction, contains a TFunction where we need to check the params
        // so we can make name value pairs.
//        checkParams(callProperties.toCheckParams());
        ArrayList<FunctionArg> params = ((TFunction) this.token).getArgs();
//        ArrayList<String> paramNames = ((TFunction) this.token).args.stream().map(FunctionArg::getName).collect(Collectors.toCollection(ArrayList::new));
        Vfs newVfs = callProperties.scope().getVfs().clone();
        Scope scope = new Scope(Context.FUNCTION, token, callProperties.scope(), newVfs);
        if (((TFunction) this.token).isVarArgs()) {
            ArrayList<Object> varArgsArr = new ArrayList<>();
            // below if because a single null param is, not supposed to be even possible, but here we are.
            if (!callProperties.params().isEmpty())
                for (Object o : callProperties.params()) {
                    // Parse each param
                    if (o instanceof String)
                        o = EscapeSequence.fromEscape((String) o, callProperties.getLineNumber());
                    varArgsArr.add(Primitives.toPrimitive(o, false, callProperties.config(), callProperties.scope()));
                }
            newVfs.put(params.getFirst().getName(), new BaseVariable(params.getFirst().getName(),
                    new TArrayVar(params.getFirst().getName(), varArgsArr, params.getFirst().getModifiers(), callProperties.getLineNumber()),
                    varArgsArr));
        } else {
            checkParams(callProperties.toCheckParams());
            for (int i = 0; i < params.size(); i++) {
                FunctionArg param = params.get(i);
                String name = param.getName();
                Object value;
                try {
                    value = callProperties.params().get(i);
                } catch (IndexOutOfBoundsException e) {
                    // optional as we checked params above, so set it to TVoidValue
                    value = Token.voidValue(callProperties.getLineNumber());
                }
                if (param instanceof DefaultFuncArg defaultFuncArg) {
                    if (value instanceof TVoidValue) {
                        value = Primitives.toPrimitive(
                                defaultFuncArg.getDefaultValue(),
                                false, callProperties.config(), callProperties.scope()
                        );
                    }
                }
                if (value instanceof String)
                    value = EscapeSequence.fromEscape((String) value, callProperties.getLineNumber());
                Object wrappedValue = Token.voidValue(callProperties.getLineNumber());

                if (param.isFunctional()) {
                    // value is definitely a TVarRef, so look for the function in vfs, if not found
                    // throw an error
                    // if found, createFunction aq copy of that MapValue, and name it to instead this new
                    // name and add to the vfs.
                    if (value instanceof TLambda) wrappedValue = Primitives.toPrimitive(value, false, callProperties.config(), callProperties.scope());
                    else if (value instanceof BaseFunction f) wrappedValue = f;
                    if ((value instanceof Token<?> && ((Token<?>) value).value() instanceof TVarRef tVarRef)) {
                        MapValue v = callProperties.scope().getVfs().get(tVarRef.getVarName());
                        if (v == null)
                            throw new UnknownSymbolException(callProperties.scope(), tVarRef);
                        if (!(v.getValue() instanceof BaseFunction))
                            throw new WtfAreYouDoingException(callProperties.scope(), v.getValue(), BaseFunction.class,
                                    tVarRef.getLineNumber());
                        wrappedValue = v.getValue();
                    } else if (!(value instanceof BaseFunction))
                        throw new WtfAreYouDoingException(callProperties.scope(), value, BaseFunction.class,
                                callProperties.getLineNumber());

                    wrappedValue = Interpreter.cloneAndLink(param, (Symbol) wrappedValue, (Symbol) wrappedValue);

                    if (param instanceof SyntheticFuncArg synth) {
                        for (TUnknownScalar<?, ?> var : synth.getSymbols()) {
                            Interpreter.handleSymbols(
                                    var,
                                    callProperties.config(),
                                    scope
                            );
                        }
                    }

                }
                else if (name.startsWith("V~") || (value instanceof Token<?> && ((Token<?>) value).value() instanceof TVarRef)) {
                    // value is definitely a TVarRef, so look for the variable in vfs, if not found
                    // throw an error
                    // if found, createFunction aq copy of that MapValue, and name it to instead this new
                    // name and add to the vfs.
                    Object o = Primitives.toPrimitive(value, false, callProperties.config(), callProperties.scope());
                    // wrappedValue = new BaseVariable(name, tFuncCall, o);
                    wrappedValue = createScalarOrArr(name, o, callProperties.tFuncCall(), param);
                } else if (value instanceof BaseFunction f) {
                    wrappedValue = f;
                } else if (Primitives.isPrimitive(value)) {
                    // primitives ong
                    wrappedValue = createScalarOrArr(name, value, callProperties.tFuncCall(), param);

                } else {
                    // catches nested calls, operations and others
                    Object o = Primitives.toPrimitive(value, false, callProperties.config(), callProperties.scope());
                    if (o instanceof BaseFunction l)
                        wrappedValue = Interpreter.cloneAndLink(param, l, l);
                    else
                        wrappedValue = BaseVariable.create(name,
                                new TUnknownScalar(name, o, param.getModifiers(), callProperties.getLineNumber()),
                                o instanceof ArrayList ? (ArrayList) o : new ArrayList<>(Collections.singletonList(o)), false);
                }
                if (((Symbol)wrappedValue).containsModifier(DefaultModifiers.CONSTANT))
                    ((Symbol)wrappedValue).freeze();

                newVfs.put(name.replace("F~", "").replace("V~", ""), (Symbol) wrappedValue);
            }
        }
        Object t = Interpreter.interpret(((TFunction) this.token).getBody().lines,
                scope, callProperties.config());
        if (t instanceof ThrowIfGlobalContext c) {
            return Interpreter.throwIfGlobalContext(scope, c, callProperties.getLineNumber());
        } else {
            return callProperties.idk();
        }
    }

    /**
     * Creates a BaseVariable that is either a scalar or an array based on the value type.
     *
     * @param name      The name of the variable.
     * @param value     The value of the variable, which can be a scalar or an ArrayList.
     * @param tFuncCall The function call token for line number reference.
     * @return A BaseVariable instance representing the scalar or array.
     * @implNote This depends on how BaseVariable.create works. As of now
     * if it's an array, it's passed as is and marked as true so it's an array.
     * otherwise, it's parsed as a singleton list, with it's boolean marked as false.
     * therefore allowing BaseVariable to extract the single value and label the variable as scalar.
     */
    @NotNull
    @Contract("_, _, _ -> new")
    private BaseVariable createScalarOrArr(String name, Object value, TFuncCall tFuncCall, FunctionArg arg) throws JaivaException {
        return BaseVariable.create(name,
                value instanceof ArrayList ? new TArrayVar(name, (ArrayList) value, arg.getModifiers(), tFuncCall.getLineNumber())
                        : new TUnknownScalar(name, value, arg.getModifiers(), tFuncCall.getLineNumber()),
                value instanceof ArrayList ? (ArrayList) value : new ArrayList<>(Collections.singletonList(value)),
                value instanceof ArrayList);
    }
}
