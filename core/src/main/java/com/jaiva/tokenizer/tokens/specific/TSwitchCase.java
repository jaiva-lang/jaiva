package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.errors.tok.MalformedSyntaxException;
import com.jaiva.lang.Chars;
import com.jaiva.lang.Keywords;
import com.jaiva.tokenizer.TConfig;
import com.jaiva.tokenizer.Tokenizer;
import com.jaiva.tokenizer.tokens.TParamsExtendable;
import com.jaiva.tokenizer.tokens.TStatement;
import com.jaiva.tokenizer.tokens.Token;
import com.jaiva.utils.Find;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public final class TSwitchCase
        extends TokenDefault<TSwitchCase>
        implements TStatement, TParamsExtendable {

    public enum EqualityType {
        EQUALS, NOT_EQUALS, LENGTH_EQUALS
    }

    private final boolean defaultCase;
    private final boolean shortCircuit;
    private final EqualityType equalityType;
    private final ArrayList<Object> compareWith = new ArrayList<>();
    private Object execute;

    public TSwitchCase(@NotNull String statement, int lineNumber) throws Exception {
        super("TSwitchCase", lineNumber);

        int pl = statement.indexOf(Chars.SWITCH_STATEMENT_SEPARATOR);

        if (pl == -1) {
            if (statement.startsWith("however"))
                throw new MalformedSyntaxException(
                        "default case requires using ==>. Cuz i say so.",
                        lineNumber
                );

            pl = statement.indexOf("'" + Chars.SWITCH_STATEMENT_SEPARATOR.substring(1));
            if (pl == -1) {
                pl = statement.indexOf(
                        Chars.LENGTH_CHAR +
                                Chars.SWITCH_STATEMENT_SEPARATOR.substring(1)
                );
                if (pl == -1) throw new MalformedSyntaxException(
                        "This line is suppsoed to be like, the ==> syntax bro......",
                        lineNumber
                );
                else equalityType = EqualityType.LENGTH_EQUALS;
            } else
                equalityType = EqualityType.NOT_EQUALS;
        } else
            equalityType = EqualityType.EQUALS;

        String start = statement.substring(0, pl).trim();
        String end = statement.substring(pl+Chars.SWITCH_STATEMENT_SEPARATOR.length()).trim();

        defaultCase = start.equals("however");

        start = defaultCase ? "" : start.substring(Keywords.CASE.length()).trim();
        end = end.trim();

        if (end.startsWith("*")) {
            this.shortCircuit = true;
            end = end.substring(1).trim();
        } else {
            this.shortCircuit = false;
        }

        ArrayList<String> str = Find.split(start, ',');
        if (!defaultCase) {
            if (str.isEmpty())
                throw new MalformedSyntaxException("... When what...?", lineNumber);
            for (String s : str) {
                compareWith.add(Token.processContext(s, lineNumber, new TConfig("")));
            }
        }

        execute = Tokenizer.readLine(
                end + "!",
                "",
                null, null,
                lineNumber,
                new TConfig("")
        );

        if (execute == null) {
            execute = Token.processContext(
                    end, lineNumber, new TConfig("")
            );
        }

        json();
    }

    public ArrayList<Object> getCompareWith() {
        return compareWith;
    }

    public EqualityType getEqualityType() {
        return equalityType;
    }

    public Object getExecute() {
        return execute;
    }

    public boolean isShortCircuit() {
        return shortCircuit;
    }

    public boolean isDefaultCase() {
        return defaultCase;
    }

    @Override
    public TFuncCall get() {
        return checkObject(getExecute());
    }

    @NotNull
    @Override
    public Token<TSwitchCase> toToken() {
        return new Token<>(this);
    }

    @Override
    public void json() throws JaivaException {
        json.set("equalityType", equalityType.name());
        json.set("compareWith", compareWith);
        json.set("execute", execute);
        json.set("shortCircuit", shortCircuit); // boolean
        json.set("defaultCase", defaultCase); // boolean
    }
}
