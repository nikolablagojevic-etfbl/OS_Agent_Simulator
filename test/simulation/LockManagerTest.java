package simulation;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import src.simulation.LockManager;

import java.util.List;

public class LockManagerTest {

    private LockManager lockManager;

    @Before
    public void setUp() {
        lockManager = new LockManager();
    }

    @Test
    public void testAcquireLock_SharedRead() {
        boolean granted1 = lockManager.acquireLock("Agent1", "/file.txt", "read");
        boolean granted2 = lockManager.acquireLock("Agent2", "/file.txt", "read");

        Assert.assertTrue(granted1);
        Assert.assertTrue(granted2);
    }

    @Test
    public void testAcquireLock_ExclusiveWriteBlocksReader() {
        boolean writeGranted = lockManager.acquireLock("Agent1", "/file.txt", "write");
        boolean readBlocked = lockManager.acquireLock("Agent2", "/file.txt", "read");

        Assert.assertTrue(writeGranted);
        Assert.assertFalse(readBlocked);
    }

    @Test
    public void testAcquireLock_PreventsWriterStarvation() {
        // Agent1 READ lock
        lockManager.acquireLock("Agent1", "/file.txt", "read");

        // Agent2 WRITE lock - ubacuje se u red cekanja
        lockManager.acquireLock("Agent2", "/file.txt", "write");

        // Agent3 trazi READ lock - mora se zabraniti da sprijeci deadlock
        boolean readBlocked = lockManager.acquireLock("Agent3", "/file.txt", "read");

        Assert.assertFalse(readBlocked);
    }

    @Test
    public void testReleaseLock_WakesWaitingWriter() {
        lockManager.acquireLock("Agent1", "/file.txt", "read");
        lockManager.acquireLock("Agent2", "/file.txt", "write"); // Queued

        List<String> woken = lockManager.releaseLock("Agent1", "/file.txt");

        Assert.assertEquals(1, woken.size());
        Assert.assertEquals("Agent2", woken.get(0));

        List<String> unblockedList = lockManager.getAndClearNewlyUnblockedAgents();
        Assert.assertEquals(1, unblockedList.size());
        Assert.assertEquals("Agent2", unblockedList.get(0));

        Assert.assertTrue(lockManager.getAndClearNewlyUnblockedAgents().isEmpty());
    }

    @Test
    public void testReleaseLock_WakesMultipleWaitingReaders() {
        lockManager.acquireLock("Agent1", "/file.txt", "write");
        lockManager.acquireLock("Agent2", "/file.txt", "read"); // Queued
        lockManager.acquireLock("Agent3", "/file.txt", "read"); // Queued

        List<String> woken = lockManager.releaseLock("Agent1", "/file.txt");

        Assert.assertEquals(2, woken.size());
        Assert.assertTrue(woken.contains("Agent2"));
        Assert.assertTrue(woken.contains("Agent3"));
    }

    @Test
    public void testDetectCyclePath_DetectsDeadlockCycle() {

        lockManager.acquireLock("Agent1", "/fileA.txt", "write");
        lockManager.acquireLock("Agent2", "/fileB.txt", "write");


        lockManager.acquireLock("Agent1", "/fileB.txt", "write");

        List<String> cycle = lockManager.detectCyclePath("Agent2", "/fileA.txt", "write");

        Assert.assertFalse(cycle.isEmpty());
        Assert.assertTrue(lockManager.wouldCauseCycle("Agent2", "/fileA.txt", "write"));
        Assert.assertEquals("Agent1", cycle.get(0));
        Assert.assertEquals("Agent1", cycle.get(cycle.size() - 1));
    }

    @Test
    public void testDetectCyclePath_NoCycleWhenUnblocked() {
        lockManager.acquireLock("Agent1", "/fileA.txt", "write");

        List<String> cycle = lockManager.detectCyclePath("Agent2", "/fileA.txt", "write");

        Assert.assertTrue(cycle.isEmpty());
        Assert.assertFalse(lockManager.wouldCauseCycle("Agent2", "/fileA.txt", "write"));
    }
}