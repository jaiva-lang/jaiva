package com.jaiva.interpreter.symbol.fn.continuous;

import com.jaiva.errors.interp.FunctionParametersException;
import com.jaiva.errors.interp.WtfAreYouDoingException;
import com.jaiva.interpreter.Primitives;
import com.jaiva.interpreter.libBuilders.func.Argument;
import com.jaiva.interpreter.libBuilders.func.Arguments;
import com.jaiva.interpreter.libBuilders.func.FunctionBuilder;
import com.jaiva.interpreter.libBuilders.func.arg.AArgument;
import com.jaiva.interpreter.libs.cont.ContinuousConst;
import com.jaiva.interpreter.libs.file.bytes.FileBytes;
import com.jaiva.interpreter.runtime.IConfig;
import com.jaiva.interpreter.symbol.fn.BaseFunction;
import com.jaiva.interpreter.symbol.fn.CallProperties;
import com.jaiva.interpreter.symbol.fn.ImplementedFunction;
import com.jaiva.interpreter.symbol.fn.interfaces.BFMethodToConsumer;
import com.jaiva.interpreter.symbol.fn.interfaces.BFMethodToSupplier;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.io.Closeable;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;

/**
 * A ContinuousFunction is a specialisation of your ordinary {@link BaseFunction} with the sole purpose
 * of being a closure over resources. Either an {@link InputStream} or an {@link OutputStream} implementation.
 * <p>
 *     What it does is close over said {@link Closeable}, but doesn't itself do any IO. it instead acts as a dispatcher
 *     for smaller {@link CFClosures} (Continuous Function Closures) which have specific tasks. The user themselves uses the
 *     {@link ContinuousFunction} via passing a {@link CFuncInput} type to return the {@link CFClosures} they want to use.
 * </p>
 * <p>
 *     A continuous function either holds a subtype of a {@link InputStream} or a subtype of a {@link OutputStream} at once and
 *     hence only has the capabilities for that particular stream. (e.g, only output stream hel continuous functions are able to
 *     make {@link CFClosures.Close} have a semantic meaning.)
 * </p>
 * <p>
 *     The following {@link CFuncInput} maps to the corresponding closure
 *     <table>
 *         <tr>
 *             <td>Continuous Function Input</td> <td>{@link CFClosures} instance</td> <td> Description </td>
 *         </tr>
 *         <tr>
 *             <td>{@link CFuncInput#READ}</td> <td>{@link CFClosures.Input}</td>
 *             <td> Specifically wraps an input stream. Mutually exclusive with {@link CFuncInput#WRITE} </td>
 *         </tr>
 *         <tr>
 *             <td>{@link CFuncInput#WRITE}</td> <td>{@link CFClosures.Output}</td>
 *             <td> Specifically wraps an output stream. Mutually excluse with {@link CFuncInput#READ} </td>
 *         </tr>
 *         <tr>
 *             <td>{@link CFuncInput#FLUSH}</td> <td>{@link CFClosures.Flush}</td>
 *             <td> Provies any {@link ContinuousFunction} of an {@link OutputStream} to call {@link OutputStream#flush()} </td>
 *         </tr>
 *         <tr>
 *             <td>{@link CFuncInput#EOF}</td> <td>{@link CFClosures.EOF}</td>
 *             <td> Provies any {@link ContinuousFunction} of an {@link InputStream} to  signal the end of a file. Although
 *             the implementation si responsible for what exactly that means as not all input streams have some EOF marker.
 *             </td>
 *         </tr>
 *         <tr>
 *             <td>{@link CFuncInput#CLOSE}</td> <td>{@link CFClosures.Close}</td>
 *             <td> Provies any {@link ContinuousFunction} of any {@link Closeable} to be able to release it's resources by
 *             calling {@link Closeable#close()}
 *             </td>
 *         </tr>
 *         <tr>
 *             <td>{@link CFuncInput#DONE}</td> <td>{@link CFClosures.Closed}</td>
 *             <td> Provies any {@link ContinuousFunction} of an {@link InputStream} to  signal the closure of the resource. Although
 *             the implementation si responsible for what exactly that means as not all input streams have some EOF marker.
 *             </td>
 *         </tr>
 *     </table>
 * </p>
 * <p>
 *     Example Jaiva Usage with the {@link FileBytes} library.
 *     <pre>{@code
 *      tsea "jaiva/file/bytes" <- f_creader, R_BYTE!
 *      tsea "jaiva/continuous" <- C_READ, C_EOF, C_CLOSE!
 *
 *      maak conf <- f_creader("(RANDOM FILE)")! @ Returns a continious function
 *      maak read <- conf(C_READ)! @ Get the reader closure
 *      maak eof <- conf(C_EOF)! @ Get the EOF closure
 *
 *      maak collect <-|!
 *      maak lastVal!
 *      nikhil (eof()') -> @ If not EOF
 *          lastVal <- read(R_BYTE)! @ Read a single byte
 *          if (lastVal != idk) -> @ defensive.
 *              collect <- arrLit(collect:::, lastVal)!
 *          <~
 *      <~
 *
 *      conf(C_CLOSE)()! @ Close and release resources.
 *
 *      khuluma("The following bytes were found:")!
 *      khuluma(collect)!
 *     }</pre>
 * </p>
 * @see CFClosures
 * @see CFuncInput
 * @see BaseFunction
 * @see com.jaiva.interpreter.runtime.Resources
 * @see com.jaiva.interpreter.runtime.GlobalResources
 * @see InputStream
 * @see OutputStream
 * @see Closeable
 * @see ContinuousConst
 * @author Lehlogonolo Poole
 * @param <I> The type of the closeable.
 */
