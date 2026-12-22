package net.bi4vmr.tool.java.common.base.system;

import net.bi4vmr.tool.java.common.base.file.FileUtil;
import net.bi4vmr.tool.java.common.base.general.TextUtil;
import net.bi4vmr.tool.java.common.base.io.BaseIOUtil;
import net.bi4vmr.tool.java.common.base.io.IOUtil;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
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
     * 本方法只能处理拆分后的命令数组，例如：{@code "ipconfig", "/all"}，对于完整的命令语句（例如：{@code "ipconfig /all"}），
     * 请使用 {@link #run(String, boolean)} 方法。
     *
     * @param command       命令数组。
     * @param redirectError 是否将错误输出重定向到标准输出。
     * @return 已启动的子进程。永不为空值，出错时将抛出异常。
     * @throws IOException 进程启动失败。例如：命令的可执行文件不存在。
     */
    public static Process run(String[] command, boolean redirectError) throws IOException {
        logger.debug("Run - Invoked. CMD:{}", Arrays.toString(command));
        return new ProcessBuilder(command)
                .redirectErrorStream(redirectError)
                .start();
    }

    /**
     * 执行命令。
     * <p>
     * 简化方法，将错误输出合并到标准输出，其他行为详见 {@link #run(String[], boolean)}。
     *
     * @param command 命令数组。
     * @return 已启动的子进程。永不为空值，出错时将抛出异常。
     * @throws IOException 进程启动失败。例如：命令的可执行文件不存在。
     */
    public static Process run(String... command) throws IOException {
        return run(command, true);
    }

    /**
     * 执行命令。
     * <p>
     * 本方法将对完整的命令语句（例如：{@code "ipconfig /all"}）进行拆分，再传递给 {@link ProcessBuilder} 执行。
     *
     * @param command       命令语句。
     * @param redirectError 是否将错误输出重定向到标准输出。
     * @return 已启动的子进程。永不为空值，出错时将抛出异常。
     * @throws IOException 进程启动失败。例如：命令的可执行文件不存在。
     */
    public static Process run(String command, boolean redirectError) throws IOException {
        return run(parseCommand(command), redirectError);
    }

    /**
     * 执行命令并返回进程实例。
     * <p>
     * 简化方法，将错误输出合并到标准输出，其他行为详见 {@link #run(String, boolean)}。
     *
     * @param command 命令语句。
     * @return 已启动的子进程。永不为空值，出错时将抛出异常。
     * @throws IOException 进程启动失败。例如：命令的可执行文件不存在。
     */
    public static Process run(String command) throws IOException {
        return run(command, true);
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
     * @return 状态码。特殊值 {@code -1} 表示目标进程未在预期时间内结束。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static int runForStatus(String[] command, long timeout, TimeUnit timeUnit)
            throws IOException, InterruptedException {
        logger.debug("RunForStatus - Invoked. Timeout:[{}] TimeUnit:[{}] CMD:{}", timeout, timeUnit, Arrays.toString(command));

        int status;
        Process process = new ProcessBuilder(command)
                // 将输入重定向到空文件，防止 `cat` 等命令后缺少参数导致无限等待。
                .redirectInput(FileUtil.getNullFile())
                // 不关心输出内容，但需要明确将它们丢弃，防止占用内存与死锁。
                .redirectOutput(FileUtil.getNullFile())
                .redirectError(FileUtil.getNullFile())
                .start();
        try {
            if (timeout <= 0 || timeUnit == null) {
                status = process.waitFor();
            } else {
                boolean success = process.waitFor(timeout, timeUnit);
                if (success) {
                    status = process.exitValue();
                } else {
                    status = -1;
                }
            }
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }

        return status;
    }

    /**
     * 执行命令并返回状态码。
     * <p>
     * 简化方法，先对完整的命令语句（例如： {@code "ipconfig /all"}）进行拆分，再传递给 {@link ProcessBuilder} 执行，其他行为详见
     * {@link #runForStatus(String[], long, TimeUnit)}。
     *
     * @param command  命令语句。
     * @param timeout  最大等待时长。{@code 0} 或负数表示无限期等待。
     * @param timeUnit 等待时长单位。空值表示无限期等待。
     * @return 状态码。特殊值 {@code -1} 表示目标进程未在预期时间内结束。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static int runForStatus(String command, long timeout, TimeUnit timeUnit)
            throws IOException, InterruptedException {
        return runForStatus(parseCommand(command), timeout, timeUnit);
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
        return runForStatus(command, -1, null);
    }

    /**
     * 执行命令并获取状态码。
     * <p>
     * 简化方法，先对完整的命令语句（例如：{@code "ipconfig /all"}）进行拆分，再传递给 {@link ProcessBuilder} 执行，其他行为详见
     * {@link #run(String, boolean)}。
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
     * @param command       命令数组。
     * @param redirectError 是否将错误输出重定向到标准输出。
     * @param charset       字符集名称。空值表示自动侦测。
     * @return 命令输出文本，按行分隔。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static List<String> runForLines(String[] command, boolean redirectError, String charset)
            throws IOException, InterruptedException {
        logger.debug("RunForLines - Invoked. RedirectError:[{}] Charset:[{}] CMD:{}", redirectError, charset, Arrays.toString(command));
        ProcessBuilder pb = new ProcessBuilder(command)
                // 将输入重定向到空文件，防止 `cat` 等命令后缺少参数导致无限等待。
                .redirectInput(FileUtil.getNullFile())
                .redirectErrorStream(redirectError);

        // 不关心错误输出内容时，需要明确将它们丢弃，防止占用内存与死锁。
        if (!redirectError) {
            pb.redirectError(FileUtil.getNullFile());
        }

        Process process = pb.start();

        try {
            // 阻塞直至所有输出内容都读取完毕
            List<String> result =
                    BaseIOUtil.readAsLinesUnsafe(process.getInputStream(), IOUtil.BUFFER_SIZE_DEFAULT, selectCharset(charset));
            // 输出流结束后，等待进程终止再返回内容。
            process.waitFor();
            return result;
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }

    /**
     * 执行命令并获取文本输出。
     * <p>
     * 阻塞调用线程，直到目标进程完成，返回以行分隔的输出文本。
     * <p>
     * 简化方法，先对完整的命令语句进行拆分与转义消解，再传递给 {@link ProcessBuilder} 执行，其他行为详见
     * {@link #runForLines(String[], boolean, String)}。
     *
     * @param command       命令语句。
     * @param redirectError 是否将错误输出重定向到标准输出。
     * @param charset       字符集名称。空值表示自动侦测。
     * @return 命令输出文本，按行分隔。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static List<String> runForLines(String command, boolean redirectError, String charset)
            throws IOException, InterruptedException {
        return runForLines(parseCommand(command), redirectError, charset);
    }

    /**
     * 执行命令并获取文本输出。
     * <p>
     * 阻塞调用线程，直到目标进程完成，将错误输出与标准输出合并，返回以行分隔的输出文本。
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
        return runForLines(parseCommand(command), true, null);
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
     * @param command       命令数组。
     * @param redirectError 是否将错误输出重定向到标准输出。
     * @param charset       字符集名称。空值表示自动侦测。
     * @return 命令输出文本。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static String runForText(String[] command, boolean redirectError, String charset)
            throws IOException, InterruptedException {
        List<String> lines = runForLines(command, redirectError, charset);
        return String.join("\n", lines);
    }

    /**
     * 执行命令并获取文本输出。
     * <p>
     * 阻塞调用线程，直到目标进程完成，将错误输出与标准输出合并，返回输出文本（可能带有换行符）。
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
        return runForText(command, true, null);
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
        List<String> lines = runForLines(command, redirectError, charset);
        return String.join("\n", lines);
    }

    /**
     * 执行命令并获取文本输出。
     * <p>
     * 阻塞调用线程，直到目标进程完成，将错误输出与标准输出合并，返回输出文本（可能带有换行符）。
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
        return runForText(command, true, null);
    }

    /**
     * 执行命令并获取结果。
     * <p>
     * 阻塞调用线程，直到目标进程完成，分别读取标准输出与错误输出，并将状态码、标准输出、错误输出包装为 {@link CLIResult} 返回。
     * <p>
     * 本方法只能处理拆分后的命令数组，例如：{@code "ipconfig", "/all"}，对于完整的命令语句（例如：{@code "ipconfig /all"}），
     * 请使用 {@link #runForResult(String, boolean, String)} 方法。
     * <p>
     * 解析输出文本时，字符集的优先级为：参数指定 > JVM 编码 > 默认值 (UTF-8)。
     *
     * @param command       命令数组。
     * @param redirectError 是否将错误输出重定向到标准输出。
     * @param charset       字符集名称。空值表示自动侦测。
     * @return 命令执行结果。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败或输出流读取失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static CLIResult runForResult(String[] command, boolean redirectError, String charset)
            throws IOException, InterruptedException {
        logger.debug("RunForResult - Invoked. Charset:[{}] CMD:{}", charset, Arrays.toString(command));
        Process process = new ProcessBuilder(command)
                // 将输入重定向到空文件，防止 `cat` 等命令后缺少参数导致无限等待。
                .redirectInput(FileUtil.getNullFile())
                .redirectErrorStream(redirectError)
                .start();

        Charset targetCharset = selectCharset(charset);

        // 在子线程读取错误输出
        AtomicReference<List<String>> stderrHolder = new AtomicReference<>();
        AtomicReference<IOException> errorException = new AtomicReference<>();
        Thread errorReadThread = new Thread(() -> {
            try {
                List<String> errorLines = BaseIOUtil.readAsLinesUnsafe(process.getErrorStream(), IOUtil.BUFFER_SIZE_DEFAULT, targetCharset);
                stderrHolder.set(errorLines);
            } catch (IOException e) {
                errorException.set(e);
            }
        }, "CLIUtil-ErrorRead");
        errorReadThread.setDaemon(true);

        try {
            errorReadThread.start();
            // 同步读取标准输出，并等待进程完成。
            List<String> outputLines = BaseIOUtil.readAsLinesUnsafe(process.getInputStream(), IOUtil.BUFFER_SIZE_DEFAULT, targetCharset);
            int status = process.waitFor();
            errorReadThread.join();

            if (errorException.get() != null) {
                throw errorException.get();
            }

            return new CLIResult(status, outputLines, stderrHolder.get());
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }

    /**
     * 执行命令并获取结果。
     * <p>
     * 简化方法，不重定向错误输出，自动侦测字符集，其他行为详见 {@link #runForResult(String[], boolean, String)}。
     *
     * @param command 命令数组。
     * @return 命令执行结果。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败或输出流读取失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static CLIResult runForResult(String... command)
            throws IOException, InterruptedException {
        return runForResult(command, false, null);
    }

    /**
     * 执行命令并获取结果。
     * <p>
     * 先对完整的命令语句（例如：{@code "ipconfig /all"}）进行拆分与转义消解，再传递给
     * {@link ProcessBuilder} 执行，其他行为详见 {@link #runForResult(String[], boolean, String)}。
     * <p>
     * 解析输出文本时，字符集的优先级为：参数指定 > JVM 编码 > 默认值 (UTF-8)。
     *
     * @param command       命令语句。
     * @param redirectError 是否将错误输出重定向到标准输出。
     * @param charset       字符集名称。空值表示自动侦测。
     * @return 命令执行结果。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败或输出流读取失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static CLIResult runForResult(String command, boolean redirectError, String charset)
            throws IOException, InterruptedException {
        return runForResult(parseCommand(command), redirectError, charset);
    }

    /**
     * 执行命令并获取结果。
     * <p>
     * 简化方法，不重定向错误输出，自动侦测字符集，其他行为详见 {@link #runForResult(String, boolean, String)}。
     *
     * @param command 命令语句。
     * @return 命令执行结果。永不为空值，出错时将抛出异常。
     * @throws IOException          进程启动失败或输出流读取失败。例如：命令的可执行文件不存在。
     * @throws InterruptedException 等待目标进程完成时收到中断信号。
     */
    public static CLIResult runForResult(String command)
            throws IOException, InterruptedException {
        return runForResult(parseCommand(command), false, null);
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
        String detectProgram = SystemUtil.isWindows() ? "where" : "which";
        String[] cmds = {detectProgram, name};

        // 检测命令应当快速返回，若阻塞时间过长则认为目标程序不存在。
        int status = CLIUtil.runForStatus(cmds, 3, TimeUnit.SECONDS);
        return CLIUtil.isSuccess(status);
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
     * 选择解析输入流时所用的字符集。
     * <p>
     * 优先使用用户指定的字符集，其次侦测操作系统声明的控制台字符集；若无法侦测则使用 {@link StandardCharsets#UTF_8}。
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
