package com.jaiva.interpreter.symbol.fn.interfaces;

import com.jaiva.interpreter.scope.Scope;
import com.jaiva.interpreter.runtime.IConfig;
import com.jaiva.tokenizer.tokens.specific.TFuncCall;
import io.github.yetnt.utils.functional.function.ThrowableQuadFunction;

import java.util.ArrayList;

public interface BFMethodComposition extends ThrowableQuadFunction<
        ArrayList<Object>,
        IConfig<Object>, Scope,
        TFuncCall,
        Object,
        Exception> {}
