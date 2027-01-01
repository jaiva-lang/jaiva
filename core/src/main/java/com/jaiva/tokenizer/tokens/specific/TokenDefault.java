package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.tokenizer.Convertible;
import com.jaiva.tokenizer.NewJson;
import com.jaiva.tokenizer.jdoc.JDoc;
import com.jaiva.tokenizer.tokens.Token;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * TokenDefault class is a default implementation of all the other
 * subclasses/tokens defined in {@link Token}
 */
public abstract sealed class TokenDefault<T extends TokenDefault<T>> implements Convertible
        permits TArrayVar, TDocsComment, TExpression, TExtendParams,
        TForLoop, TFuncCall, TFuncReturn, TFunction, TIfStatement, TImport, TLoopControl,
        TTernary, TThrowError, TTryCatch, TUnknownScalar, TVarReassign, TVarRef, TVoidValue, TWhileLoop,
        TSnippetString, TVarSwap, TSwitchCase, TSwitch, TSwitchReplacement {

    @NotNull
    @Contract("->new")
    public abstract Token<T> toToken();

    /**
     * The name of the token.
     * <p>
     * If the token is one that doesnt have a definitive name, such as an if
     * statement, it will be the token class name.
     */
    private final String name;
    /**
     * The tooltip or description of the token.
     */
    private Object tooltip = "Jaiva Construct";
    /**
     * The line number associated with the token.
     */
    private int lineNumber;
    /**
     * The JSON representation of the token.
     */
    protected final NewJson json;
    /**
     * Boolean to check if the token is a symbol that can be exported.
     */
    private boolean exportSymbol = false;

    private Object fileOrigin;
    /**
     * Constructor for a basic token
     * 
     * @param name Token name
     * @param line Line number where token appears
     */
    public TokenDefault(String name, int line) {
        this.name = name;
        lineNumber = line;
        json = new NewJson(false, name, getClass().getSimpleName(), line, getTooltip());
    }

    /**
     * Constructor for a symbol token that can be exported
     *
     * @param exportSymbol Boolean to mark this symbol as exportable.
     * @param name Token name
     * @param line Line number where token appears
     */
    public TokenDefault(boolean exportSymbol, String name, int line) {
        this.name = name;
        lineNumber = line;
        this.exportSymbol = exportSymbol;
        json = new NewJson(exportSymbol, name, getClass().getSimpleName(), line, getTooltip());
    }

    /**
     * Constructor for a globals.
     * 
     * @param name Token name
     * @param line Token line number
     * @param tt Token tooltip
     */
    public TokenDefault(String name, int line, JDoc tt) {
        this.name = name;
        lineNumber = line;
        tooltip = tt;
        json = new NewJson(false, name, getClass().getSimpleName(), line, tt);
    }

    /**
     * Returns the JSON representation of the object as a string.
     * 
     * @return the final JSON representation.
     * @throws JaivaException For any errors
     */
    @Override
    public NewJson toJson() throws JaivaException {
        return json;
    }

    public Object getFileOrigin() {
        return fileOrigin;
    }

    public void setFileOrigin(Object fileOrigin) {
        this.fileOrigin = fileOrigin;
    }

    public abstract void json() throws JaivaException;

    @Override
    public TokenDefault<T> clone() throws CloneNotSupportedException {
        return (TokenDefault<T>) super.clone();
    }

    /**
     * The name of the token.
     * <p>
     * If the token is one that doesnt have a definitive name, such as an if
     * statement, it will be the token class name.
     */
    public String getName() {
        return name;
    }

    /**
     * The tooltip or description of the token.
     */
    public Object getTooltip() {
        return tooltip;
    }

    public void setTooltip(Object tooltip) {
        this.tooltip = tooltip;
    }

    /**
     * The line number associated with the token.
     */
    public int getLineNumber() {
        return lineNumber;
    }

    /**
     * @implSpec This is only to be used by {@link com.jaiva.tokenizer.LineNumberRetriever} users.
     * Otherwise, the lineNumber field is to be treated as essentially final.
     */
    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    /**
     * The JSON representation of the token.
     */
    public NewJson getJson() {
        return json;
    }

    /**
     * Boolean to check if the token is a symbol that can be exported.
     */
    public boolean isExportSymbol() {
        return exportSymbol;
    }

    public void setExportSymbol(boolean b) {
        exportSymbol = b;
    }
}