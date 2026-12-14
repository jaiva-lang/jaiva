package com.jaiva.interpreter;

import com.jaiva.errors.JaivaException;
import com.jaiva.interpreter.runtime.IConfig;
import com.jaiva.interpreter.scope.Scope;
import com.jaiva.tokenizer.tokens.specific.TExpression;
import io.github.yetnt.utils.functional.function.ThrowableQuinticFunction;

public interface CustomMath<LHS, RHS> extends
        ThrowableQuinticFunction<
                LHS, RHS, TExpression, Scope, IConfig<Object>,
                Object,
                JaivaException
                > {
}
