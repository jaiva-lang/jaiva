package com.jaiva.interpreter.scope;

import com.jaiva.errors.JaivaException;
import com.jaiva.errors.interp.ImplementationException;
import com.jaiva.errors.load.LoadException;
import com.jaiva.interpreter.libs.BaseLibrary;
import com.jaiva.interpreter.libs.Globals;
import com.jaiva.interpreter.runtime.IConfig;
import io.github.yetnt.utils.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public final class ToolingReady extends Pair<Vfs, Pair<ArrayList<String>, Vfs>> {
    public ToolingReady(Vfs first, @NotNull HashMap<String, Vfs> second) {
        this(
                first,
                new Pair<>(
                        new ArrayList<>(second.keySet()),
                        second.values().stream().reduce(new Vfs(), (v, v2) -> {
                            v.putAll(v2);
                            return v;
                        })
                )
        );
    }

    public ToolingReady(Vfs first, Pair<ArrayList<String>, Vfs> second) {
        super(first, second);
    }

    public ToolingReady(Vfs unique, ArrayList<String> paths, Vfs imported) {
        this(unique, new Pair<>(paths, imported));
    }

    public Vfs getVfs() {
        return getFirst();
    }

    public ArrayList<String> getPaths() {
        return getSecond().getFirst();
    }

    public Vfs getExported() {
        return getSecond().getSecond();
    }

    public boolean hasExports() {
        return !getPaths().isEmpty();
    }

    @NotNull
    public static ToolingReady adapt(@NotNull BaseLibrary library, IConfig<Object> i, Globals g) throws JaivaException {
        ArrayList<String> paths = library.getImportPromises().stream().map(
                promise -> BaseLibrary.getFromAnnotation(promise.classToImportFrom(), BaseLibrary.Metadata.PATH).orElseGet(() -> "")
                ).collect(Collectors.toCollection(ArrayList::new));

        Vfs unique = library.getUniqueVfs();
        Vfs all = library.getVfs(i, g);

        Vfs imported = new Vfs(all.entrySet().stream().filter(
                set -> !unique.containsValue(set.getValue())
        ).collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (a, b) -> a,
                LinkedHashMap::new
        )));

        return new ToolingReady(unique, paths, imported);
    }

    @NotNull
    public static ToolingReady adapt(Object object, IConfig<Object> i, Globals g) throws JaivaException {
        if (object instanceof BaseLibrary) {
            return adapt((BaseLibrary) object, i, g);
        } else if (object instanceof Vfs vfs) {
            return new ToolingReady(vfs, new HashMap<>());
        } else if (object instanceof ToolingReady tr) {
            return tr;
        }
        throw new LoadException("Cannot adapt tooling");
    }
}
