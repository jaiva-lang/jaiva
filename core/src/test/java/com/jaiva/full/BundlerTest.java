package com.jaiva.full;

import com.jaiva.JBundler;
import com.jaiva.errors.DebugException;
import com.jaiva.errors.JaivaException;
import com.jaiva.interpreter.libs.BaseLibrary;
import com.jaiva.interpreter.libs.annotation.PublicLibrary;
import com.jaiva.interpreter.runtime.IConfig;
import com.jaiva.interpreter.symbol.var.BaseVariable;
import com.jaiva.interpreter.symbol.fn.CallProperties;
import com.jaiva.interpreter.symbol.fn.ImplementedFunction;
import com.jaiva.tokenizer.tokens.Token;
import com.jaiva.tokenizer.jdoc.JDoc;
import com.jaiva.tokenizer.tokens.specific.TFunction;
import com.jaiva.tokenizer.tokens.specific.TStringVar;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static com.jaiva.full.Files.BUNDLER_JIV;

@PublicLibrary(path = "customPath")
class CustomLib extends BaseLibrary {

    public CustomLib(IConfig<Object> config) throws JaivaException {
        add(new FEcho());
        add(new VVar());
    }

    static class FEcho extends ImplementedFunction {
        public FEcho() throws JaivaException {
            super("echo", new TFunction("echo", new String[] {"arg1"}, null, -1, JDoc.from("d")));
            freeze();
            this.token.setExportSymbol(true);
        }

        @Override
        public Object call(@NotNull CallProperties callProperties) throws Exception {
            this.checkParams(callProperties.toCheckParams());
            return callProperties.params().getFirst();
        }
    }

    static class VVar extends BaseVariable {
        public VVar() throws JaivaException {
            super("poop", new TStringVar("poop", "factuality", -1, JDoc.from("The best string")), "facuality");
            freeze();
            this.token.setExportSymbol(true);
        }
    }
}

public class BundlerTest {

    @Test
    void test1() {
        try {
            JBundler jb = new JBundler(BUNDLER_JIV.toString(), CustomLib.class);
            jb.run();

            // DebugException was not thrown. Test failure.
            Assertions.fail("Expected DebugException, but no exception was thrown.");
        } catch (DebugException e) {
            // check that there is no error
            Assertions.assertNull(e.error, "An error ocurred and was saved into DebugException.error");

            System.out.println(e.components);
        } catch (Exception e) {
            // catch any other exception that we realistically don't want to catch
            Assertions.fail("Exception thrown: " + e.getMessage(), e);
        }
    }
}
