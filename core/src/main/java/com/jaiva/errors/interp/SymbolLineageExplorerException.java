package com.jaiva.errors.interp;

import com.jaiva.interpreter.scope.Scope;
import com.jaiva.interpreter.symbol.Symbol;
import org.jetbrains.annotations.NotNull;

import java.io.Serial;

/**
 * Exception thrown when symbol lineage simply does not go that far
 */
public final class SymbolLineageExplorerException extends InterpreterException {

    @Serial
    private static final long serialVersionUID = 1L;

    public SymbolLineageExplorerException(Scope ct, int lineNumber, int definitionLineage, int maxLineage, @NotNull Symbol sym) {
        super(ct, lineNumber, "Okay so, " + sym.name + " cannot go as far as " + definitionLineage + " up the lineage" +
                " as it only has up until " + maxLineage);
    }

    public SymbolLineageExplorerException(Scope ct, int lineNumber, @NotNull Symbol symbol) {
        super(ct, lineNumber, symbol.name + " literally has no parent to access bruv.");
    }
}
