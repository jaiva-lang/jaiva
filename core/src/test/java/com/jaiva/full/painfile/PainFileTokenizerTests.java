package com.jaiva.full.painfile;

import com.jaiva.errors.JaivaException;
import com.jaiva.test.Jaiva;
import com.jaiva.tokenizer.jdoc.JDoc;
import com.jaiva.tokenizer.jdoc.tags.DParameter;
import com.jaiva.tokenizer.tokens.metadata.CodeRegion;
import com.jaiva.tokenizer.tokens.Token;
import com.jaiva.tokenizer.tokens.metadata.farg.FunctionArg;
import com.jaiva.tokenizer.tokens.specific.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

public class PainFileTokenizerTests{

    static PainFileTester pft;
    static ArrayList<Token<?>> tokens;

    @BeforeAll
    static void setUp() throws Exception{
        pft = new PainFileTester();
        tokens = pft.tokenize();
    }

    @Test
    void structureTest() {
        Assertions.assertNotNull(tokens);

        // The file should contain 11 top level tokens
        Assertions.assertEquals(11, tokens.size(),
                "Tokenizer emitted more than the expected 11 tokens ("+tokens.size()+")."
        );
    }

    @Test
    void importsTest() {
        TImport arraysImport = Jaiva.assertAndCastToken(tokens.getFirst(), TImport.class);
        TImport debugImport = Jaiva.assertAndCastToken(tokens.get(1), TImport.class);

        Jaiva.assertLineNumber(arraysImport, 26);
        Jaiva.assertLineNumber(debugImport, 27);

        Assertions.assertNotNull(arraysImport);
        Assertions.assertNotNull(debugImport);

        // Imports are normalised to the user's directory even if library so check for the name
        // contained in the import

        Assertions.assertTrue(arraysImport.getFileName().contains("arrays"));
        Assertions.assertTrue(debugImport.getFileName().contains("debug"));

        Assertions.assertTrue(arraysImport.isLib());
        Assertions.assertTrue(debugImport.isLib());

        Assertions.assertEquals(new ArrayList<>(), arraysImport.getSymbols());
        Assertions.assertEquals(new ArrayList<>(List.of("d_emit")), debugImport.getSymbols());
    }

    @Test
    void replaceOddChar_functionDefintion() throws JaivaException {
        TFunction replaceOddChar =  Jaiva.assertAndCastToken(tokens.get(2), TFunction.class);
        Jaiva.assertLineNumber(replaceOddChar, 34);
        // name with F~ prepended to it
        Assertions.assertEquals("F~replaceOddChar", replaceOddChar.getName());

        // ImplementedFunction is exportedc with * syntax
        Assertions.assertTrue(replaceOddChar.isExportSymbol());

        Jaiva.assertFunctionDefinition(
                replaceOddChar, FunctionArg.from(1, null, "original", "[const] c"),
                false,
                (actual) -> actual.equals("F~replaceOddChar(original, c)")
        );

        // ImplementedFunction has only a single body
        CodeRegion body = Jaiva.assertConstruct(replaceOddChar, 1).getFirst();

        // the body goes to line number 45 and has 5 tokens
        Jaiva.assertCodeblockLineNumber(
                body, 34, 45
        );
        Assertions.assertEquals(5, body.lines.size());
    }

