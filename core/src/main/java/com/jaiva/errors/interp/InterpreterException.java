package com.jaiva.errors.interp;

import com.jaiva.errors.JaivaException;
import com.jaiva.errors.Warnings;
import com.jaiva.interpreter.Primitives;
import com.jaiva.interpreter.scope.Scope;
import com.jaiva.interpreter.symbol.fn.BaseFunction;
import com.jaiva.interpreter.symbol.BaseVariable;
import com.jaiva.interpreter.symbol.BaseVariable.DefinedVariable;
import com.jaiva.interpreter.symbol.fn.DefinedFunction;
import com.jaiva.interpreter.symbol.Symbol;
import com.jaiva.tokenizer.tokens.specific.TokenDefault;
import com.jaiva.tokenizer.tokens.specific.*;
import io.github.yetnt.utils.builders.AnsiColour;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.Serial;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Base Interpreter Exception.
 */
public abstract sealed class InterpreterException extends JaivaException permits
        CatchAllException, CimaException, DualVariableReassignWarning, FrozenSymbolException,
        FunctionParametersException, ImplementationException, LibImportException, NetException,
        NoWarningsException, OverloadedCalcException, StreamerSuccess, SymbolLineageExplorerException,
        SymbolModifiersException, TExpressionResolutionException, TseaException,
        UnknownVariableException, WeirdAhhFunctionException, WtfAreYouDoingException {

    @Serial
    private static final long serialVersionUID = 1L;
    public Scope scopeTrace;

    /**
     * Returns a user-friendly name for a given class or type name.
     * <p>
     * Maps internal class or type names to more readable strings:
     * <ul>
     * <li>If the name matches {@code DefinedFunction} or {@code BaseFunction},
     * returns "function".</li>
     * <li>If the name matches {@code DefinedVariable} or {@code BaseVariable},
     * returns "variable".</li>
     * <li>If the name matches {@code String}, returns "string".</li>
     * <li>If the name matches {@code int} or {@code double}, returns "number".</li>
     * <li>If the name matches {@code boolean}, returns "boolean".</li>
     * <li>Otherwise, returns the original name.</li>
     * </ul>
     *
     * @param c the class
     * @return a user-friendly string representing the type
     */
    protected static String friendlyName(Class<?> c) {

        if (c.isAssignableFrom(BaseFunction.class))      return "function";
        else if (c.isAssignableFrom(BaseVariable.class)) return "variable";
        else if (c == TVarRef.class)                     return "variable reference";
        else if (c == TFuncCall.class)                   return "function call";
        else if (c == String.class)                      return "string";
        else if (c == int.class)                         return "integer";
        else if (c == double.class)                      return "double";
        else if (c == long.class)                        return "long";
        else if (c == boolean.class)                     return "boolean";
        else if (c == ArrayList.class)                   return "array";
        else                                             return c.getSimpleName();

    }

    /**
     * Returns a user-friendly name for a given class or type name.
     * <p>
     * Maps internal class or type names to more readable strings:
     * <ul>
     * <li>If the name matches {@code DefinedFunction} or {@code BaseFunction},
     * returns "function".</li>
     * <li>If the name matches {@code DefinedVariable} or {@code BaseVariable},
     * returns "variable".</li>
     * <li>If the name matches {@code String}, returns "string".</li>
     * <li>If the name matches {@code int} or {@code double}, returns "number".</li>
     * <li>If the name matches {@code boolean}, returns "boolean".</li>
     * <li>Otherwise, returns the original name.</li>
     * </ul>
     *
     * @param s the simple name of the class or type
     * @return a user-friendly string representing the type
     */
    protected static String friendlyName(String s) {
        if (s.equals(DefinedFunction.class.getSimpleName()) || s.equals(BaseFunction.class.getSimpleName()))
            return "function";
        else if (s.equals(DefinedVariable.class.getSimpleName()) || s.equals(BaseVariable.class.getSimpleName()))
            return "variable";
        else if (s.equals(String.class.getSimpleName()))
            return "string";
        else if (s.equals(int.class.getSimpleName()) || s.equals(double.class.getSimpleName()))
            return "number";
        else if (s.equals(boolean.class.getSimpleName()))
            return "boolean";
        else
            return s;
    }

    /**
     * Interpreter Exception Constructor
     * 
     * @param lineNumber the line number
     * @param message    Message to send.
     */
    public InterpreterException(@NotNull Scope ct, int lineNumber, String message) {
        super(AnsiColour.print(message, AnsiColour.FORE.RED) + "\n" + AnsiColour.print(ct.toString(), AnsiColour.FORE.BRIGHT_YELLOW), lineNumber);
        scopeTrace = ct;
    }

    public Scope getScope() {
        return scopeTrace;
    }


}