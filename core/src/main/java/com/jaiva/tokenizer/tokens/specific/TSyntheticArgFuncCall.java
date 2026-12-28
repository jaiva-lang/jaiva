package com.jaiva.tokenizer.tokens.specific;

import com.jaiva.errors.JaivaException;
import com.jaiva.tokenizer.NewJson;

import java.util.ArrayList;

public final class TSyntheticArgFuncCall extends TFuncCall {
    public TSyntheticArgFuncCall(String name, int ln) throws JaivaException {
        super(name, new ArrayList<>(), ln, false, false);
    }

    @Override
    public String getFunctionName() {
        return (String)super.getFunctionName();
    }

    @Override
    public NewJson toJson() throws JaivaException {
        NewJson j = super.toJson();
        j.set("synthetic", true);
        return j;
    }
}
