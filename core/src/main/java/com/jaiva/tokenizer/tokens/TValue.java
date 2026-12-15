package com.jaiva.tokenizer.tokens;

/**
 * A Value. It can appear anywhere and can also just appear by itself. If Jaiva did wrap normal
 * Java types like numbers, strings and booleans they would extend this interface.
 */
public interface TValue extends TAtomicValue, TStatement{
}
