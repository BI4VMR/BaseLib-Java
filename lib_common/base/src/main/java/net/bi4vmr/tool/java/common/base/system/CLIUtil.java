package net.bi4vmr.tool.java.common.base.system;

import net.bi4vmr.tool.java.common.base.file.FileUtil;
import net.bi4vmr.tool.java.common.base.general.TextUtil;
import net.bi4vmr.tool.java.common.base.io.BaseIOUtil;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 命令行工具。
 * <p>
 * 执行命令并获取输出消息或状态码。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
public class CLIUtil {

    /**
     * 日志工具。
     */
    private static final Logger logger = LoggerFactory.getLogger(CLIUtil.class);


    private CLIUtil() {
        // 静态工具类，无需实例化。
    }


    /**
     * 执行命令。
     * <p>
     * 创建子进程并执行命令，立刻返回 {@link Process} 实例，不会阻塞调用线程，调用者可根据需要读取或丢弃子进程的输出内容。
     * <p>
     * 本方法只能处理拆分后的命令数组，例如：{@code "ipconfig", "/all"}，对于完整的命令语句（例如：{@code "ipconfig /all"}），
     * 请使用 {@link #run(String, boolean)} 方法。
     *
     * @param command               命令数组。
     * @param redirectErrorToOutput 是否将错误输出重定向到标准输出。
     * @return 已启动的子进程。永不为空值，出错时将抛出异常。
     * @throws IOException 进程启动失败。例如：命令的可执行文件不存在。
     */
    public static Process run(String[] command, boolean redirectErrorToOutput) throws IOException {
        logger.debug("Run - Invoked. CMD:{}", Arrays.toString(command));
        return new ProcessBuilder(command)
                .redirectErrorStream(redirectErrorToOutput)
                .start();
    }

    /**
     * 执行命令。
     * <p>
     * 简化方法，不将错误输出重定向到标准输出，其他行为详见 {@link #run(String[], boolean)}。
     *
     * @param command 命令数组。
     * @return 已启动的子进程。永不为空值，出错时将抛出异常。
     * @throws IOException 进程启动失败。例如：命令的可执行文件不存在。
     */
    public static Process run(String... command) throws IOException {
        return run(command, false);
    }

    /**
     * 执行命令。
     * <p>
     * 简化方法，先对完整的命令语句（例如：{@code "ipconfig /all"}）进行拆分，再传递给 {@link ProcessBuilder} 执行。其他行为详见
     * {@link #run(String[], boolean)}。
     *
     * @param command               命令语句。
     * @param redirectErrorToOutput 是否将错误输出重定向到标准输出。
     * @return 已启动的子进程。永不为空值，出错时将抛出异常。
     * @throws IOException 进程启动失败。例如：命令的可执行文件不存在。
     */
    public static Process run(String command, boolean redirectErrorToOutput) throws IOException {
        return run(parseCommand(command), redirectErrorToOutput);
    }

    /**
     * 执行命令。
     * <p>
     * 简化方法，先对完整的命令语句（例如：{@code "ipconfig /all"}）进行拆分与转义消解，再传递给 {@link ProcessBuilder} 执行，不将
     * 错误输出重定向到标准输出，其他行为详见 {@link #run(String[], boolean)}。
     *
     * @param command 命令语句。
     * @return 已启动的子进程。永不为空值，出错时将抛出异常。
     * @throws IOException 进程启动失败。例如：命令的可执行文件不存在。
     */
    public static Process run(String command) throws IOException {
        return run(command, false);
    }

