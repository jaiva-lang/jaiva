package com.jaiva.full;

import java.util.ArrayList;
import java.util.Arrays;

import com.jaiva.tokenizer.tokens.specific.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.jaiva.Main;
import com.jaiva.tokenizer.tokens.Token;

import static com.jaiva.full.Files.*;

public class TokTest {

    @Test
    void fileJiv() {
        try {

            // or invoke the required things so we can customize the environment.
            ArrayList<Token<?>> tokens = Main.parseTokens(FILE_JIV.toString(), false);

            // check that there are exactly 3 outer tokens.
            Assertions.assertEquals(3, tokens.size(), "Token size is NOT exactly 3.");

            // check that the last token is a TFuncCall
            Assertions.assertInstanceOf(TFuncCall.class, ((Token) tokens.getLast()).value(),
                    "The last token is not a function call, thats weird thats literally what causes this DebugException.");
            // As this was emitted, the LAST token in the tokens list, should be a TFuncCall
            // and it's first parameter, should contain the exact same stirng.
            // Check if the tokenizer has the string.
            Assertions.assertEquals("Hello World$!",
                    ((TFuncCall) ((Token) tokens.getLast()).value()).getArgs().get(0),
                    "d_emit did not receive the exact stirng hello world (Token)");
        } catch (Exception e) {
            // catch any other exception that we realistically don't want to catch
            Assertions.fail("Exception thrown: " + e.getMessage(), e);
        }
    }