    @Test
    void replaceOddChar_jdoc() {
        TFunction replaceOddChar =  Jaiva.assertAndCastToken(tokens.get(2), TFunction.class);
        Assertions.assertNotNull(replaceOddChar.getTooltip());
        Assertions.assertInstanceOf(JDoc.class, replaceOddChar.getTooltip());
        JDoc doc = (JDoc) replaceOddChar.getTooltip();
        Assertions.assertNotNull(doc.getDescription());
        Assertions.assertEquals(
                "My lovely function which replaces the odd character",
                doc.getDescription().trim()
        );
        ArrayList<DParameter> parameterDocs = doc.getParameters();
        Assertions.assertEquals(2,  parameterDocs.size());
        // first param's doc
        DParameter originalDoc = parameterDocs.getFirst();
        Assertions.assertEquals("original", originalDoc.varName);
        Assertions.assertEquals("string", originalDoc.type);
        Assertions.assertFalse(originalDoc.optional);
        Assertions.assertEquals("The original text", originalDoc.desc);
        // second param's doc
        DParameter cDoc = parameterDocs.getLast();
        Assertions.assertEquals("c", cDoc.varName);
        Assertions.assertEquals("string", cDoc.type);
        Assertions.assertFalse(cDoc.optional);
        Assertions.assertEquals(
                "The char to replace with. If this isn't a string" +
                        " then just return the input",
                cDoc.desc);
        // returns doc
        String returnsDoc = doc.getReturns();
        Assertions.assertEquals(
                "A new string with the odd characters replaced with c (0-indexed)",
                returnsDoc
        );
    }

