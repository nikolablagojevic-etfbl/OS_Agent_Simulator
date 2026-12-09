package vfs;

import org.junit.Assert;
import org.junit.Test;

import src.vfs.VirtualFile;

public class VirtualFileTest {

    @Test
    public void testConstructorAndGetters() {
        VirtualFile file = new VirtualFile("/shared/data.txt", "initial content", "rw");

        Assert.assertEquals("/shared/data.txt", file.getPath());
        Assert.assertEquals("initial content", file.getContent());
        Assert.assertEquals("rw", file.getMode());
    }

    @Test
    public void testSetters() {
        VirtualFile file = new VirtualFile("/old/path.txt", "old data", "ro");

        file.setPath("/new/path.txt");
        file.setContent("new data");
        file.setMode("rw");

        Assert.assertEquals("/new/path.txt", file.getPath());
        Assert.assertEquals("new data", file.getContent());
        Assert.assertEquals("rw", file.getMode());
    }

    @Test
    public void testNullAndEmptyValues() {
        VirtualFile file = new VirtualFile("", "", "");

        Assert.assertEquals("", file.getPath());
        Assert.assertEquals("", file.getContent());
        Assert.assertEquals("", file.getMode());

        file.setPath(null);
        file.setContent(null);
        file.setMode(null);

        Assert.assertNull(file.getPath());
        Assert.assertNull(file.getContent());
        Assert.assertNull(file.getMode());
    }
}