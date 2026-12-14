package com.jaiva.errors.load;

import io.github.yetnt.utils.builders.AnsiColour;
import org.jetbrains.annotations.NotNull;

/**
 * When {@code BaseLibrary#instantiate(Class, IConfig, Globals)} runs into reflection issues.
 */
public final class InvalidLibraryClassException extends LoadException {
    public InvalidLibraryClassException(@NotNull Class<?> clazz, String message) {
        super("Cannot load the " + clazz.getName() + " library: " + AnsiColour.printInline(message, AnsiColour.FORE.RED));
    }

    public InvalidLibraryClassException(@NotNull Class<?> clazz, @NotNull Exception e) {
        super("Cannot load the " + clazz.getName() + " library: " + AnsiColour.printInline(e.getMessage(), AnsiColour.FORE.RED));
    }
}