    /**
     * 执行命令并获取结果。
     * <p>
     * 阻塞调用线程，直到命令进程完成或到达超时时限，将状态码、标准输出与错误输出数据包装为 {@link CLIResult} 返回。
     * <p>
     * 本方法将暂存命令输出数据至内存，对于不关心的通道应配置为丢弃；对于数据量较大的场景，请自行分批处理，不得使用本方法。
     * <p>
     * 本方法只能处理拆分后的命令数组，例如：{@code "ipconfig", "/all"}，对于完整的命令语句（例如：{@code "ipconfig /all"}），
     * 请使用 {@link #runForResult(String, CLIConfig)} 方法。
     *
     * @param command 命令数组。
     * @param config  运行配置。空值表示使用默认配置（完整读取标准与错误输出数据，且无限时等待进程结束。）。
     * @return 命令执行结果。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws TimeoutException     已配置超时时间且命令执行超时。
     * @throws InterruptedException 等待命令进程完成时收到中断信号。
     */
    public static CLIResult runForResult(String[] command, CLIConfig config)
            throws IOException, TimeoutException, InterruptedException {
        logger.debug("RunForResult - Invoked. CMD:{}", Arrays.toString(command));

        // 如果未指定配置，则使用默认配置。
        if (config == null) {
            config = new CLIConfig();
        }

        /* 设置进程属性 */
        ProcessBuilder builder = new ProcessBuilder(command);

        // 重定向标准输入
        if (config.getRedirectInput() != null) {
            builder.redirectInput(config.getRedirectInput());
        }

        // 是否重定向错误输出至标准输出
        builder.redirectErrorStream(config.isRedirectErrorToOutput());

        // 重定向标准输出
        boolean readOutput;
        if (config.isDropOutput()) {
            builder.redirectOutput(FileUtil.getNullFile());
            readOutput = false;
        } else if (config.getRedirectOutput() != null) {
            builder.redirectOutput(config.getRedirectOutput());
            readOutput = false;
        } else {
            readOutput = true;
        }

        // 重定向错误输出
        boolean readError;
        if (config.isRedirectErrorToOutput()) {
            readError = false;
        } else if (config.isDropError()) {
            builder.redirectError(FileUtil.getNullFile());
            readError = false;
        } else if (config.getRedirectError() != null) {
            builder.redirectError(config.getRedirectError());
            readError = false;
        } else {
            readError = true;
        }

        /* 启动进程并读取输出流 */
        AtomicReference<byte[]> stdoutHolder = new AtomicReference<>(new byte[0]);
        AtomicReference<byte[]> stderrHolder = new AtomicReference<>(new byte[0]);

        Process process = builder.start();

        Thread outputReadThread = null;
        if (readOutput) {
            outputReadThread = new Thread(() -> {
                byte[] outputBytes = BaseIOUtil.readAsBytes(process.getInputStream());
                if (outputBytes != null) {
                    stdoutHolder.set(outputBytes);
                }
            }, "CLIUtil-OutputRead");
            outputReadThread.setDaemon(true);
        }

        Thread errorReadThread = null;
        if (readError) {
            errorReadThread = new Thread(() -> {
                byte[] errorBytes = BaseIOUtil.readAsBytes(process.getErrorStream());
                if (errorBytes != null) {
                    stderrHolder.set(errorBytes);
                }
            }, "CLIUtil-ErrorRead");
            errorReadThread.setDaemon(true);
        }

        int status;
        boolean hasTimeout = false;
        try {
            // 启动输出读取线程
            if (outputReadThread != null) {
                outputReadThread.start();
            }
            if (errorReadThread != null) {
                errorReadThread.start();
            }

            // 等待进程完成
            long timeout = config.getTimeout();
            TimeUnit timeUnit = config.getTimeUnit();
            if (timeout <= 0 || timeUnit == null) {
                // 未指定超时时间，无限等待。
                status = process.waitFor();
            } else {
                // 限时等待。
                boolean success = process.waitFor(timeout, timeUnit);
                if (success) {
                    status = process.exitValue();
                } else {
                    // 该值无实际意义，不会和真实的状态码产生歧义，因为 `hasTimeout` 置位后将优先抛出异常。
                    status = -1;
                    hasTimeout = true;
                }
            }
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }

        // 等待输出读取线程完成
        if (outputReadThread != null) {
            process.getInputStream().close();
            outputReadThread.join();
        }
        if (errorReadThread != null) {
            process.getErrorStream().close();
            errorReadThread.join();
        }

        // 检查是否超时
        if (hasTimeout) {
            throw new TimeoutException("Wait for process finish timeout!");
        }

        Charset charset = selectCharset(config.getCharset());
        return new CLIResult(status, stdoutHolder.get(), stderrHolder.get(), charset);
    }

