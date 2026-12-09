package vfs;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import src.vfs.VFS;
import src.vfs.VirtualFile;
import src.vfs.exceptions.ReadOnlyException;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class VFSTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    private VFS vfs;
    private File sourceDir;
    private File rwFile;
    private File roDir;
    private File roFile;

    @Before
    public void setUp() throws IOException {
        vfs = new VFS();


        sourceDir = tempFolder.newFolder("rw_source");
        rwFile = new File(sourceDir, "test.txt");
        try (FileWriter writer = new FileWriter(rwFile)) {
            writer.write("Hello World");
        }

        roDir = tempFolder.newFolder("ro_source");
        roFile = new File(roDir, "readonly.txt");
        try (FileWriter writer = new FileWriter(roFile)) {
            writer.write("Immutable Content");
        }
    }

    @Test
    public void testMountAndRead() {
        vfs.mount(sourceDir.getAbsolutePath(), "/mnt/rw", "rw");

        String expectedPath = "/mnt/rw/test.txt";
        VirtualFile vf = vfs.getFile(expectedPath);

        Assert.assertNotNull(vf);
        Assert.assertEquals(expectedPath, vf.getPath());
        Assert.assertEquals("rw", vf.getMode());
        Assert.assertTrue(vfs.read(expectedPath).contains("Hello World"));
    }

    @Test
    public void testGetFile_NotFound_ReturnsNull() {
        vfs.mount(sourceDir.getAbsolutePath(), "/mnt/rw", "rw");
        VirtualFile vf = vfs.getFile("/mnt/rw/non_existent.txt");

        Assert.assertNull(vf);
    }

    @Test
    public void testWrite_Success() throws ReadOnlyException {
        vfs.mount(sourceDir.getAbsolutePath(), "/mnt/rw", "rw");
        String virtualPath = "/mnt/rw/test.txt";

        vfs.write(virtualPath, "Overwritten Content");

        Assert.assertEquals("Overwritten Content", vfs.read(virtualPath));
    }

    @Test(expected = ReadOnlyException.class)
    public void testWrite_ThrowsReadOnlyException() throws ReadOnlyException {
        vfs.mount(roDir.getAbsolutePath(), "/mnt/ro", "ro");
        String virtualPath = "/mnt/ro/readonly.txt";

        vfs.write(virtualPath, "Should Fail");
    }

    @Test
    public void testAppend_Success() throws ReadOnlyException {
        vfs.mount(sourceDir.getAbsolutePath(), "/mnt/rw", "rw");
        String virtualPath = "/mnt/rw/test.txt";

        String originalContent = vfs.read(virtualPath);
        vfs.append(virtualPath, " Appended Extra");

        Assert.assertEquals(originalContent + " Appended Extra", vfs.read(virtualPath));
    }

    @Test(expected = ReadOnlyException.class)
    public void testAppend_ThrowsReadOnlyException() throws ReadOnlyException {
        vfs.mount(roDir.getAbsolutePath(), "/mnt/ro", "ro");
        String virtualPath = "/mnt/ro/readonly.txt";

        vfs.append(virtualPath, "Should Fail");
    }

    @Test
    public void testRecursiveDirectoryScan() throws IOException {
        // kreira se ugnjezdena struktura da se provjeri rekurzivni mehanizam
        File subDir = new File(sourceDir, "sub");
        subDir.mkdir();
        File nestedFile = new File(subDir, "nested.txt");
        try (FileWriter writer = new FileWriter(nestedFile)) {
            writer.write("Deep Content");
        }

        vfs.mount(sourceDir.getAbsolutePath(), "/mnt/rw", "rw");

        VirtualFile topFile = vfs.getFile("/mnt/rw/test.txt");
        VirtualFile deepFile = vfs.getFile("/mnt/rw/sub/nested.txt");

        Assert.assertNotNull(topFile);
        Assert.assertNotNull(deepFile);
        Assert.assertTrue(vfs.read("/mnt/rw/sub/nested.txt").contains("Deep Content"));
    }
}