    @Test
    void replaceOddChar_Body() {
        TFunction replaceOddChar =  Jaiva.assertAndCastToken(tokens.get(2), TFunction.class);
        CodeRegion body = replaceOddChar.getCodeBlocks().getFirst();
        ArrayList<Token<?>> funcBody =  body.lines;

        // 5 tokens
        Assertions.assertEquals(5, funcBody.size());

        // maak originalAsCharArray <- arrLit(original:::)!
        {
            TUnknownScalar<?, ?> originalAsCharArray = Jaiva.assertAndCastToken(funcBody.getFirst(), TUnknownScalar.class);
            Jaiva.assertLineNumber(originalAsCharArray, 35);
            Assertions.assertEquals("originalAsCharArray", originalAsCharArray.getName());
            Assertions.assertInstanceOf(Token.class, originalAsCharArray.getValue());
            TFuncCall arrLitFuncCall = Jaiva.assertAndCastToken((Token<?>) originalAsCharArray.getValue(), TFuncCall.class);
            Jaiva.assertLineNumber(arrLitFuncCall, 35);
            Assertions.assertEquals("arrLit", arrLitFuncCall.getFunctionName());
            Assertions.assertEquals(1, arrLitFuncCall.getArgs().size());
            Jaiva.assertReferenceProperties(
                    arrLitFuncCall,
                    false,   // No length
                    false           // No spread
            );
            TVarRef original = Jaiva.assertAndCastToken(arrLitFuncCall.getArgs().getFirst(), TVarRef.class);
            Jaiva.assertLineNumber(original, 35);
            Assertions.assertEquals("original", original.getVarName());
            Jaiva.assertReferenceProperties(
                    original,
                    false,      // No length
                    true               // Spread.
            );

        }

        /*
        if (typeOf(c) != "string") ->
            khutla original!
        <~
         */
        {
            TIfStatement ifStatement = Jaiva.assertAndCastToken(funcBody.get(1), TIfStatement.class);
            Jaiva.assertLineNumber(ifStatement, 36);
            Assertions.assertTrue(ifStatement.isShorthand());

            // the expression
            TExpression expr = Jaiva.assertAndCastToken(
                    ifStatement.getConditionToken(),
                    TExpression.class
            );
            Jaiva.assertLineNumber(expr, 36);
            Assertions.assertEquals("!=", expr.getOp());
            // left hand side 'typeOf(c)'
            TFuncCall typeOfFuncCall = Jaiva.assertAndCastToken(expr.getlHandSide(), TFuncCall.class);
            Jaiva.assertLineNumber(typeOfFuncCall, 36);
            Assertions.assertEquals("typeOf", typeOfFuncCall.getFunctionName());
            Assertions.assertEquals(1, typeOfFuncCall.getArgs().size());
            Jaiva.assertReferenceProperties(
                    typeOfFuncCall,
                    false,          // No length
                    false                   // No Spread
            );
            TVarRef cRef = Jaiva.assertAndCastToken(typeOfFuncCall.getArgs().getFirst(), TVarRef.class);
            Jaiva.assertLineNumber(cRef, 36);
            Assertions.assertEquals("c", cRef.getVarName());
            Jaiva.assertReferenceProperties(
                    cRef,
                    false,      // No length
                    false               // No spread
            );
            // right hand side '"string"'
            Assertions.assertEquals("string", expr.getrHandSide());

            // body
            ArrayList<CodeRegion> ifBodies =
                    Jaiva.assertConstruct(ifStatement, 1);
            CodeRegion ifBody = ifBodies.getFirst();
            Jaiva.assertCodeblockLineNumber(
                    ifBody, 36, 36
            );
            Assertions.assertEquals(1, ifBody.lines.size());
            TFuncReturn funcReturn = Jaiva.assertAndCastToken(ifBody.lines.getFirst(), TFuncReturn.class);
            Jaiva.assertLineNumber(funcReturn, 36);
            TVarRef originalVarRef = Jaiva.assertAndCastToken(funcReturn.getValue(), TVarRef.class);
            Jaiva.assertLineNumber(originalVarRef, 36);
            Assertions.assertEquals("original", originalVarRef.getVarName());
            Jaiva.assertReferenceProperties(
                    originalVarRef,
                    false,      // No length
                    false       // No Spread
            );
        }

        // maak out <- ""
        {
            TStringVar outVar = Jaiva.assertAndCastToken(
                    funcBody.get(2), TStringVar.class
            );
            Jaiva.assertLineNumber(outVar, 39);
            Assertions.assertEquals("out", outVar.getName());
            Assertions.assertEquals("", outVar.getValue());
        }

        /*
        colonize (i <- 0 <| i < originalAsCharArray~ <| +) ->
            maak let <- originalAsCharArray[i]!
            out <- out + (i % 2 != 0 => c however let)!
        <~
         */
        // Oh God.
        {
            TForLoop colonizeLoop = Jaiva.assertAndCastToken(funcBody.get(3), TForLoop.class);
            Jaiva.assertLineNumber(colonizeLoop, 40);
            Jaiva.assertLoopType(
                    colonizeLoop, Jaiva.LoopType.CSTYLE
            );
            // i <- 0
            TNumberVar iVar = Jaiva.assertAndCastToken(colonizeLoop.getVariable(),  TNumberVar.class);
            Jaiva.assertLineNumber(iVar, 40);
            Assertions.assertEquals("i", iVar.getName());
            Assertions.assertEquals(0, iVar.getValue());
            // i < originalAsCharArray~
            TExpression expr = Jaiva.assertAndCastToken(colonizeLoop.getCondition(), TExpression.class);
            Jaiva.assertLineNumber(expr, 40);
            Assertions.assertEquals("<", expr.getOp());

            // left hand side 'i'
            TVarRef iRef = Jaiva.assertAndCastToken(expr.getlHandSide(), TVarRef.class);
            Jaiva.assertLineNumber(iRef, 40);
            Assertions.assertEquals("i", iRef.getVarName());
            Jaiva.assertReferenceProperties(
                    iRef, false, false
            );
            // right hand side 'originalAsCharArray~'
            TVarRef originalAsCharArrayRef1 =
                    Jaiva.assertAndCastToken(expr.getrHandSide(), TVarRef.class);
            Jaiva.assertLineNumber(originalAsCharArrayRef1, 40);
            Assertions.assertEquals("originalAsCharArray", originalAsCharArrayRef1.getVarName());
            Jaiva.assertReferenceProperties(
                    originalAsCharArrayRef1,
                    true,
                    false
            );

            // increment, in this case just "+"
            Assertions.assertEquals("+", colonizeLoop.getIncrement());
            ArrayList<CodeRegion> list =
                    Jaiva.assertConstruct(colonizeLoop, 1);
            CodeRegion colLoopBody =
                    list.getFirst();
            Jaiva.assertCodeblockLineNumber(
                    colLoopBody, 40, 43
            );
            // 2 tokens
            Assertions.assertEquals(2,  colLoopBody.lines.size());
            ArrayList<Token<?>> colonizeLoopBody =
                    colLoopBody.lines;

            // maak let <- originalAsCharArray[i]
            TUnknownScalar<?, ?> letVar
                    = Jaiva.assertAndCastToken(colonizeLoopBody.getFirst(), TUnknownScalar.class);
            Jaiva.assertLineNumber(letVar, 41);
            Assertions.assertEquals("let", letVar.getName());
            // originalAsCharArray[i]
            TVarRef originalAsCharArrayRef2 =
                    Jaiva.assertAndCastToken(letVar.getValue(), TVarRef.class);
            Jaiva.assertLineNumber(originalAsCharArrayRef2, 41);
            Assertions.assertEquals("originalAsCharArray", originalAsCharArrayRef2.getVarName());
            Jaiva.assertReferenceProperties(
                    originalAsCharArrayRef2, false, false
            );
            Assertions.assertNotNull(originalAsCharArrayRef2.getIndex());
            // i ref in index
            TVarRef iRefAsIndex = Jaiva.assertAndCastToken(
                    originalAsCharArrayRef2.getIndex(),
                    TVarRef.class
            );
            Jaiva.assertLineNumber(iRefAsIndex, 41);
            Assertions.assertEquals("i", iRefAsIndex.getVarName());
            Jaiva.assertReferenceProperties(
                    iRefAsIndex, false, false
            );

            // out <- out + (i % 2 != 0 => c however let)
            TVarReassign outReassignment
                    = Jaiva.assertAndCastToken(colonizeLoopBody.getLast(), TVarReassign.class);
            Jaiva.assertLineNumber(outReassignment, 42);
            Assertions.assertEquals("out", outReassignment.getName());

            TExpression outExpr
                    = Jaiva.assertAndCastToken(outReassignment.getNewValue(), TExpression.class);
            Assertions.assertEquals("+", outExpr.getOp());
            Jaiva.assertLineNumber(outExpr, 42);
            // LHS = 'out'
            TVarRef outLhs =
                    Jaiva.assertAndCastToken(outExpr.getlHandSide(), TVarRef.class);
            Jaiva.assertLineNumber(outLhs, 42);
            Assertions.assertEquals("out", outLhs.getVarName());
            Jaiva.assertReferenceProperties(outLhs, false, false);
            // RHS = '(i % 2 != 0 => c however let)'
            TTernary ternaryRhs
                    = Jaiva.assertAndCastToken(outExpr.getrHandSide(), TTernary.class);
            Jaiva.assertLineNumber(ternaryRhs, 42);
            // (i % 2) != (0)
            TExpression ternaryExpr
                    =  Jaiva.assertAndCastToken(ternaryRhs.getCondition(), TExpression.class);
            Jaiva.assertLineNumber(ternaryExpr, 42);
            Assertions.assertEquals("!=", ternaryExpr.getOp());
            Assertions.assertEquals(0, ternaryExpr.getrHandSide());
            // i % 2
            TExpression ternaryInnerExpr
                    = Jaiva.assertAndCastToken(ternaryExpr.getlHandSide(), TExpression.class);
            Jaiva.assertLineNumber(ternaryInnerExpr, 42);
            Assertions.assertEquals("%", ternaryInnerExpr.getOp());
            Assertions.assertEquals(2, ternaryInnerExpr.getrHandSide());
            TVarRef iInner
                    = Jaiva.assertAndCastToken(ternaryInnerExpr.getlHandSide(), TVarRef.class);
            Jaiva.assertLineNumber(iInner, 42);
            Assertions.assertEquals("i", iInner.getVarName());
            Jaiva.assertReferenceProperties(iInner, false, false);

            // ternary true and false returns
            TVarRef ternTrueExpr
                    = Jaiva.assertAndCastToken(ternaryRhs.getTrueExpr(), TVarRef.class);
            Jaiva.assertLineNumber(ternTrueExpr, 42);
            Assertions.assertEquals("c", ternTrueExpr.getVarName());
            Jaiva.assertReferenceProperties(ternTrueExpr, false, false);
            TVarRef ternFalseExpr
                    =  Jaiva.assertAndCastToken(ternaryRhs.getFalseExpr(), TVarRef.class);
            Jaiva.assertLineNumber(ternFalseExpr, 42);
            Assertions.assertEquals("let", ternFalseExpr.getVarName());
            Jaiva.assertReferenceProperties(ternFalseExpr, false, false);
        }

        // khutla out
        {
            TFuncReturn funcReturn
                    = Jaiva.assertAndCastToken(funcBody.get(4), TFuncReturn.class);
            Jaiva.assertLineNumber(funcReturn, 44);
            TVarRef funcReturnValue
                    = Jaiva.assertAndCastToken(funcReturn.getValue(),  TVarRef.class);
            Jaiva.assertLineNumber(funcReturnValue, 44);
            Assertions.assertEquals("out", funcReturnValue.getVarName());
            Jaiva.assertReferenceProperties(funcReturnValue, false, false);
        }

    }

