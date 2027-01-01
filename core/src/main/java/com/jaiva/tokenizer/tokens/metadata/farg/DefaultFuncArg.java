package com.jaiva.tokenizer.tokens.metadata.farg;

import com.jaiva.errors.JaivaException;
import com.jaiva.errors.tok.TypeMismatchException;
import com.jaiva.tokenizer.TConfig;
import com.jaiva.tokenizer.Tokenizer;
import com.jaiva.tokenizer.tokens.Token;
import com.jaiva.tokenizer.tokens.specific.TSnippetString;
import com.jaiva.tokenizer.tokens.specific.TokenDefault;
import io.github.yetnt.utils.builders.SimpleJSON;
import io.github.yetnt.utils.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public final class DefaultFuncArg extends FunctionArg{
    private final Object defaultValue;

    public DefaultFuncArg(String str, @NotNull ArrayList<String> split, int lineNumber) throws JaivaException {
        super(lineNumber, FArgType.DEFAULT);
        originalString = str;
        optional = true;

        String value = split.get(1).trim();

        Pair<String,  ArrayList<String>> psi = Tokenizer.symbolModifiers(split.getFirst().trim(), lineNumber);
        String first = psi.getFirst();
        if (first.startsWith("F~")) {
            functional = true;
            first = first.substring(2);
        }
        this.name = first;
        modifiers.addAll(psi.getSecond());

        defaultValue = Token.processContext(
                value,
                lineNumber,
                new TConfig("")
        );

        if (functional) {
            if (
                    (!(defaultValue instanceof TokenDefault<?>) &&
                    !(defaultValue instanceof Token<?>)) || (
                            defaultValue instanceof TSnippetString
                    )
            )
                throw new TypeMismatchException(
                        "So like you expect a function in this default parameter, but then the default value isn't..?? Pick a side",
                        lineNumber
                );
        }
    }

    @NotNull
    @Override
    public SimpleJSON toJson() throws Exception {
        SimpleJSON json = super.toJson();
        json.set("defaultValue", defaultValue);
        return json;
    }

    public Object getDefaultValue() {
        return defaultValue;
    }
}
