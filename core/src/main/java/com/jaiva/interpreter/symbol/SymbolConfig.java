package com.jaiva.interpreter.symbol;

import com.jaiva.errors.Warnings;

import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface SymbolConfig {
    /**
     * Marks this symbol as experimental. A {@link Warnings.Warning} will be
     * logged when the symbol is used.
     * @return a boolean indicating whether it is experimental. defaults to false
     */
    boolean experimental() default false;

    /**
     * Marks this symbol as deprecated. A {@link Warnings.Warning} will
     * be logged when this symbol is used.
     * @implSpec It's better to mark a symbol deprecated via it's
     * {@link com.jaiva.tokenizer.jdoc.JDoc} as there you can provide
     * a helpful message to the user.
     * @return a boolean indicating whether it is deprecated. defaults to false
     */
    boolean deprecated() default false;


    /**
     * Marks this symbol as unsafe. A {@link Warnings.Warning} will
     * be logged when this symbol is used.
     * @return a boolean indicating whether it is unsafe. defaults to false
     */
    boolean unsafe() default false;
}