public final class ContinuousFunction<I extends Closeable, O extends Closeable>
        extends ImplementedFunction {


    public enum ContinuousFunctionType {INPUT, OUTPUT, BOTH}
    I inputCloseable;
    O outputCloseable;
    ContinuousFunctionType continuousFunctionType;

    CFClosures.Input inputStreamClosure;
    CFClosures.Output outputStreamClosure;
    CFClosures.Close closeClosure;
    CFClosures.Flush flushClosure;
    CFClosures.EOF eofClosure;
    CFClosures.Closed closedClosure;

    private ContinuousFunction(
            @NotNull IConfig<Object> config,
            I inputCloseable,
            O outputCloseable,
            ContinuousFunctionType continuousFunctionType,
            BFMethodToSupplier<?> readStreamSupplier,
            BFMethodToConsumer<ArrayList<Object>> writeStreamConsumer,
            CFClosures.EOF eofClosure,
            CFClosures.Closed closedClosure,
            String lib
    ) {
        super(
                // docs wont matter here, all the stuff here is purely to create
                // the TFunction token.
                FunctionBuilder.start()
                        .setLib(lib)
                        .name("continuousFunction")
                        .arguments(Arguments.getInstance().add(
                                new AArgument(
                                        "string",
                                        "The input string ",
                                        false,
                                        Argument.Type.STRING
                                )
                        ))
        );
        this.inputCloseable = inputCloseable;
        this.outputCloseable = outputCloseable;
        this.continuousFunctionType = continuousFunctionType;

        inputStreamClosure = new CFClosures.Input(readStreamSupplier, lib);
        outputStreamClosure = new CFClosures.Output(writeStreamConsumer, lib);
        closeClosure =
                continuousFunctionType != ContinuousFunctionType.BOTH ?
        new CFClosures.Close(
                config.getGlobalResources().ofCurrentThread().addResource(
                        continuousFunctionType == ContinuousFunctionType.INPUT ?
                                inputCloseable : outputCloseable
                ), lib
        ) : new CFClosures.Close(
                        config.getGlobalResources().ofCurrentThread().addResource(inputCloseable),
                        config.getGlobalResources().ofCurrentThread().addResource(outputCloseable),
                        lib
                );
        flushClosure = new CFClosures.Flush(outputCloseable, lib);
        this.eofClosure = eofClosure;
        this.closedClosure = closedClosure;
    }

    @NotNull
    @Contract("_, _, _, _ , _-> new")
    public static <T extends InputStream, R extends Closeable> ContinuousFunction<T, R> from(
            IConfig<Object> config, T inputStream,
            BFMethodToSupplier<?> inputStreamConsumer,
            CFClosures.EOF eofClosure,
            String lib
    ) {
        return new ContinuousFunction<T, R>(config, inputStream, null, ContinuousFunctionType.INPUT, inputStreamConsumer, null, eofClosure, new CFClosures.Closed(lib), lib);
    }

    @NotNull
    @Contract("_, _, _, _ -> new")
    public static <T extends OutputStream, R extends Closeable> ContinuousFunction<R, T> from(
            IConfig<Object> config, T outputStream,
            BFMethodToConsumer<ArrayList<Object>> outputStreamConsumer,
            String lib
    ) {
        return new ContinuousFunction<>(config, null, outputStream, ContinuousFunctionType.OUTPUT, null, outputStreamConsumer, new CFClosures.EOF(lib), new CFClosures.Closed(lib), lib);
    }

    @NotNull
    @Contract("_,_,_,_,_,_,_, _ -> new")
    public static <T extends InputStream, R extends OutputStream> ContinuousFunction<T, R> from(
            IConfig<Object> config, T inputStream, R outputStream,
            BFMethodToSupplier<?> inputStreamSupplier,
            BFMethodToConsumer<ArrayList<Object>> outputStreamConsumer,
            CFClosures.EOF eofClosure,
            CFClosures.Closed closedClosure,
            String lib
    ) {
        return new ContinuousFunction<>(
                config, inputStream, outputStream,
                ContinuousFunctionType.BOTH,
                inputStreamSupplier,
                outputStreamConsumer,
                eofClosure,
                closedClosure,
                lib
        );
    }


    @Override
    public Object call(@NotNull CallProperties callProperties) throws Exception {
        // do all the handling logic dispatch and new function creation shenangians
        checkParams(callProperties.toCheckParams());
        if (!callProperties.params().isEmpty()) {
            Object prot = Primitives.toPrimitive(callProperties.params().getFirst(), false, callProperties.config(), callProperties.scope());
            if (!(prot instanceof String protocol))
                throw new FunctionParametersException(
                        callProperties.scope(), this, "1", prot, String.class, callProperties.getLineNumber()
                );

            protocol = protocol.toLowerCase();
            if (!CFuncInput.isValid(protocol))
                throw new WtfAreYouDoingException(
                        callProperties.scope(), "A continuous function can only take string inputs of: " +
                        " \"read\", \"write\", \"flush\", \"done\" or \"close\"!", callProperties.getLineNumber()
                );

            // isValid allows this to pass.
            CFuncInput input = CFuncInput.fromChar(protocol.charAt(0));

            assert input != null; // it won't be null but java.
            return switch (input) {
                case READ -> inputStreamClosure;
                case WRITE -> outputStreamClosure;
                case CLOSE -> closeClosure;
                case FLUSH -> flushClosure;
                case EOF -> eofClosure;
                case DONE -> closedClosure;
            };
        }
        return callProperties.idk();
    }

    public I getInputCloseable() {
        return inputCloseable;
    }

    public O getOutputCloseable() {
        return outputCloseable;
    }

    public ContinuousFunctionType getContinuousFunctionType() {
        return continuousFunctionType;
    }

    public CFClosures.Input getInputStreamClosure() {
        return inputStreamClosure;
    }

    public CFClosures.Output getOutputStreamClosure() {
        return outputStreamClosure;
    }

    public CFClosures.Close getCloseClosure() {
        return closeClosure;
    }

    public CFClosures.Flush getFlushClosure() {
        return flushClosure;
    }

    public CFClosures.EOF getEofClosure() {
        return eofClosure;
    }

    public CFClosures.Closed getClosedClosure() {
        return closedClosure;
    }
}
