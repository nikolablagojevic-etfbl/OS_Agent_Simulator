package simulation.agent.operations;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.agent.Agent;
import src.simulation.agent.operation.OperationResult;
import src.simulation.agent.operation.operations.ThinkOperation;
import src.vfs.VFS;

public class ThinkOperationTest {

    private EventLogger logger;
    private LockManager lockManager;
    private VFS vfs;
    private Agent agent;

    @Before
    public void setUp() {
        logger = new EventLogger();
        lockManager = new LockManager();
        vfs = new VFS();

        agent = new Agent("Agent1", 1, 0, "program.txt") {
            @Override
            public String getId() {
                return "Agent1";
            }
        };
    }

    @Test
    public void testExecute_SingleTickDuration() {
        ThinkOperation operation = new ThinkOperation(1);

        OperationResult result = operation.execute(agent, vfs, lockManager, logger, 5);

        Assert.assertEquals(OperationResult.COMPLETED, result);
        Assert.assertEquals(1, logger.getEventLogs().size());
        Assert.assertEquals("[5] Agent1 THINK 1", logger.getEventLogs().get(0));
    }

    @Test
    public void testExecute_MultiTickDuration() {
        ThinkOperation operation = new ThinkOperation(3);

        // Tick 1
        OperationResult tick1 = operation.execute(agent, vfs, lockManager, logger, 10);
        Assert.assertEquals(OperationResult.IN_PROGRESS, tick1);

        // Tick 2
        OperationResult tick2 = operation.execute(agent, vfs, lockManager, logger, 11);
        Assert.assertEquals(OperationResult.IN_PROGRESS, tick2);

        // Tick 3 (Completion)
        OperationResult tick3 = operation.execute(agent, vfs, lockManager, logger, 12);
        Assert.assertEquals(OperationResult.COMPLETED, tick3);

        // Verify it only logged ONCE on initialization
        Assert.assertEquals(1, logger.getEventLogs().size());
        Assert.assertEquals("[10] Agent1 THINK 3", logger.getEventLogs().get(0));
    }
}