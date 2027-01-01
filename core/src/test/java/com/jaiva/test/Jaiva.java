package com.jaiva.test;

import com.jaiva.tokenizer.tokens.*;
import com.jaiva.tokenizer.tokens.metadata.CodeRegion;
import com.jaiva.tokenizer.tokens.metadata.farg.FunctionArg;
import com.jaiva.tokenizer.tokens.specific.*;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Assertions;

import java.util.ArrayList;
import java.util.function.Predicate;

@SuppressWarnings("unchecked")
public final class Jaiva {
    public static <T extends TokenDefault<? super T>> T assertAndCastToken(Object token, Class<T> clz) {
        if (token instanceof TokenDefault<?> l) {
            // Normally other tokens wrap others by calling .toToken()
            // but in the case where it can really only ever be one token
            // e.g. expressions in ternaries or if statements, it gets the token directly
            // hence handle it here
            Assertions.assertInstanceOf(clz, token);
            return (T) l;
        }
        Assertions.assertInstanceOf(Token.class, token);
        Token<?> e = (Token<?>) token;
        return assertAndCastToken(e, clz);
    }

    public static <T extends TokenDefault<? super T>> T assertAndCastToken(Token<?> token, Class<T> clz) {
        Assertions.assertNotNull(token);
        Assertions.assertInstanceOf(
                clz, token.value(),
                "Token was expected to be " + clz.getSimpleName() + ". Was instead " + token.value().getClass().getSimpleName()
                );
        return (T) token.value();
    }

    public static void assertLineNumber(TokenDefault<?> token, int expectedLineNumber) {
        Assertions.assertNotNull(token);
        Assertions.assertEquals(
                expectedLineNumber,
                token.getLineNumber(),
                "The " + token.getName() + " token (" + token.getClass().getSimpleName() + ") "
                + "was expected to be on line number " + expectedLineNumber
        );
    }

    public static void assertCodeblockLineNumber(CodeRegion token, int sameLineNumber) {
        assertCodeblockLineNumber(token, sameLineNumber, sameLineNumber);
    }

    public static void assertCodeblockLineNumber(CodeRegion token, int expectedLineNumber, int expectdEndNumber) {
        Assertions.assertNotNull(token);
        Assertions.assertEquals(
                expectedLineNumber,
                token.lineNumber,
                "The codeblock token (" + token.getClass().getSimpleName() + ") "
                        + "was expected to be on line number " + expectedLineNumber
        );
        Assertions.assertEquals(
                expectdEndNumber,
                token.lineNumberEnd,
                "The codeblock token (" + token.getClass().getSimpleName() + ") "
                + "was expected to end on line number " + expectdEndNumber
        );
    }

    public static ArrayList<CodeRegion> assertConstruct(TConstruct construct, int codeblockAmount) {
        Assertions.assertNotNull(construct);

        Assertions.assertEquals(
                codeblockAmount,
                construct.getCodeBlocks().size()
        );

        return construct.getCodeBlocks();
    }

    public static void assertFunctionDefinition(
            @NotNull TFunction function, ArrayList<FunctionArg> expectedArgs,
            boolean expectedVarArgs,
            @NotNull Predicate<String> defintionStringPredicate
    ) {
        // Arguments
        Assertions.assertIterableEquals(expectedArgs, function.getArgs());
        // Not Var Args
        Assertions.assertEquals(expectedVarArgs, function.isVarArgs());
        // Definition string matches
        Assertions.assertTrue(defintionStringPredicate.test(function.toDefinitionString()));
    }

    public static <T extends TokenDefault<? super T>> T assertLambdaDefinitionAndValue(
            int lineNumber,
            @NotNull TLambda lambda, ArrayList<FunctionArg> expectedArgs,
            boolean expectedVarArgs,
            Class<T> clz
    ) {
        assertFunctionDefinition(lambda, expectedArgs, expectedVarArgs,
                (a) -> a.startsWith("F~__lambda__ln"+lineNumber)
        );
        assertLineNumber(lambda, lineNumber);
        Assertions.assertTrue(lambda.getName().contains(String.valueOf(lineNumber)));
        CodeRegion body = assertConstruct(lambda, 1).getFirst();
        assertCodeblockLineNumber(body, lineNumber);
        Assertions.assertEquals(1, body.lines.size());

        TFuncReturn returnTok = assertAndCastToken(body.lines.getFirst(), TFuncReturn.class);
        assertLineNumber(returnTok, lineNumber);

        T tok = assertAndCastToken(returnTok.getValue(), clz);
        assertLineNumber(tok, lineNumber);
        return tok;
    }

    public static void assertReferenceProperties(
            TReference reference,
            boolean length,
            boolean spread
    ) {
        Assertions.assertEquals(length, reference.getLength());
        Assertions.assertEquals(spread, reference.getSpreadArr());
    }

    public static void assertLoopType(
            TForLoop forLoop,
            LoopType type
    ) {
        if (type == LoopType.ARR) {
            Assertions.assertNotNull(forLoop.getArray());
            Assertions.assertNull(forLoop.getIncrement());
            Assertions.assertInstanceOf(
                    TVarRef.class,
                    forLoop.getVariable()
            );
        } else {
            Assertions.assertNull(forLoop.getArray());
            Assertions.assertNotNull(forLoop.getIncrement());
            Assertions.assertInstanceOf(
                    TVariable.class,
                    forLoop.getVariable()
            );
        }
    }

    public static enum LoopType {
        CSTYLE, ARR
    }
}