    /**
     * 执行命令并获取结果。
     * <p>
     * 简化方法，使用默认配置（完整读取标准与错误输出数据，且无限时等待进程结束。），其他行为详见 {@link #runForResult(String[], CLIConfig)}。
     *
     * @param command 命令数组。
     * @return 命令执行结果。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static CLIResult runForResult(String... command)
            throws IOException, InterruptedException {
        return runForResultNoTimeout(command, new CLIConfig());
    }

    /**
     * 执行命令并获取结果。
     * <p>
     * 简化方法，先对完整的命令语句（例如：{@code "ipconfig /all"}）进行拆分与转义消解，再传递给 {@link ProcessBuilder} 执行，其他
     * 行为详见 {@link #runForResult(String[], CLIConfig)}。
     *
     * @param command 命令语句。
     * @param config  运行配置。空值表示使用默认配置（完整读取标准与错误输出数据，且无限时等待进程结束。）。
     * @return 命令执行结果。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws TimeoutException     已配置超时时间且命令执行超时。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static CLIResult runForResult(String command, CLIConfig config)
            throws IOException, TimeoutException, InterruptedException {
        return runForResult(parseCommand(command), config);
    }

    /**
     * 执行命令并获取结果。
     * <p>
     * 简化方法，先对完整的命令语句（例如：{@code "ipconfig /all"}）进行拆分与转义消解，再传递给 {@link ProcessBuilder} 执行，不将
     * 错误输出重定向到标准输出，其他行为详见 {@link #runForResult(String[], CLIConfig)}。
     *
     * @param command 命令语句。
     * @return 命令执行结果。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static CLIResult runForResult(String command)
            throws IOException, InterruptedException {
        return runForResultNoTimeout(parseCommand(command), new CLIConfig());
    }

    /**
     * 执行命令并获取状态码。
     * <p>
     * 阻塞调用线程，在指定时间内等待目标进程完成，返回状态码。
     * <p>
     * 本方法只能处理拆分后的命令数组，例如：{@code "ipconfig", "/all"}，对于完整的命令语句（例如：{@code "ipconfig /all"}），
     * 请使用 {@link #runForStatus(String, long, TimeUnit)} 方法。
     *
     * @param command  命令数组。
     * @param timeout  最大等待时长。{@code 0} 或负数表示无限期等待。
     * @param timeUnit 等待时长单位。空值表示无限期等待。
     * @return 状态码。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws TimeoutException     已配置超时时间且命令执行超时。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static int runForStatus(String[] command, long timeout, TimeUnit timeUnit)
            throws IOException, TimeoutException, InterruptedException {
        CLIConfig config = new CLIConfig.Builder()
                .setDropOutput(true)
                .setDropError(true)
                .setTimeout(timeout, timeUnit)
                .build();
        return runForResult(command, config).getStatus();
    }

    /**
     * 执行命令并获取状态码。
     * <p>
     * 阻塞调用线程，直到目标进程完成，返回状态码。
     * <p>
     * 本方法只能处理拆分后的命令数组，例如：{@code "ipconfig", "/all"}，对于完整的命令语句（例如：{@code "ipconfig /all"}），
     * 请使用 {@link #runForStatus(String)} 方法。
     *
     * @param command 命令数组。
     * @return 状态码。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static int runForStatus(String... command)
            throws IOException, InterruptedException {
        CLIConfig config = new CLIConfig.Builder()
                .setDropOutput(true)
                .setDropError(true)
                .build();
        return runForResultNoTimeout(command, config).getStatus();
    }

    /**
     * 执行命令并返回状态码。
     * <p>
     * 简化方法，先对完整的命令语句（例如： {@code "ipconfig /all"}）进行拆分与转义消解，再传递给 {@link ProcessBuilder} 执行，其他
     * 行为详见 {@link #runForStatus(String[], long, TimeUnit)}。
     *
     * @param command  命令语句。
     * @param timeout  最大等待时长。{@code 0} 或负数表示无限期等待。
     * @param timeUnit 等待时长单位。空值表示无限期等待。
     * @return 状态码。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws TimeoutException     已配置超时时间且命令执行超时。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static int runForStatus(String command, long timeout, TimeUnit timeUnit)
            throws IOException, TimeoutException, InterruptedException {
        return runForStatus(parseCommand(command), timeout, timeUnit);
    }

    /**
     * 执行命令并获取状态码。
     * <p>
     * 简化方法，先对完整的命令语句（例如：{@code "ipconfig /all"}）进行拆分，再传递给 {@link ProcessBuilder} 执行，其他行为详见
     * {@link #runForStatus(String[], long, TimeUnit)}。
     *
     * @param command 命令语句。
     * @return 状态码。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static int runForStatus(String command)
            throws IOException, InterruptedException {
        return runForStatus(parseCommand(command));
    }

    /**
     * 判断命令是否执行成功。
     * <p>
     * 基于通用语义进行判断：状态码为 {@code 0} 时返回 {@code true}，否则返回 {@code false}。
     * <p>
     * 如果目标命令的状态码具有特殊含义，请勿使用该方法。
     *
     * @param status 状态码。
     * @return 执行结果。
     */
    public static boolean isSuccess(int status) {
        return status == 0;
    }

