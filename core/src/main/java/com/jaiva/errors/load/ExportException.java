package com.jaiva.errors.load;

import com.jaiva.interpreter.libs.BaseLibrary;
import com.jaiva.interpreter.libs.Globals;
import com.jaiva.interpreter.runtime.IConfig;

/**
 * When caling {@link BaseLibrary#getVfs(IConfig, Globals)} with a library that has export promises.
 */
public final class ExportException extends LoadException {
    public ExportException(Class<?> clz, String message) {
        super("Failed to export symbols for " + clz.getName() + ": " + message);
    }
}