    @Test
    void resultVar() throws JaivaException {
        TUnknownScalar<?, ?> scalar = Jaiva.assertAndCastToken(tokens.get(3), TUnknownScalar.class);
        Jaiva.assertLineNumber(scalar, 49);

        // the apply call.
        TFuncCall a_applyCall = Jaiva.assertAndCastToken(scalar.getValue(), TFuncCall.class);
        Jaiva.assertLineNumber(a_applyCall, 49);

        Assertions.assertEquals(6, a_applyCall.getArgs().size());
        ArrayList<Object> args = a_applyCall.getArgs();

        // arg 1: reservedKeywords
        TVarRef reservedKeywordsVarRef = Jaiva.assertAndCastToken(args.getFirst(), TVarRef.class);
        Jaiva.assertLineNumber(reservedKeywordsVarRef, 49);
        Jaiva.assertReferenceProperties(reservedKeywordsVarRef, false, false);

        // arg 2:
        //     |> f~(arr) : a_filter(arr, f~(str) : str~ <= 4)!
        // this is where the pain starts.

        {
            // lambda definition
            TLambda lambda = Jaiva.assertAndCastToken(args.get(1), TLambda.class);

            TFuncCall a_filterFuncCall = Jaiva.assertLambdaDefinitionAndValue(
                    50,
                    lambda,
                    FunctionArg.from(50, null, "arr"),
                    false,
                    TFuncCall.class
            );
            Jaiva.assertLineNumber(a_filterFuncCall, 50);
            Jaiva.assertReferenceProperties(a_filterFuncCall, false, false);
            Assertions.assertEquals("a_filter", a_filterFuncCall.getFunctionName());
            Assertions.assertEquals(2, a_filterFuncCall.getArgs().size());

            // arg 1: arr
            TVarRef arrVarRef = Jaiva.assertAndCastToken(a_filterFuncCall.getArgs().getFirst(), TVarRef.class);
            Assertions.assertEquals("arr", arrVarRef.getVarName());
            Jaiva.assertLineNumber(arrVarRef, 50);
            Jaiva.assertReferenceProperties(arrVarRef, false, false);

            // arg 2:  f~(str) : str~ <= 4
            TLambda nestedLambda = Jaiva.assertAndCastToken(a_filterFuncCall.getArgs().get(1), TLambda.class);

            // str~ <= 4 expression
            TExpression expr = Jaiva.assertLambdaDefinitionAndValue(
                    50,
                    nestedLambda,
                    FunctionArg.from(50, null, "str"),
                    false,
                    TExpression.class
            );
            Jaiva.assertLineNumber(expr, 50);
            Assertions.assertEquals("<=", expr.getOp());
            Assertions.assertEquals(4, expr.getrHandSide());
            Assertions.assertEquals("str~ <= 4", expr.getStatement());

            // expr lHandSide = str~
            TVarRef strVarRef = Jaiva.assertAndCastToken(expr.getlHandSide(), TVarRef.class);
            Assertions.assertEquals("str", strVarRef.getVarName());
            Jaiva.assertLineNumber(strVarRef, 50);
            Jaiva.assertReferenceProperties(strVarRef, true, false);
        }
    }

    // TODO: the rest of the tests.
}
