package com.jaiva.interpreter.runtime;

import com.jaiva.interpreter.CustomMath;
import io.github.yetnt.utils.tuple.Pair;

import java.util.HashMap;

public final class HostProvided {
    Object callerValue;
    private HashMap<Pair<Class<?>, Class<?>>, CustomMath<Object, Object>> customMath = new HashMap<>();
    public HostProvided() {
    }

    public Object getCallerValue() {
        return callerValue;
    }

    public void setCallerValue(Object callerValue) {
        this.callerValue = callerValue;
    }

    public void addCustomMath(
            Pair<Class<?>, Class<?>> pair,
            CustomMath<Object, Object> customMath
    ) {
        this.customMath.put(pair, customMath);
    }

    public HashMap<Pair<Class<?>, Class<?>>, CustomMath<Object, Object>> getCustomMath() {
        return customMath;
    }
}
