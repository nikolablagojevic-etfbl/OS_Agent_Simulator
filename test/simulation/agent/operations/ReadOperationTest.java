package simulation.agent.operations;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.agent.Agent;
import src.simulation.agent.operation.OperationResult;
import src.simulation.agent.operation.operations.ReadOperation;
import src.vfs.VFS;

public class ReadOperationTest {

    private EventLogger logger;
    private LockManager lockManager;

    @Before
    public void setUp() {
        logger = new EventLogger();
        lockManager = new LockManager();
    }

    @Test
    public void testExecute_ReadsFileAndLogsSuccess() {
        Agent agent = new Agent("Agent1", 1, 0, "program.txt") {
            @Override
            public String getPathForHandle(String handle) {
                return "/files/data.txt";
            }

            @Override
            public String getId() {
                return "Agent1";
            }
        };

        VFS mockVFS = new VFS() {
            @Override
            public String read(String path) {
                return "sample content";
            }
        };

        ReadOperation operation = new ReadOperation("h1");
        OperationResult result = operation.execute(agent, mockVFS, lockManager, logger, 10);

        Assert.assertEquals(OperationResult.COMPLETED, result);
        Assert.assertEquals(1, logger.getEventLogs().size());
        Assert.assertEquals("[10] Agent1 READ h1", logger.getEventLogs().get(0));
    }
}