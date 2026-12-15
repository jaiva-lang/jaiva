package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.tokenizer.tokens.TStatement;
import com.jaiva.tokenizer.tokens.Token;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

/**
 * Represents an important statemnent such as:
 * tsea "path"!
 * or
 * {@code tsea "path" <- func1, func2, func3!}
 */
public final class TImport extends TokenDefault<TImport> implements TStatement {
    /**
     * Indicates whether this import is a library import.
     * <p>
     * If true, the import is considered a library import.
     */
    private final boolean isLib;
    /**
     * The import file path.
     */
    private final String filePath;
    /**
     * Specified files name without any folders
     */
    private final String fileName;
    /**
     * The imported symbols. This arraylist may be empty if no symbols are imported
     * specifically.
     */
    private final ArrayList<String> symbols = new ArrayList<>();

    /**
     * Constructor for TImport
     *
     * @param file     The file path.
     * @param fileName the file name
     * @param isLib    Whther this is part of a library or not
     * @param ln       The line number.
     */
    public TImport(String file, String fileName, boolean isLib, int ln) throws JaivaException {
        super("TImport", ln);
        filePath = file;
        this.isLib = isLib;
        this.fileName = fileName;
        json();
    }

    /**
     * Constructor for TImport
     *
     * @param file     The file path.
     * @param fileName file name
     * @param isLib    Whther its a libaray import
     * @param names    The imported symbols.
     * @param ln       The line number.
     */
    public TImport(String file, String fileName, boolean isLib, ArrayList<String> names, int ln) throws JaivaException {
        super("TImport", ln);
        filePath = file;
        this.isLib = isLib;
        this.fileName = fileName;
        symbols.addAll(names);
        json();
    }

    public void json() throws JaivaException {
        json.set("filePath", filePath);
        json.set("fileName", fileName);
        json.set("isLib", isLib);
        json.set("symbols", symbols);
    }

    /**
     * Converts this token to the default {@link Token}
     *
     * @return {@link Token} with a T value of {@link TImport}
     */
    @NotNull
    @Contract("->new")
    public Token<TImport> toToken() {
        return new Token<>(this);
    }

    public boolean isLib() {
        return isLib;
    }

    public String getFilePath() {
        return filePath;
    }

    public String getFileName() {
        return fileName;
    }

    public ArrayList<String> getSymbols() {
        return symbols;
    }
}