    /**
     * 判断命令是否执行失败。
     * <p>
     * 基于通用语义进行判断：状态码为 {@code 0} 时返回 {@code false}，否则返回 {@code true}。
     * <p>
     * 如果目标命令的状态码具有特殊含义，请勿使用该方法。
     *
     * @param status 状态码。
     * @return 执行结果。
     */
    public static boolean isFailure(int status) {
        return status != 0;
    }

    /**
     * 执行命令并获取文本输出。
     * <p>
     * 阻塞调用线程，直到目标进程完成，返回以行分隔的输出文本。
     * <p>
     * 本方法只能处理拆分后的命令数组，例如：{@code "ipconfig", "/all"}，对于完整的命令语句（例如：{@code "ipconfig /all"}），
     * 请使用 {@link #runForLines(String, boolean, String)} 方法。
     * <p>
     * 解析输出文本时，字符集的优先级为：参数指定 > JVM 编码 > 默认值 (UTF-8)。
     *
     * @param command               命令数组。
     * @param redirectErrorToOutput 是否将错误输出重定向到标准输出。
     * @param charset               字符集名称。空值表示自动侦测。
     * @return 命令输出文本，按行分隔。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static List<String> runForLines(String[] command, boolean redirectErrorToOutput, String charset)
            throws IOException, InterruptedException {
        CLIConfig config = new CLIConfig.Builder()
                .setRedirectErrorToOutput(redirectErrorToOutput)
                .setDropError(!redirectErrorToOutput)
                .setCharset(charset)
                .build();
        return runForResultNoTimeout(command, config).getOutputLines();
    }

    /**
     * 执行命令并获取文本输出。
     * <p>
     * 阻塞调用线程，直到目标进程完成，返回以行分隔的输出文本。
     * <p>
     * 简化方法，先对完整的命令语句进行拆分与转义消解，再传递给 {@link ProcessBuilder} 执行，其他行为详见
     * {@link #runForLines(String[], boolean, String)}。
     *
     * @param command               命令语句。
     * @param redirectErrorToOutput 是否将错误输出重定向到标准输出。
     * @param charset               字符集名称。空值表示自动侦测。
     * @return 命令输出文本，按行分隔。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static List<String> runForLines(String command, boolean redirectErrorToOutput, String charset)
            throws IOException, InterruptedException {
        return runForLines(parseCommand(command), redirectErrorToOutput, charset);
    }

    /**
     * 执行命令并获取文本输出。
     * <p>
     * 阻塞调用线程，直到目标进程完成，返回以行分隔的标准输出文本，丢弃错误输出。
     * <p>
     * 简化方法，先对完整的命令语句进行拆分与转义消解，再传递给 {@link ProcessBuilder} 执行，自动侦测字符集，其他行为详见
     * {@link #runForLines(String[], boolean, String)}。
     *
     * @param command 命令语句。
     * @return 命令输出文本，按行分隔。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static List<String> runForLines(String command)
            throws IOException, InterruptedException {
        return runForLines(parseCommand(command), false, null);
    }

    /**
     * 执行命令并获取文本输出。
     * <p>
     * 阻塞调用线程，直到目标进程完成，返回输出文本（可能带有换行符）。
     * <p>
     * 本方法只能处理拆分后的命令数组，例如：{@code "ipconfig", "/all"}，对于完整的命令语句（例如：{@code "ipconfig /all"}），
     * 请使用 {@link #runForText(String, boolean, String)} 方法。
     * <p>
     * 解析输出文本时，字符集的优先级为：参数指定 > JVM 编码 > 默认值 (UTF-8)。
     *
     * @param command               命令数组。
     * @param redirectErrorToOutput 是否将错误输出重定向到标准输出。
     * @param charset               字符集名称。空值表示自动侦测。
     * @return 命令输出文本。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static String runForText(String[] command, boolean redirectErrorToOutput, String charset)
            throws IOException, InterruptedException {
        CLIConfig config = new CLIConfig.Builder()
                .setRedirectErrorToOutput(redirectErrorToOutput)
                .setDropError(!redirectErrorToOutput)
                .setCharset(charset)
                .build();
        return runForResultNoTimeout(command, config).getOutputText();
    }

    /**
     * 执行命令并获取文本输出。
     * <p>
     * 阻塞调用线程，直到目标进程完成，丢弃错误输出，返回标准输出文本（可能带有换行符）。
     * <p>
     * 本方法只能处理拆分后的命令数组，例如：{@code "ipconfig", "/all"}，对于完整的命令语句（例如：{@code "ipconfig /all"}），
     * 请使用 {@link #runForText(String)} 方法。
     *
     * @param command 命令数组。
     * @return 命令输出文本。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static String runForText(String... command)
            throws IOException, InterruptedException {
        return runForText(command, false, null);
    }

    /**
     * 执行命令并获取文本输出。
     * <p>
     * 阻塞调用线程，直到目标进程完成，返回输出文本（可能带有换行符）。
     * <p>
     * 简化方法，先对完整的命令语句进行拆分与转义消解，再传递给 {@link ProcessBuilder} 执行，其他行为详见
     * {@link #runForText(String[], boolean, String)}。
     *
     * @param command       命令语句。
     * @param redirectError 是否将错误输出重定向到标准输出。
     * @param charset       字符集名称。空值表示自动侦测。
     * @return 命令输出文本。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static String runForText(String command, boolean redirectError, String charset)
            throws IOException, InterruptedException {
        return runForText(parseCommand(command), redirectError, charset);
    }

    /**
     * 执行命令并获取文本输出。
     * <p>
     * 阻塞调用线程，直到目标进程完成，丢弃错误输出，返回标准输出文本（可能带有换行符）。
     * <p>
     * 简化方法，先对完整的命令语句进行拆分与转义消解，再传递给 {@link ProcessBuilder} 执行，自动侦测字符集，其他行为详见
     * {@link #runForText(String, boolean, String)}。
     *
     * @param command 命令语句。
     * @return 命令输出文本。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static String runForText(String command)
            throws IOException, InterruptedException {
        return runForText(command, false, null);
    }

    /**
     * 将完整的命令语句拆分为数组。
     * <p>
     * {@link ProcessBuilder} 只接受已拆分的命令数组，对于自动化测试等需要读取整行命令的场景，需要先通过本方法拆分。
     * <p>
     * 本方法能够识别引号与常见的 Unix 转义符号并将它们消解，例如：{@code test -f "/data/test\ file"} 将被解析为
     * {@code ["test", "-f", "/data/test file"]}。
     *
     * @param command 命令语句。
     * @return 命令数组。
     */
    public static String[] parseCommand(String command) {
        // 前置校验：输入无效时返回空命令。
        if (TextUtil.isBlank(command)) {
            return new String[]{""};
        }

        List<String> result = new ArrayList<>();
        StringBuilder stash = new StringBuilder();
        // 当前所处的引号类型，特殊值 `0` 表示不在引号内部。
        char quote = 0;
        // 当前引号之间的内容是否为空。
        boolean emptyQuote = false;

        // 遍历字符，拆分命令语句。
        for (int i = 0; i < command.length(); i++) {
            char c = command.charAt(i);

            // 清除双引号内外的转义符号；单引号内的转义字符不作特殊处理。
            int nextIndex = i + 1;
            if ((c == '\\') && (quote != '\'') && nextIndex < command.length()) {
                char next = command.charAt(nextIndex);
                if (next == '"' || next == '\'' ||
                        next == '\\' || next == '$' || next == '?' ||
                        Character.isWhitespace(next)) {
                    stash.append(next);
                    // 后一位字符已被录入，此处进度额外推进一位。
                    i++;
                    continue;
                }
            }

            // 如果当前字符是引号，则进入或退出引号累计模式，并跳过后续操作，将引号之间的内容视为一个整体。
            boolean noQuote = (quote == 0);
            if ((c == '"' || c == '\'') && (noQuote || quote == c)) {
                // 记录 "" 或 '' 这类空参数。
                if (!noQuote && stash.length() == 0) {
                    emptyQuote = true;
                }

                quote = noQuote ? c : 0;
                continue;
            }

            // 如果当前字符是空格且不在引号内，则将暂存区记录的字符视作一个语句块并放入结果列表。
            if (Character.isWhitespace(c) && noQuote) {
                /*
                 * 若单词之间存在多个空格，此处需要跳过，防止产生多个内容为空的数组元素。
                 *
                 * 如果当前暂存区为空但已识别为空引号，则需要添加一个空参数，防止某些软件中参数移位导致出错。
                 */
                if (stash.length() == 0 && !emptyQuote) {
                    continue;
                }

                result.add(stash.toString());
                stash.setLength(0);
                emptyQuote = false;
            } else {
                // 如果当前字符是普通字符，则放入暂存区。
                stash.append(c);
            }
        }

        // 循环结束后标志位应当归零，否则说明存在未闭合的引号，返回空命令。
        if (quote != 0) {
            logger.error("ParseCommand - Unclosed quote in command [{}]!", command);
            return new String[]{""};
        }

        // 上述循环只处理到最后一个空格之前的字符，此处需要将剩余字符放入结果列表。
        if (stash.length() > 0 || emptyQuote) {
            result.add(stash.toString());
        }

        return result.toArray(new String[0]);
    }

