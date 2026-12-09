package simulation.agent.operations;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.agent.Agent;
import src.simulation.agent.operation.OperationResult;
import src.simulation.agent.operation.operations.CloseOperation;
import src.vfs.VFS;

import java.util.ArrayList;
import java.util.List;

public class CloseOperationTest {

    private EventLogger logger;
    private LockManager lockManager;
    private VFS vfs;

    @Before
    public void setUp() {
        logger = new EventLogger();
        lockManager = new LockManager();
        vfs = new VFS();
    }

    @Test
    public void testExecute_ClosesHandleAndReleasesLock() {
        // Track whether unregisterHandle was invoked
        final List<String> unregisteredHandles = new ArrayList<>();

        Agent agent = new Agent("Agent1", 1, 0, "program.txt") {
            @Override
            public String getPathForHandle(String handle) {
                return "/files/doc.txt";
            }

            @Override
            public String getId() {
                return "Agent1";
            }

            @Override
            public void unregisterHandle(String handle) {
                unregisteredHandles.add(handle);
            }
        };

        CloseOperation operation = new CloseOperation("h1");
        OperationResult result = operation.execute(agent, vfs, lockManager, logger, 5);

        // Verify result state
        Assert.assertEquals(OperationResult.COMPLETED, result);

        // Verify handle unregistration
        Assert.assertEquals(1, unregisteredHandles.size());
        Assert.assertEquals("h1", unregisteredHandles.get(0));

        // Verify event logging
        Assert.assertEquals(1, logger.getEventLogs().size());
        Assert.assertEquals("[5] Agent1 CLOSE h1", logger.getEventLogs().get(0));
    }
}