    @Test
    void file2Jiv() {
        try {
            // run main directly
            // Main.main(new String[] { fileJIV, "-d" });

            // or invoke the required things so we can customize the environment.
            ArrayList<Token<?>> tokens = Main.parseTokens(FILE2_JIV.toString(), false);

            // Now the pain begins...

            System.out.println(tokens.toString());

            // Check for 3 tokens
            Assertions.assertEquals(3, tokens.size(), "More or less than 3 tokens???");

            // Check the first token
            {
                // The first token should be a TImport token
                Assertions.assertInstanceOf(TImport.class, tokens.getFirst().value(),
                        "The first token is not of the TImport class");
                TImport i = (TImport) tokens.getFirst().value();

                // Line number check
                Assertions.assertEquals(4, i.getLineNumber(), "Import is not on line 4");

                // check that it's path contains "debug.jiv"
                Assertions.assertTrue(i.getFilePath().contains("debug.jiv"),
                        "Path in TImprot doesn't contain \"debug.jiv\"");

                // No symbols where defined (wildcard import)
                Assertions.assertTrue(i.getSymbols().isEmpty(),
                        "TImport contains specific symbols when it shouldn't");
            }

            // Check the second token
            {
                // The second token, should be a TFunction token on line 7
                Assertions.assertInstanceOf(TFunction.class, tokens.get(1).value(),
                        "The second token is not of the TFunction class");
                TFunction f = (TFunction) tokens.get(1).value();

                Assertions.assertEquals(7, f.getLineNumber());

                // The name should be "F~infinity" with no args.
                Assertions.assertEquals("F~infinity", f.getName(), "ImplementedFunction is not \"F~infinity\"");
                Assertions.assertTrue(f.getArgs().size() == 0 || f.getArgs().getFirst().equals(""),
                        "ImplementedFunction was defined with arguments??");

                // function body starts a line 7 and ends at line 9
                Assertions.assertEquals(7, f.getBody().lineNumber,
                        "ImplementedFunction body starts on a different line number other than 7");
                Assertions.assertEquals(9, f.getBody().lineNumberEnd,
                        "ImplementedFunction body ends on a different line number other than 9");

                // It's body should contain 1 token.
                Assertions.assertEquals(1, f.getBody().lines.size(),
                        "ImplementedFunction body contains more or less than 1 token.");
                // That token should be a TFuncReturn
                Assertions.assertInstanceOf(TFuncReturn.class,
                        ((Token) f.getBody().lines.getFirst()).value(),
                        "First line of function body is not a return statement.");
                TFuncReturn return1 = (TFuncReturn) ((Token) f.getBody().lines.getFirst()).value();
                // This TFuncReturn shold be on line number 8.
                Assertions.assertEquals(8, return1.getLineNumber(), "Return statement is not on line 8.");

                // the return should hold a TVarRef
                Assertions.assertInstanceOf(TVarRef.class, ((Token) return1.getValue()).value(),
                        "Return value is not a variable reference.");

                TVarRef varRef = (TVarRef) ((Token) return1.getValue()).value();
                // both the TVarRef and TFuncReturn should be on the same line. Line 8.
                Assertions.assertEquals(8, varRef.getLineNumber(), "Variable reference is not on line 8.");
                // the TVarRef should hold the string in it's varName "infinity"
                Assertions.assertEquals("infinity", varRef.getVarName(),
                        "Variable reference does not reference a symbol with the name \"infinity\"");

            }

            // and now the function call

            {
                // Check that it does indeed exist as is a TFuncCall
                Assertions.assertInstanceOf(TFuncCall.class, tokens.getLast().value(),
                        "The last token is not of the TFuncCall class");
                TFuncCall f = (TFuncCall) tokens.getLast().value();

                // Line number check (We'll be chekcing the line numnebr so often, might as well
                // save it as a constant)
                final int LINE_NUMBER = 14;

                // Currently looking at:
                /*
                 * d_emit(infinity(idk - 1, -10 + 3)(true && aowa)(1 / 10)("string things" !=
                 * 10e4))
                 */
                Assertions.assertEquals(LINE_NUMBER, f.getLineNumber(),
                        "d_emit function call is not on line number 14");
                Assertions.assertEquals("d_emit", f.getFunctionName(),
                        "d_emit function call is not \"d_emit\"");
                Assertions.assertEquals(1, f.getArgs().size(),
                        "d_emit was given more or less args than expected.");
                Assertions.assertInstanceOf(TFuncCall.class, ((Token) f.getArgs().getFirst()).value());

                TFuncCall call4 = (TFuncCall) ((Token) f.getArgs().getFirst()).value();
                // Currently looking at:
                /*
                 * infinity(idk - 1, -10 + 3)(true && aowa)(1 / 10)("string things" != 10e4)
                 * 
                 * which means a function who's name is inner TFuncCall,
                 * who's args is a TStatement ("string things" != 10e4)
                 */
                Assertions.assertEquals(LINE_NUMBER, call4.getLineNumber(), "Last call, is not on line 14");
                Assertions.assertEquals(1, call4.getArgs().size(),
                        "Last call, has more or less args than 1");
                Assertions.assertInstanceOf(TExpression.class,
                        (TExpression) ((Token) call4.getArgs().getFirst()).value(),
                        "Last call's arguments is not a TStatement.");
                TExpression lastCallStatement = (TExpression) ((Token) call4.getArgs().getFirst()).value();
                Assertions.assertEquals(LINE_NUMBER, lastCallStatement.getLineNumber(),
                        "Last call's TStatement is not on line 14");
                Assertions.assertEquals("!=", lastCallStatement.getOp(),
                        "Last call's TStatement's operator is not !=");
                Assertions.assertEquals("string things", lastCallStatement.getlHandSide(),
                        "Last call's TStatement's left hand side is incorrect.");
                Assertions.assertEquals(10e4, lastCallStatement.getrHandSide(),
                        "Last call's TStatement's right hand side is incorrect.");
                Assertions.assertInstanceOf(TFuncCall.class, ((Token) call4.getFunctionName()).value(),
                        "Last call's function name is not a function call.");

                TFuncCall call3 = (TFuncCall) ((Token) call4.getFunctionName()).value();
                // Currently looking at:
                /*
                 * infinity(idk - 1, -10 + 3)(true && aowa)(1 / 10)
                 * 
                 * which means a function who's name is inner TFuncCall,
                 * who's args is a TStatement (1 / 10)
                 */
                Assertions.assertEquals(LINE_NUMBER, call3.getLineNumber(), "3rd call, is not on line 14");
                Assertions.assertEquals(1, call3.getArgs().size(), "3rd call, has more or less args than 1");
                Assertions.assertInstanceOf(TExpression.class,
                        (TExpression) ((Token) call3.getArgs().getFirst()).value(),
                        "3rd call's arguments is not a TStatement.");
                TExpression call3Statement = (TExpression) ((Token) call3.getArgs().getFirst()).value();
                Assertions.assertEquals(LINE_NUMBER,
                        call3Statement.getLineNumber(),
                        "3rd call's TStatement is not on line 14");
                Assertions.assertEquals("/",
                        call3Statement.getOp(),
                        "3rd call's TStatement's operator is not /");
                Assertions.assertEquals(1,
                        call3Statement.getlHandSide(),
                        "3rd call's TStatement's left hand side is incorrect.");
                Assertions.assertEquals(10,
                        call3Statement.getrHandSide(),
                        "3rd call's TStatement's right hand side is incorrect.");
                Assertions.assertInstanceOf(TFuncCall.class, ((Token) call3.getFunctionName()).value(),
                        "3rd call's function name is not a function call.");

                TFuncCall call2 = (TFuncCall) ((Token) call3.getFunctionName()).value();
                // Currently looking at:
                /*
                 * infinity(idk - 1, -10 + 3)(true && aowa)
                 * 
                 * which means a function who's name is inner TFuncCall,
                 * who's args is a TStatement (true && aowa)
                 */
                Assertions.assertEquals(LINE_NUMBER, call2.getLineNumber(), "2nd call, is not on line 14");
                Assertions.assertEquals(1, call2.getArgs().size(), "2nd call, has more or less args than 1");
                Assertions.assertInstanceOf(TExpression.class,
                        (TExpression) ((Token) call2.getArgs().getFirst()).value(),
                        "2nd call's arguments is not a TStatement.");
                TExpression call2Statement = (TExpression) ((Token) call2.getArgs().getFirst()).value();
                Assertions.assertEquals(LINE_NUMBER,
                        call2Statement.getLineNumber(),
                        "2nd call's TStatement is not on line 14");
                Assertions.assertEquals("&&",
                        call2Statement.getOp(),
                        "2nd call's TStatement's operator is not &&");
                Assertions.assertEquals(true,
                        call2Statement.getlHandSide(),
                        "2nd call's TStatement's left hand side is incorrect.");
                Assertions.assertEquals(false,
                        call2Statement.getrHandSide(),
                        "2nd call's TStatement's right hand side is incorrect.");
                Assertions.assertInstanceOf(TFuncCall.class, ((Token) call2.getFunctionName()).value(),
                        "2nd call's function name is not a function call.");

                TFuncCall call1 = (TFuncCall) ((Token) call2.getFunctionName()).value();
                // Currently looking at:
                /*
                 * infinity(idk - 1, -10 + 3)
                 * 
                 * which means a function who's name is finally, a string "infinity"
                 * who's has 2 args (idk - 1, -10 + 3)
                 * arg1: idk - 1
                 * arg2: -10 + 3 (Where -10 is itself a TStatement, being 10 * -1)
                 */
                Assertions.assertEquals(LINE_NUMBER, call1.getLineNumber(), "First call, is not on line 14");
                Assertions.assertEquals(2, call1.getArgs().size(),
                        "First call, has more or less args than 1");
                Assertions.assertInstanceOf(TExpression.class,
                        (TExpression) ((Token) call1.getArgs().getFirst()).value(),
                        "First call's 1st arg is not a TStatement.");
                Assertions.assertInstanceOf(TExpression.class,
                        (TExpression) ((Token) call1.getArgs().getLast()).value(),
                        "First call's 2nd arg is not a TStatement.");
                TExpression call1Statement1 = (TExpression) ((Token) call1.getArgs().getFirst()).value();
                TExpression call1Statement2 = (TExpression) ((Token) call1.getArgs().getLast()).value();

                Assertions.assertEquals(LINE_NUMBER,
                        call1Statement1.getLineNumber(),
                        "First call's TStatement (arg1) is not on line 14");
                Assertions.assertEquals(LINE_NUMBER,
                        call1Statement2.getLineNumber(),
                        "First call's TStatement (arg2) is not on line 14");
                // ARG 1 CHECKING
                Assertions.assertEquals("-",
                        call1Statement1.getOp(),
                        "First call's TStatement's (arg1) operator is not -");
                Assertions.assertInstanceOf(TVoidValue.class,
                        call1Statement1.getlHandSide(),
                        "First call's TStatement's (arg1) left hand side is incorrect.");
                Assertions.assertEquals(1,
                        call1Statement1.getrHandSide(),
                        "First call's TStatement's (arg1) right hand side is incorrect.");
                // ARG 2 CHECKING
                Assertions.assertEquals("+",
                        call1Statement2.getOp(),
                        "First call's TStatement's (arg2) operator is not -");
                Assertions.assertInstanceOf(TExpression.class,
                        ((Token) call1Statement2.getlHandSide()).value(),
                        "First call's TStatement's (arg2) left hand side is incorrect.");
                TExpression st2lhs = (TExpression) ((Token) call1Statement2.getlHandSide()).value();

                Assertions.assertEquals(LINE_NUMBER,
                        st2lhs.getLineNumber(),
                        "First call's TStatement (arg2) is not on line 14");
                Assertions.assertEquals("*",
                        st2lhs.getOp(),
                        "First call's TStatement's (arg2) left hand side's inner operator is not *");
                Assertions.assertEquals(-1,
                        st2lhs.getlHandSide(),
                        "First call's TStatement's (arg2) left hand side's lhs is incorrect.");
                Assertions.assertEquals(10,
                        st2lhs.getrHandSide(),
                        "First call's TStatement's (arg2) right hand side's rhs is incorrect.");

                Assertions.assertEquals(3,
                        call1Statement2.getrHandSide(),
                        "First call's TStatement's (arg2) right hand side is incorrect.");

                Assertions.assertEquals("infinity", call1.getFunctionName(),
                        "First call's function name is not a function call.");
            }

        } catch (Exception e) {
            // catch any other exception that we realistically don't want to catch
            Assertions.fail("Exception thrown: " + e.getMessage(), e);
        }
    }