    /**
     * 判断当前环境是否存在可执行程序。
     *
     * @param name 程序名称。
     * @return `true` 表示程序存在；`false` 表示程序不存在。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static boolean hasExecutable(String name)
            throws IOException, InterruptedException {
        if (TextUtil.isBlank(name)) return false;

        String detectProgram = SystemUtil.isWindows() ? "where" : "which";
        String[] cmds = {detectProgram, name};

        // 检测命令应当快速返回，若阻塞时间过长则认为目标程序不存在。
        try {
            int status = CLIUtil.runForStatus(cmds, 2, TimeUnit.SECONDS);
            return CLIUtil.isSuccess(status);
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * 终止进程。
     * <p>
     * 首先向进程发送终止信号，阻塞当前线程并等待最多 {@code timeout} 时间，如果该时长内目标进程仍未终止，则强制杀死进程。
     * <p>
     * 如果等待期间收到中断信号，则立刻强制杀死进程。
     *
     * @param process  目标进程。
     * @param timeout  最大等待时长。
     * @param timeUnit 等待时长单位。
     */
    public static void stopProcess(Process process, long timeout, TimeUnit timeUnit) {
        if (process == null) {
            logger.debug("StopProcess - Process is NULL, ignore.");
            return;
        }

        if (!process.isAlive()) {
            logger.debug("StopProcess - Process is inactive, ignore.");
            return;
        }

        try {
            // 首先尝试正常终止进程
            process.destroy();

            // 等待至参数指定的时长
            boolean exited = process.waitFor(timeout, timeUnit);

            // 常规终止信号未响应时，发送强制终止信号。
            if (!exited) {
                logger.warn("StopProcess - Failed to stop process, kill it!");
                process.destroyForcibly();
            }
        } catch (InterruptedException e) {
            logger.warn("StopProcess - Thread interrupted while waiting for process destroy!");
            // 收到中断信号，立刻强制杀死进程。
            process.destroyForcibly();
            // 恢复中断状态，确保外部观察者看到的线程状态与实际一致。
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 终止进程。
     * <p>
     * 简化方法，若目标进程 3 秒内未正常终止，则强制终止，其他行为详见 {@link #stopProcess(Process, long, TimeUnit)}。
     *
     * @param process 目标进程。
     */
    public static void stopProcess(Process process) {
        stopProcess(process, 3, TimeUnit.SECONDS);
    }


    /**
     * 执行命令并忽略超时异常。
     * <p>
     * 用于屏蔽超时异常，仅应在明确不限时等待的方法中使用。
     *
     * @param command 命令数组。
     * @param config  配置实例。
     * @return 命令执行结果。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    private static CLIResult runForResultNoTimeout(String[] command, CLIConfig config)
            throws IOException, InterruptedException {
        try {
            return runForResult(command, config);
        } catch (TimeoutException e) {
            throw new IllegalStateException("Unexpected timeout exception!", e);
        }
    }

    /**
     * 选择解析命令输出时所用的字符集。
     * <p>
     * 优先使用用户指定的字符集，其次侦测操作系统与 JVM 声明的控制台字符集；若无法侦测则使用 {@link StandardCharsets#UTF_8}。
     *
     * @param userset 用户指定的字符集，空值表示未指定。
     * @return 最终使用的字符集。
     */
    private static Charset selectCharset(String userset) {
        Charset charset = StandardCharsets.UTF_8;

        try {
            if (TextUtil.isNotBlank(userset)) {
                /* 存在用户输入，则尝试解析该字符集并进行使用。 */
                charset = Charset.forName(userset);
            } else {
                /* 不存在用户输入，尝试解析系统声明的控制台字符集。 */
                // Java 17 引入的平台编码属性
                String nativeEncoding = System.getProperty("native.encoding");
                if (TextUtil.isNotBlank(nativeEncoding)) {
                    charset = Charset.forName(nativeEncoding);
                } else {
                    // 如果当前环境低于 Java 17，则使用 SUN 提供的隐藏属性。
                    String internalEncoding = System.getProperty("sun.jnu.encoding");
                    charset = Charset.forName(internalEncoding);
                }
            }
        } catch (Exception e) {
            // 解析失败，保持默认值。
            logger.error("SelectCharset - Invalid charset [{}], fallback to [UTF-8]!", userset);
        }

        return charset;
    }
}
