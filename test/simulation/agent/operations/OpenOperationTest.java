package simulation.agent.operations;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.agent.Agent;
import src.simulation.agent.operation.OperationResult;
import src.simulation.agent.operation.operations.OpenOperation;
import src.vfs.VFS;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OpenOperationTest {

    private EventLogger logger;
    private VFS vfs;

    @Before
    public void setUp() {
        logger = new EventLogger();
        vfs = new VFS();
    }

    @Test
    public void testExecute_AcquireLockSuccess() {
        Map<String, String> registeredHandles = new HashMap<>();

        Agent agent = new Agent("Agent1", 1, 0, "program.txt") {
            @Override
            public String getId() {
                return "Agent1";
            }

            @Override
            public void registerHandle(String handle, String path) {
                registeredHandles.put(handle, path);
            }
        };

        LockManager mockLockManager = new LockManager() {
            @Override
            public List<String> detectCyclePath(String agentId, String path, String mode) {
                return Collections.emptyList();
            }

            @Override
            public boolean acquireLock(String agentId, String path, String mode) {
                return true;
            }
        };

        OpenOperation operation = new OpenOperation("/dev/file.txt", "rw", "h1");
        OperationResult result = operation.execute(agent, vfs, mockLockManager, logger, 5);

        Assert.assertEquals(OperationResult.COMPLETED, result);
        Assert.assertEquals("/dev/file.txt", registeredHandles.get("h1"));
        Assert.assertEquals(1, logger.getEventLogs().size());
        Assert.assertEquals("[5] Agent1 OPEN /dev/file.txt rw as h1 -> zaključano", logger.getEventLogs().get(0));
    }

    @Test
    public void testExecute_BlockedWhenLockNotAcquired() {
        Agent agent = new Agent("Agent1", 1, 0, "program.txt") {
            @Override
            public String getId() {
                return "Agent1";
            }
        };

        LockManager mockLockManager = new LockManager() {
            @Override
            public List<String> detectCyclePath(String agentId, String path, String mode) {
                return Collections.emptyList();
            }

            @Override
            public boolean acquireLock(String agentId, String path, String mode) {
                return false;
            }
        };

        OpenOperation operation = new OpenOperation("/dev/file.txt", "rw", "h1");
        OperationResult result = operation.execute(agent, vfs, mockLockManager, logger, 8);

        Assert.assertEquals(OperationResult.BLOCKED, result);
        Assert.assertEquals(1, logger.getEventLogs().size());
        Assert.assertEquals("[8] Agent1 OPEN /dev/file.txt rw as h1 -> blokiran", logger.getEventLogs().get(0));
    }

    @Test
    public void testExecute_CycleDetectedAndRejected() {
        Agent agent = new Agent("Agent1", 1, 0, "program.txt") {
            @Override
            public String getId() {
                return "Agent1";
            }
        };

        LockManager mockLockManager = new LockManager() {
            @Override
            public List<String> detectCyclePath(String agentId, String path, String mode) {
                return Arrays.asList("Agent1", "Agent2", "Agent1");
            }
        };

        OpenOperation operation = new OpenOperation("/dev/file.txt", "rw", "h1");
        OperationResult result = operation.execute(agent, vfs, mockLockManager, logger, 12);

        Assert.assertEquals(OperationResult.CYCLE_REJECTED, result);

        // Check event diary log
        Assert.assertEquals(1, logger.getEventLogs().size());
        Assert.assertEquals("[12] Agent1 OPEN /dev/file.txt rw as h1 -> odbijeno, nastao bi ciklus Agent1 -> Agent2 -> Agent1",
                logger.getEventLogs().get(0));

        // Check rejected locks report log
        Assert.assertEquals(1, logger.getRejectedLocks().size());
        Assert.assertEquals("[12] Agent1 nije dobio zaključavanje nad /dev/file.txt zbog ciklusa Agent1 -> Agent2 -> Agent1",
                logger.getRejectedLocks().get(0));
    }
}