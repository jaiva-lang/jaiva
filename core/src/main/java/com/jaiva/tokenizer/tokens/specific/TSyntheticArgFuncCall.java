package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.errors.tok.MalformedSyntaxException;
import com.jaiva.tokenizer.NewJson;
import com.jaiva.tokenizer.tokens.TReference;
import io.github.yetnt.utils.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public final class TSyntheticArgFuncCall extends TFuncCall {
    public TSyntheticArgFuncCall(String name, int ln) throws JaivaException {
        super(name, new ArrayList<>(), ln, false, false);
        Pair<String, Integer> nam = TReference.getNameFromSymbolLineage(name, ln);
        int lineageIndexAmount1 = nam.getSecond();
        String n = nam.getFirst();

        this.lineageIndexAmount = lineageIndexAmount1;
        this.functionName = n;
    }

    @Override
    public String getFunctionName() {
        return (String)super.getFunctionName();
    }

    @NotNull
    @Override
    public NewJson toJson() throws JaivaException {
        NewJson j = super.toJson();
        j.set("synthetic", true);
        return j;
    }
}
