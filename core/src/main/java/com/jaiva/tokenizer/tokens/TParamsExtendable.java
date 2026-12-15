package com.jaiva.tokenizer.tokens;

import com.jaiva.tokenizer.tokens.specific.TExpression;
import com.jaiva.tokenizer.tokens.specific.TExtendParams;
import com.jaiva.tokenizer.tokens.specific.TFuncCall;

/**
 * An interface describing functionality that if this particular token is or references a singular
 * function call, and a TContinueParams token follows it, the Continue Params token is allowed to mutate
 * said function call to add parameters into the list.
 */
public interface TParamsExtendable {
    default boolean endsWithFuncCall() {
        return get() != null;
    }
    TFuncCall get();
    default void addArguments(TExtendParams tExtendParams) {
        if (get().getArgs().size() == 1 && get().getArgs().getFirst() == null)
            get().getArgs().removeFirst();
        for (int i = 0; i < tExtendParams.repeat; i++) {
            get().getArgs().addAll(tExtendParams.args);
        }
    }
    default TFuncCall checkObject(Object t) {
        if (t instanceof TFuncCall f) return f;
        if (t instanceof TExpression expr) {
            return checkObject(expr.getrHandSide());
        }
        return switch (t) {
            case Token<?> w when w.value() instanceof TFuncCall f -> f;
            case Token<?> w when w.value() instanceof TExpression expr -> checkObject(expr.getrHandSide());
            default -> null;
        };
    }
}