    @Test
    void importJiv() {
        try {

            // or invoke the required things so we can customize the environment.
            ArrayList<Token<?>> tokens = Main.parseTokens(IMPORT_JIV.toString(), false);

            // check that there are exactly 3 outer tokens.
            Assertions.assertEquals(3, tokens.size(), "Token size is NOT exactly 3.");

            // first 2 tokens should all be TImport tokens
            tokens.subList(0, 2)
                    .forEach(token -> Assertions.assertInstanceOf(TImport.class,
                            ((Token<?>) token).value(),
                            token + " is not a TImport."));

            TImport import1 = (TImport) tokens.getFirst().value();
            TImport import2 = (TImport) tokens.get(1).value();

            Assertions.assertEquals(1, import1.getLineNumber(), "First import is on the wrong line.");
            Assertions.assertTrue(import1.getFilePath().contains("math.jiv"),
                    "Second import doesnt contain math.jiv in its path");
            Assertions.assertEquals(new ArrayList<>(Arrays.asList("m_pi", "m_sqrt")), import1.getSymbols(),
                    "Second import does not import the correct symbols");

            Assertions.assertEquals(2, import2.getLineNumber(), "Last import is on the wrong line.");
            Assertions.assertTrue(import2.getFilePath().contains("debug.jiv"),
                    "Third import doesnt contain debug.jiv");
            Assertions.assertEquals(new ArrayList<>(), import2.getSymbols(),
                    "Third import imports symbols when it should be a wildcard import.");

            // Last token should be a TFuncCall
            Assertions.assertInstanceOf(TFuncCall.class, tokens.getLast().value(),
                    "Last toke is not a TFuncCall");
            // on line 7
            TFuncCall tFuncCall = (TFuncCall) tokens.getLast().value();
            Assertions.assertEquals(4, tFuncCall.getLineNumber(), "TFuncCall is not on line 4");
            Assertions.assertEquals("d_emit", tFuncCall.getFunctionName(), "ImplementedFunction call is not d_emit");

            ArrayList<String> values = new ArrayList<>(
                    Arrays.asList("m_pi", "m_sqrt"));
            ArrayList<Object> arr = tFuncCall.getArgs();


            // Check against each value in the array.
            Assertions.assertEquals(values.size(), arr.size(), "Array content does not match expected value of 2");
            for (int i = 0; i < values.size(); i++) {
                Object v = arr.get(i);
                Assertions.assertInstanceOf(TVarRef.class, ((Token<?>) v).value(),
                        v + " is not a TVarRef");
                TVarRef varRef = (TVarRef) ((Token<?>) v).value();
                Assertions.assertEquals(4, varRef.getLineNumber(),
                        "TVarRef in arr array (" + varRef.getVarName() + ") is not on line 4.");
                Assertions.assertEquals(values.get(i), varRef.getVarName(),
                        "TVarRef in arr array (" + varRef.getVarName()
                                + ") does not refer to it's expected value "
                                + values.get(i));
                Assertions.assertNull(varRef.getIndex(),
                        "TVarRef in arr array (" + varRef.getVarName()
                                + ") contains an index when it shouldnt");
                Assertions.assertFalse(varRef.getLength(),
                        "TVarRef in arr array (" + varRef.getVarName()
                                + ") has a length boolea when it shouldnt");
            }

        } catch (Exception e) {
            // catch any other exception that we realistically don't want to catch
            Assertions.fail("Exception thrown: " + e.getMessage(), e);
        }
    }


