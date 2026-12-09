package vfs;

import org.junit.Assert;
import org.junit.Test;
import src.vfs.Mount;

public class MountTest {

    @Test
    public void testConstructorAndGetters() {
        Mount mount = new Mount("/dev/sda1", "/mnt/data", "rw");

        Assert.assertEquals("/dev/sda1", mount.getSource());
        Assert.assertEquals("/mnt/data", mount.getTarget());
        Assert.assertEquals("rw", mount.getMode());
    }

    @Test
    public void testSetters() {
        Mount mount = new Mount("/dev/sda1", "/mnt/data", "ro");

        mount.setSource("/dev/sdb1");
        mount.setTarget("/mnt/storage");
        mount.setMode("rw");

        Assert.assertEquals("/dev/sdb1", mount.getSource());
        Assert.assertEquals("/mnt/storage", mount.getTarget());
        Assert.assertEquals("rw", mount.getMode());
    }

    @Test
    public void testNullValues() {
        Mount mount = new Mount(null, null, null);

        Assert.assertNull(mount.getSource());
        Assert.assertNull(mount.getTarget());
        Assert.assertNull(mount.getMode());
    }
}