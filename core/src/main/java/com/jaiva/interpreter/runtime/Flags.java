package com.jaiva.interpreter.runtime;

public final class Flags {
    boolean printStacks = false;
    boolean REPL = false;
    boolean outLivedMain = false;
    boolean streamer = false;
    boolean jBundler = false;
    public Flags() {

    }
    public boolean isPrintStacks() {
        return printStacks;
    }

    public boolean isREPL() {
        return REPL;
    }

    public boolean isOutLivedMain() {
        return outLivedMain;
    }

    public boolean isStreamer() {
        return streamer;
    }

    public boolean isjBundler() {
        return jBundler;
    }
}
