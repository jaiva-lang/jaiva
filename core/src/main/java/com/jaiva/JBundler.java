package com.jaiva;


import com.jaiva.interpreter.CustomMath;
import com.jaiva.interpreter.Interpreter;
import com.jaiva.interpreter.Scope;
import com.jaiva.interpreter.libs.BaseLibrary;
import com.jaiva.interpreter.libs.Globals;
import com.jaiva.interpreter.libs.annotation.JaivaLibrary;
import com.jaiva.interpreter.libs.annotation.PublicLibrary;
import com.jaiva.interpreter.runtime.IConfig;
import com.jaiva.interpreter.symbol.mod.SymbolModifier;
import com.jaiva.tokenizer.TConfig;
import com.jaiva.tokenizer.Tokenizer;
import com.jaiva.tokenizer.tokens.Token;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfoList;
import io.github.classgraph.ScanResult;
import io.github.yetnt.utils.tuple.Pair;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * JBundler allows other Java programs which have Jaiva as a dependency, to define their own set
 * of functions as libraries that a jaiva program can import.
 * <p>
 * Having 2 different instances of JBundler, means you have 2 different jaiva instances booted
 * up to run. Meaning they won't share the classes given to them unless you specifically make
 * them.
 */
public final class JBundler {
    private static int instances = 0;
    public final int instanceNum;

    private final String filePath;
    private ArrayList<Token<?>> tokens = new ArrayList<>();
    private final List<Class<? extends BaseLibrary>> classes;
    private final ArrayList<SymbolModifier> modifiers = new ArrayList<>();
    private final HashMap<Pair<Class<?>, Class<?>>, CustomMath<Object, Object>> customMathHashMap = new HashMap<>();

    /**
     * Default Constructor for JBundler
     * @param fp The filepath of said file
     * @param cls The classes to import as libraries
     * @throws Exception When any of the jaiva processing fails.
     */
    @SafeVarargs
    public JBundler(String fp, Class<? extends BaseLibrary> ...cls) throws Exception {
        this.filePath = fp;
        instanceNum = instances;
        instances++;
        classes = Arrays.asList(cls);
    }

    /**
     * Constructor to make a JBundler instance without a specific path.
     * @implSpec If using this constructor, you can only use {@link #execute(String, Object)}
     * @param cls The var args of interpreter classes.
     */
    @SafeVarargs
    public JBundler(Class<? extends BaseLibrary>... cls) {
        this.filePath = "";
        instanceNum = instances;
        instances++;
        classes = Arrays.asList(cls);
    }

    public JBundler(String packagePath) {
        this.filePath = "";
        instanceNum = instances;
        instances++;
        classes = new ArrayList<>(findExternalLibraries(packagePath, JBundler.class.getClassLoader()));
    }

    public <LHS, RHS> void addCustomMath(
            Class<LHS> leftHandSideClass,
            Class<RHS> rightHandSideClass,
            CustomMath<LHS, RHS> customMath
    ) {
        customMathHashMap.put(new Pair<>(leftHandSideClass, rightHandSideClass), (CustomMath<Object, Object>) customMath);
    }

    /**
     * Tokenizes and interprets the given filePath
     * @param filePath THe file path
     * @param jaivaValue The value to pass to Jaiva
     * @param <V> The type of the value to pass to Jaiva
     * @throws Exception If anything occurs
     */
    public <V> void execute(String filePath, V jaivaValue) throws Exception {
        ArrayList<Token<?>> tokens = Main.parseTokens(filePath, false);
        IConfig<Object> config = new IConfig<>(new ArrayList<>(List.of("jaiva")), filePath);
        config.setjBundler(true);
        config.add(jaivaValue);
        customMathHashMap.forEach(config.hostProvided::addCustomMath);
        modifiers.forEach(config::addCustomModifier);
        Scope sc = new Scope(config, classes);
        Interpreter.interpret(tokens, sc, (IConfig<Object>) config);
    }

    /**
     * Tokenizes and interprets the given lines
     * @param lines THe string(s)
     * @param jaivaValue The value to pass to Jaiva
     * @param <V> The type of the value to pass to Jaiva
     * @throws Exception If anything occurs
     */
    public <V> void execute(@NotNull List<String> lines, V jaivaValue) throws Exception {
        /*
        By wrapping the line with 2 new lines we force Tokenizer.readLine to go through
        it's self-recursive multi line handling mode. Which functions identically to
        calling Main.parseTokens except you do not need a file.
        Hacky ass shit lol.

        (Without the new lines, if the input is a single line you'd have to handle every type returned
        by the method...)
         */
        String ln = "\n"
                + lines.stream().reduce("\n", (a, b) -> a + "\n" + b)
                + "\n";

        ArrayList<Token<?>> tokens = new ArrayList<>();
        Object obj = Tokenizer.readLine(
                ln, "", null, null, 0, new TConfig("")
        );

        switch (obj) {
            case Token o -> tokens.add(o);
            case ArrayList o when o.getFirst() instanceof Token<?> -> tokens.addAll((Collection<? extends Token<?>>) o);
            case null, default -> {/*Realistically shouldn't happen. And if so, fuck off.*/}
        }

        IConfig<Object> config = new IConfig<>();
        config.setjBundler(true);
        config.add(jaivaValue);
        customMathHashMap.forEach(config.hostProvided::addCustomMath);
        modifiers.forEach(config::addCustomModifier);
        Scope sc = new Scope(config, classes);
        Interpreter.interpret(tokens, sc, (IConfig<Object>) config);
    }

    @NotNull
    @Contract(value = " -> new", pure = true)
    public ArrayList<Token<?>> getTokens() {
        return new ArrayList<>(tokens);
    }

    public void tokenize() throws Exception {
        tokens = Main.parseTokens(filePath, false);
    }

    public void  interpret() throws Exception {
        IConfig<Object> config = new IConfig<>(new ArrayList<>(List.of("jaiva")), filePath);
        config.setjBundler(true);
        customMathHashMap.forEach(config.hostProvided::addCustomMath);
        modifiers.forEach(config::addCustomModifier);
        Scope scope = new Scope(config, classes);

        Interpreter.interpret(tokens, scope, config);
    }

    public void run() throws Exception {
        tokenize();
        interpret();
    }

    public static int getInstances() {
        return instances;
    }

    public void registerModifier(SymbolModifier modifier) {
        modifiers.add(modifier);
    }


    @NotNull
    private static List<Class<? extends BaseLibrary>> findExternalLibraries(
            String packagePath, ClassLoader cl
    ) {
        try (ScanResult scan = new ClassGraph()
                .enableClassInfo()
                .overrideClassLoaders(cl)
                .enableAnnotationInfo()
                .acceptPackages(packagePath)
                .scan()) {

            ClassInfoList candidates = scan.getClassesWithAnnotation(PublicLibrary.class.getName())
                    .filter(ci -> !ci.isInterface() && !ci.isAbstract());

            List<Class<? extends BaseLibrary>> result = new ArrayList<>();
            for (var ci : candidates) {
                @SuppressWarnings("unchecked")
                Class<? extends BaseLibrary> cls = (Class<? extends BaseLibrary>) ci.loadClass();
                result.add(cls);
            }
            return result;
        }
    }
}
