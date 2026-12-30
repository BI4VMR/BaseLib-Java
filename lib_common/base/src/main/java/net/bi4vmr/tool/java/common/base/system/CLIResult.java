package net.bi4vmr.tool.java.common.base.system;

import net.bi4vmr.tool.java.common.base.io.BaseIOUtil;
import net.bi4vmr.tool.java.common.base.io.IOUtil;

import java.io.ByteArrayInputStream;
import java.nio.charset.Charset;
import java.util.List;

/**
 * 命令执行结果。
 * <p>
 * 输出内容永不为空值，如果命令执行出错或超时，调用方法应当抛出异常而不是返回本类实例。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
public class CLIResult {

    /**
     * 状态码。
     */
    private final int status;

    /**
     * 标准输出。
     */
    private final byte[] stdout;

    /**
     * 错误输出。
     */
    private final byte[] stderr;

    /**
     * 文本解析字符集。
     */
    private final Charset charset;


    /**
     * 构造方法。
     *
     * @param status  状态码。
     * @param stdout  标准输出数据。
     * @param stderr  错误输出数据。
     * @param charset 文本解析字符集。
     */
    public CLIResult(int status, byte[] stdout, byte[] stderr, Charset charset) {
        this.status = status;
        this.stdout = stdout != null ? stdout : new byte[0];
        this.stderr = stderr != null ? stderr : new byte[0];
        this.charset = charset;
    }


    /**
     * 获取状态码。
     *
     * @return 状态码。
     */
    public int getStatus() {
        return status;
    }

    /**
     * 判断命令是否执行成功。
     * <p>
     * 基于通用语义进行判断：状态码为 {@code 0} 时返回 {@code true}，否则返回 {@code false}。
     * <p>
     * 如果目标命令的状态码具有特殊含义，请勿使用该方法。
     *
     * @return 执行结果。
     */
    public boolean isSuccess() {
        return CLIUtil.isSuccess(status);
    }

    /**
     * 判断命令是否执行失败。
     * <p>
     * 基于通用语义进行判断：状态码为 {@code 0} 时返回 {@code false}，否则返回 {@code true}。
     * <p>
     * 如果目标命令的状态码具有特殊含义，请勿使用该方法。
     *
     * @return 执行结果。
     */
    public boolean isFailure() {
        return CLIUtil.isFailure(status);
    }

    /**
     * 获取字符集。
     *
     * @return 字符集。
     */
    public Charset getCharset() {
        return charset;
    }

    /**
     * 获取标准输出数据。
     *
     * @return 二进制数据。
     */
    public byte[] getOutputData() {
        return stdout;
    }

    /**
     * 获取标准输出文本。
     * <p>
     * 使用 {@link CLIConfig} 中指定的字符集转换文本，可能带有换行符。
     *
     * @return 文本。
     */
    public String getOutputText() {
        return new String(stdout, charset);
    }

    /**
     * 获取标准输出文本。
     * <p>
     * 使用指定的字符集转换文本，可能带有换行符。
     *
     * @param charset 字符集。
     * @return 文本。
     */
    public String getOutputText(Charset charset) {
        return new String(stdout, charset);
    }

    /**
     * 获取标准输出分行文本。
     * <p>
     * 使用 {@link CLIConfig} 中指定的字符集转换文本。
     *
     * @return 分行文本。
     */
    public List<String> getOutputLines() {
        return BaseIOUtil.readAsLines(new ByteArrayInputStream(stdout), IOUtil.BUFFER_SIZE_1MB, charset);
    }

    /**
     * 获取标准输出分行文本。
     * <p>
     * 使用指定的字符集转换文本。
     *
     * @param charset 字符集。
     * @return 分行文本。
     */
    public List<String> getOutputLines(Charset charset) {
        return BaseIOUtil.readAsLines(new ByteArrayInputStream(stdout), IOUtil.BUFFER_SIZE_1MB, charset);
    }

    /**
     * 获取错误输出数据。
     *
     * @return 二进制数据。
     */
    public byte[] getErrorData() {
        return stderr;
    }

    /**
     * 获取错误输出文本。
     * <p>
     * 使用 {@link CLIConfig} 中指定的字符集转换文本，可能带有换行符。
     *
     * @return 文本。
     */
    public String getErrorText() {
        return new String(stderr, charset);
    }

    /**
     * 获取错误输出文本。
     * <p>
     * 使用指定的字符集转换文本，可能带有换行符。
     *
     * @param charset 字符集。
     * @return 文本。
     */
    public String getErrorText(Charset charset) {
        return new String(stdout, charset);
    }

    /**
     * 获取错误输出分行文本。
     * <p>
     * 使用 {@link CLIConfig} 中指定的字符集转换文本。
     *
     * @return 分行文本。
     */
    public List<String> getErrorLines() {
        return BaseIOUtil.readAsLines(new ByteArrayInputStream(stderr), IOUtil.BUFFER_SIZE_1MB, charset);
    }

    /**
     * 获取错误输出分行文本。
     * <p>
     * 使用指定的字符集转换文本。
     *
     * @param charset 字符集。
     * @return 分行文本。
     */
    public List<String> getErrorLines(Charset charset) {
        return BaseIOUtil.readAsLines(new ByteArrayInputStream(stdout), IOUtil.BUFFER_SIZE_1MB, charset);
    }

    @Override
    public String toString() {
        return "CLIResult{" +
                "status=" + status +
                ", stdout=" + getOutputText() +
                ", stderr=" + getErrorText() +
                ", charset=" + charset +
                '}';
    }
}