    @Test
    void commentsJiv() {
        try {

            // or invoke the required things so we can customize the environment.
            ArrayList<Token<?>> tokens = Main.parseTokens(COMMENTS_JIV.toString(), false);

            // check that there are exactly 1 outer tokens.
            Assertions.assertEquals(1, tokens.size(), "Token size is NOT exactly 1.");

            // Assert that it is indeed an If Statement
            Assertions.assertInstanceOf(TIfStatement.class, tokens.getFirst().value(), "FIrst token is not an if statement.");

            TIfStatement ifStatement = (TIfStatement) tokens.getFirst().value();

            // Assert only 2 lines within the TStatement
            Assertions.assertEquals(2, ifStatement.getBody().lines.size(), "If statement contains too many or too little tokens.");

            ArrayList<Token<?>> ifStatementBody = ifStatement.getBody().lines;

            // In this test we don't care what the tokens exactly are, we care of the line number.
            Assertions.assertEquals(17, ifStatementBody.getFirst().value().getLineNumber(), "First token is not on line numebr 17");
            Assertions.assertEquals(20, ifStatementBody.getLast().value().getLineNumber(), "Last token is not on line numebr 20");
        } catch (Exception e) {
            // catch any other exception that we realistically don't want to catch
            Assertions.fail("Exception thrown: " + e.getMessage(), e);
        }
    }
}
