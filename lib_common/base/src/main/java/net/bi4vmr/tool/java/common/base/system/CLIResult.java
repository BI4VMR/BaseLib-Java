package net.bi4vmr.tool.java.common.base.system;

import java.util.List;
import java.util.Objects;

/**
 * 命令行执行结果。
 * <p>
 * 输出内容永不为空值，如果读取失败或命令执行中断，调用方法应当抛出异常而不是返回本类实例。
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
     * 标准输出文本。
     * <p>
     * 按行分隔。
     */
    private final List<String> stdout;

    /**
     * 错误输出文本。
     * <p>
     * 按行分隔。
     */
    private final List<String> stderr;


    /**
     * 构造方法。
     *
     * @param status 状态码。
     * @param stdout 标准输出。
     * @param stderr 错误输出。
     */
    public CLIResult(int status, List<String> stdout, List<String> stderr) {
        this.status = status;
        this.stdout = stdout;
        this.stderr = stderr;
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
     * 获取标准输出文本。
     *
     * @return 分行文本。
     */
    public List<String> getOutputLines() {
        return stdout;
    }

    /**
     * 获取标准输出文本。
     *
     * @return 文本，可能带有换行符。
     */
    public String getOutputText() {
        return String.join("\n", stdout);
    }

    /**
     * 获取错误输出文本。
     *
     * @return 分行文本。
     */
    public List<String> getErrorLines() {
        return stderr;
    }

    /**
     * 获取错误输出文本。
     *
     * @return 文本，可能带有换行符。
     */
    public String getErrorText() {
        return String.join("\n", stderr);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof CLIResult)) {
            return false;
        }

        CLIResult that = (CLIResult) o;
        return status == that.status &&
                Objects.equals(stdout, that.stdout) &&
                Objects.equals(stderr, that.stderr);
    }

    @Override
    public int hashCode() {
        return Objects.hash(status, stdout, stderr);
    }

    @Override
    public String toString() {
        return "CLIResult{" +
                "status=" + status +
                ", stdout=" + stdout +
                ", stderr=" + stderr +
                '}';
    }
}
