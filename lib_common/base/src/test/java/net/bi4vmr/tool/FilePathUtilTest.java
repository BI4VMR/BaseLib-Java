package net.bi4vmr.tool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.bi4vmr.tool.java.common.base.file.FilePathType;
import net.bi4vmr.tool.java.common.base.file.FilePathUtil;

import org.junit.jupiter.api.Test;

/**
 * {@link FilePathUtil} 功能测试。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
public class FilePathUtilTest {

    @Test
    public void test_GetType() {
        assertEquals(FilePathType.UNIX, FilePathUtil.getType("/"));
        assertEquals(FilePathType.UNIX, FilePathUtil.getType("/data/local/tmp/test.txt"));
        assertEquals(FilePathType.UNIX, FilePathUtil.getType("/data/"));
        assertEquals(FilePathType.WINDOWS, FilePathUtil.getType("C:\\"));
        assertEquals(FilePathType.WINDOWS, FilePathUtil.getType("D:\\Data\\test.txt"));
        assertEquals(FilePathType.UNC, FilePathUtil.getType("\\\\PC_Home\\Share\\test.txt"));
        assertEquals(FilePathType.RELATIVE, FilePathUtil.getType("test.txt"));
        assertEquals(FilePathType.RELATIVE, FilePathUtil.getType(""));
        assertEquals(FilePathType.RELATIVE, FilePathUtil.getType(null));
    }

    @Test
    public void test_IsRoot() {
        assertTrue(FilePathUtil.isRoot("/"));
        assertTrue(FilePathUtil.isRoot("C:\\"));
        assertTrue(FilePathUtil.isRoot("\\\\PC_Home"));

        assertFalse(FilePathUtil.isRoot("/data/local/tmp/"));
        assertFalse(FilePathUtil.isRoot("D:\\Data\\test.txt"));
        assertFalse(FilePathUtil.isRoot("\\\\PC_Home\\Share\\test.txt"));
        assertFalse(FilePathUtil.isRoot(""));
        assertFalse(FilePathUtil.isRoot(null));
    }

    @Test
    public void test_IsDirectory() {
        assertTrue(FilePathUtil.isDirectory("/"));
        assertTrue(FilePathUtil.isDirectory("/data/local/tmp/"));
        assertTrue(FilePathUtil.isDirectory("D:\\Data\\"));
        assertTrue(FilePathUtil.isDirectory("\\\\PC_Home\\Share\\"));
        assertTrue(FilePathUtil.isDirectory(""));
        assertTrue(FilePathUtil.isDirectory(null));

        assertFalse(FilePathUtil.isDirectory("/data/local/tmp"));
        assertFalse(FilePathUtil.isDirectory("D:\\Data\\test.txt"));
        assertFalse(FilePathUtil.isDirectory("\\\\PC_Home\\Share\\test.txt"));
    }

    @Test
    public void test_GetParent() {
        // Unix 路径
        assertEquals("/data/local/tmp", FilePathUtil.getParent("/data/local/tmp/test.txt"));
        assertEquals("/data/local", FilePathUtil.getParent("/data/local/tmp/"));
        assertEquals("/", FilePathUtil.getParent("/test.txt"));
        assertEquals("/", FilePathUtil.getParent("/data/"));
        assertNull(FilePathUtil.getParent("/"));

        // Windows 路径
        assertEquals("D:\\Data", FilePathUtil.getParent("D:\\Data\\test.txt"));
        assertEquals("D:\\", FilePathUtil.getParent("D:\\Data\\"));
        assertEquals("D:\\", FilePathUtil.getParent("D:\\Data"));
        assertEquals("D:\\", FilePathUtil.getParent("D:\\file.txt"));
        assertNull(FilePathUtil.getParent("D:\\"));

        // UNC 路径
        assertEquals("\\\\PC_Home\\Share", FilePathUtil.getParent("\\\\PC_Home\\Share\\test.txt"));
        assertEquals("\\\\PC_Home\\", FilePathUtil.getParent("\\\\PC_Home\\Share\\"));
        assertNull(FilePathUtil.getParent("\\\\PC_Home"));

        // 相对路径
        assertEquals("a/b/", FilePathUtil.getParent("a/b/c.txt"));
        assertEquals(".", FilePathUtil.getParent("a/"));
        assertEquals(".", FilePathUtil.getParent("test.txt"));
        assertNull(FilePathUtil.getParent(""));
        assertNull(FilePathUtil.getParent(null));
    }

    @Test
    public void test_GetFileName() {
        // Unix 路径
        assertEquals("test.txt", FilePathUtil.getFileName("/data/local/tmp/test.txt"));
        assertEquals("tmp", FilePathUtil.getFileName("/data/local/tmp/"));
        assertNull(FilePathUtil.getFileName("/"));

        // 相对路径
        assertEquals("test.txt", FilePathUtil.getFileName("test.txt"));
        assertEquals("b", FilePathUtil.getFileName("a/b/"));
        assertEquals("test.txt", FilePathUtil.getFileName("a/b/test.txt"));

        // 空路径
        assertNull(FilePathUtil.getFileName("."));
        assertNull(FilePathUtil.getFileName(""));
        assertNull(FilePathUtil.getFileName(null));

        // Windows 路径
        assertEquals("test.txt", FilePathUtil.getFileName("D:\\Data\\test.txt"));
        assertEquals("Data", FilePathUtil.getFileName("D:\\Data\\"));
        assertEquals("file.txt", FilePathUtil.getFileName("D:\\file.txt"));
        assertNull(FilePathUtil.getFileName("D:\\"));

        // UNC 路径
        assertEquals("test.txt", FilePathUtil.getFileName("\\\\PC_Home\\Share\\test.txt"));
        assertEquals("Share", FilePathUtil.getFileName("\\\\PC_Home\\Share\\"));
    }

    @Test
    public void test_GetExtension() {
        assertEquals("txt", FilePathUtil.getExtension("/data/local/tmp/test.txt"));
        assertEquals("gz", FilePathUtil.getExtension("/data/local/tmp/test.tar.gz"));
        assertEquals("txt", FilePathUtil.getExtension("D:\\Data\\test.txt"));
        assertEquals("txt", FilePathUtil.getExtension("test.txt"));

        assertNull(FilePathUtil.getExtension("/data/local/tmp/"));
        assertNull(FilePathUtil.getExtension("D:\\Data\\"));
        assertNull(FilePathUtil.getExtension("/data/local/tmp/README"));
        assertNull(FilePathUtil.getExtension("/data/local/tmp/test."));
        assertNull(FilePathUtil.getExtension("/data/local/tmp/.gitignore"));
        assertNull(FilePathUtil.getExtension(".gitignore"));

        // 点位于上级目录时，不影响文件本身的扩展名判定。
        assertNull(FilePathUtil.getExtension("/root/.local/test"));

        assertNull(FilePathUtil.getExtension(null));
        assertNull(FilePathUtil.getExtension("/"));
        assertNull(FilePathUtil.getExtension(""));
        assertNull(FilePathUtil.getExtension("./"));
    }

    @Test
    public void test_GetFileNameNoExtension() {
        assertEquals("test", FilePathUtil.getFileNameNoExtension("/data/local/tmp/test.txt"));
        assertEquals("test.tar", FilePathUtil.getFileNameNoExtension("/data/local/tmp/test.tar.gz"));
        assertEquals("test", FilePathUtil.getFileNameNoExtension("D:\\Data\\test.txt"));
        assertEquals("test", FilePathUtil.getFileNameNoExtension("test.txt"));

        assertNull(FilePathUtil.getFileNameNoExtension("/data/local/tmp/"));
        assertNull(FilePathUtil.getFileNameNoExtension("D:\\Data\\"));
        assertNull(FilePathUtil.getFileNameNoExtension("/data/local/tmp/README"));
        assertNull(FilePathUtil.getFileNameNoExtension("/data/local/tmp/test."));
        assertNull(FilePathUtil.getFileNameNoExtension("/data/local/tmp/.gitignore"));
        assertNull(FilePathUtil.getFileNameNoExtension(".gitignore"));

        // 点位于上级目录时，不影响文件本身的扩展名判定。
        assertNull(FilePathUtil.getFileNameNoExtension("/root/.local/test"));

        assertNull(FilePathUtil.getFileNameNoExtension(null));
        assertNull(FilePathUtil.getFileNameNoExtension("/"));
        assertNull(FilePathUtil.getFileNameNoExtension(""));
        assertNull(FilePathUtil.getFileNameNoExtension("./"));
    }
}
