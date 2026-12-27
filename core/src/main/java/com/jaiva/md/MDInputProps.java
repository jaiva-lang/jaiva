package com.jaiva.md;

import com.jaiva.interpreter.scope.ToolingReady;
import com.jaiva.interpreter.libs.BaseLibrary;

/**
 * The input file or class we are documenting.
 * @param isLib Whether we're documenting an internal library or not.
 * @param type The type, its either a class (always internals) or a file (user file, or an internal jaiva lib thats itself a file)
 * @param toolingReady The tooling ready object. which includes the unique VFS and anything else that's exported.
 * @param libClass The library class if applicable (Nullable)
 */
public record MDInputProps(
        boolean isLib,
        Type type,
        ToolingReady toolingReady,
        BaseLibrary libClass
) {
    public enum Type {
        FILE, CLASS
    }
}
