package com.jaiva.tokenizer.jdoc.tags;

import com.jaiva.errors.JaivaException;
import com.jaiva.utils.Find;
import io.github.yetnt.utils.builders.SimpleJSON;
import io.github.yetnt.utils.builders.ToJSON;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;

public final class DDepends extends Tag {


    ArrayList<InputType> dependencies = new ArrayList<>();

    public record InputType(
            String path,
            String... syms
    ) implements ToJSON<SimpleJSON, JaivaException> {

        @Override
        public SimpleJSON toJson() throws JaivaException {
            SimpleJSON j = new SimpleJSON();
            j.set("path", path);
            j.set("syms", syms);
            return j;
        }
    }

    public DDepends() {
        super(TagType.DEPENDS);
        attributes.put("dependencies", dependencies);
    }

    public DDepends(@NotNull String input) {
        this();
        add(input);
    }

    public void add(String input) {
        // given an input such as "jaiva/arrays" func1 func2 func3
        ArrayList<String> arr = new ArrayList<>();
        ArrayList<String> split = Find.split(input, ' ');
        String path = "";
        if (split.isEmpty()) return;
        for (int i = 0; i < split.size(); i++) {
            if (i == 0) {
                path = split.get(i);
                if (path.startsWith("\"") &&  path.endsWith("\"")) {
                    path = path.substring(1, path.length() - 1);
                }
                continue;
            }
            String symbol = split.get(i);
            arr.add(symbol.trim());
        }
        dependencies.add(
                new InputType(path, arr.toArray(String[]::new))
        );
    }

    public DDepends(InputType... input) {
        ArrayList<InputType> arr = new ArrayList<>(
                Arrays.asList(input)
        );
        dependencies.addAll(arr);
    }
}
