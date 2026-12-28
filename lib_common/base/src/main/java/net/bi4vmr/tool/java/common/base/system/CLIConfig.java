package net.bi4vmr.tool.java.common.base.system;

import net.bi4vmr.tool.java.common.base.file.FileUtil;

import java.io.File;
import java.util.concurrent.TimeUnit;

/**
 * 命令执行配置。
 * <p>
 * 设置外部命令调用的相关配置。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
public class CLIConfig {

    /**
     * 标准输入重定向。
     * <p>
     * 默认值为空，表示不配置重定向。
     * <p>
     * 本工具旨在执行命令并返回结果，通常不用于交互式 Shell 场景，因此默认将输入重定向到虚空文件，确保 `cat` 等命令立刻退出，防止缺少后续参
     * 数时导致无限等待。
     */
    private File redirectInput = FileUtil.getNullFile();

    /**
     * 标准输出重定向。
     * <p>
     * 默认值为空，表示不配置重定向。
     * <p>
     * 当 {@code dropOutput} 为 {@code true} 时，该属性将被强制改写为虚空文件节点。
     */
    private File redirectOutput = null;

    /**
     * 是否丢弃标准输出内容。
     * <p>
     * 默认不丢弃。
     */
    private boolean dropOutput = false;

    /**
     * 错误输出重定向。
     * <p>
     * 默认值为空，表示不配置重定向。
     * <p>
     * 当 {@code dropError} 为 {@code true} 时，该属性将被强制改写为虚空文件节点。
     */
    private File redirectError = null;

    /**
     * 是否丢弃错误输出内容。
     * <p>
     * 默认不丢弃。
     */
    private boolean dropError = false;

    /**
     * 是否将错误输出重定向到标准输出。
     * <p>
     * 默认不重定向。
     */
    private boolean redirectErrorToOutput = false;

    /**
     * 字符集名称。
     * <p>
     * 将输出数据解析为文本时所采用的字符集，空值表示根据当前操作系统环境自动选择。
     */
    private String charset = null;

    /**
     * 最大等待时长。
     * <p>
     * {@code 0} 或负数表示无限期等待。
     */
    private long timeout = -1;

    /**
     * 等待时长单位。
     * <p>
     * 空值表示无限期等待。
     */
    private TimeUnit timeUnit = null;


    /**
     * 构造方法。
     * <p>
     * 构造具有默认值的配置实例，后续可调用其他方法修改配置项。
     */
    public CLIConfig() {
    }


    /**
     * 获取标准输入重定向。
     *
     * @return 目标文件，空值表示不配置重定向。
     */
    public File getRedirectInput() {
        return redirectInput;
    }

    /**
     * 设置标准输入重定向。
     *
     * @param file 目标文件，空值表示不配置重定向。
     * @return 配置实例，可以链式调用继续增加其他配置。
     */
    public CLIConfig setRedirectInput(File file) {
        this.redirectInput = file;
        return this;
    }

    /**
     * 获取标准输出重定向。
     *
     * @return 目标文件，空值表示不配置重定向。
     */
    public File getRedirectOutput() {
        return redirectOutput;
    }

    /**
     * 设置标准输出重定向。
     *
     * @param file 目标文件，空值表示不配置重定向。
     * @return 配置实例，可以链式调用继续增加其他配置。
     */
    public CLIConfig setRedirectOutput(File file) {
        this.redirectOutput = file;
        return this;
    }

    /**
     * 是否丢弃标准输出内容。
     *
     * @return {@code true} 表示丢弃；{@code false} 表示不丢弃。
     */
    public boolean isDropOutput() {
        return dropOutput;
    }

    /**
     * 设置是否丢弃标准输出内容。
     *
     * @param drop 是否丢弃。
     * @return 配置实例，可以链式调用继续增加其他配置。
     */
    public CLIConfig setDropOutput(boolean drop) {
        this.dropOutput = drop;
        return this;
    }

    /**
     * 获取标准错误输出重定向。
     *
     * @return 目标文件，空值表示不配置重定向。
     */
    public File getRedirectError() {
        return redirectError;
    }

    /**
     * 设置标准错误输出重定向。
     *
     * @param file 目标文件，空值表示不配置重定向。
     * @return 配置实例，可以链式调用继续增加其他配置。
     */
    public CLIConfig setRedirectError(File file) {
        this.redirectError = file;
        return this;
    }

    /**
     * 是否丢弃标准错误输出内容。
     *
     * @return {@code true} 表示丢弃；{@code false} 表示不丢弃。
     */
    public boolean isDropError() {
        return dropError;
    }

    /**
     * 设置是否丢弃标准错误输出内容。
     *
     * @param drop 是否丢弃。
     * @return 配置实例，可以链式调用继续增加其他配置。
     */
    public CLIConfig setDropError(boolean drop) {
        this.dropError = drop;
        return this;
    }

    /**
     * 是否将错误输出重定向到标准输出。
     *
     * @return {@code true} 表示重定向；{@code false} 表示不重定向。
     */
    public boolean isRedirectErrorToOutput() {
        return redirectErrorToOutput;
    }

    /**
     * 设置是否将错误输出重定向到标准输出。
     *
     * @param redirect 是否重定向。
     * @return 配置实例，可以链式调用继续增加其他配置。
     */
    public CLIConfig setRedirectErrorToOutput(boolean redirect) {
        this.redirectErrorToOutput = redirect;
        return this;
    }

    /**
     * 获取字符集名称。
     *
     * @return 字符集名称。
     */
    public String getCharset() {
        return charset;
    }

    /**
     * 设置字符集名称。
     *
     * @param charset 字符集名称，空值表示自动侦测。
     * @return 配置实例，可以链式调用继续增加其他配置。
     */
    public CLIConfig setCharset(String charset) {
        this.charset = charset;
        return this;
    }

    /**
     * 获取最大等待时长。
     *
     * @return 最大等待时长。{@code 0} 或负数表示无限期等待。
     */
    public long getTimeout() {
        return timeout;
    }

    /**
     * 获取等待时长单位。
     *
     * @return 等待时长单位。空值表示无限期等待。
     */
    public TimeUnit getTimeUnit() {
        return timeUnit;
    }

    /**
     * 设置最大等待时长与单位。
     *
     * @param timeout  最大等待时长。{@code 0} 或负数表示无限期等待。
     * @param timeUnit 等待时长单位。空值表示无限期等待。
     * @return 配置实例，可以链式调用继续增加其他配置。
     */
    public CLIConfig setTimeout(long timeout, TimeUnit timeUnit) {
        this.timeout = timeout;
        this.timeUnit = timeUnit;
        return this;
    }

    @Override
    public String toString() {
        return "CLIConfig{" +
                "redirectInput=" + redirectInput +
                ", redirectOutput=" + redirectOutput +
                ", dropOutput=" + dropOutput +
                ", redirectError=" + redirectError +
                ", dropError=" + dropError +
                ", redirectErrorToOutput=" + redirectErrorToOutput +
                ", charset='" + charset + '\'' +
                ", timeout=" + timeout +
                ", timeUnit=" + timeUnit +
                '}';
    }
}
