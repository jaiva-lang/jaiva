package com.jaiva.interpreter;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public abstract class ToString {
    @NotNull
    public static String arrToString(@NotNull ArrayList<?> arr) {
        StringBuilder b = new StringBuilder();
        b.append("[");
        for (int i = 0; i < arr.size(); i++) {
            Object t = arr.get(i);
            b.append(t instanceof String ? "\"" + t + "\"" : t instanceof ArrayList<?> a ? arrToString(a) : t);
            if (i != arr.size() - 1) b.append(", ");
        }
        b.append("]");
        return b.toString();
    }

    public static String toString(Object primitive) {
        if (primitive instanceof ArrayList<?>) return arrToString((ArrayList<?>) primitive);
        return primitive.toString();
    }
}
