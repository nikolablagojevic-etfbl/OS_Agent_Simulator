package simulation.agent.operations;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.agent.Agent;
import src.simulation.agent.operation.OperationResult;
import src.simulation.agent.operation.operations.AppendOperation;
import src.vfs.VFS;
import src.vfs.exceptions.ReadOnlyException;

public class AppendOperationTest {

    private EventLogger logger;
    private LockManager lockManager;

    @Before
    public void setUp() {
        logger = new EventLogger();
        lockManager = new LockManager();
    }

    @Test
    public void testExecute_Success() throws Exception {
        Agent agent = new Agent("Agent1", 1, 0, "program.txt") {
            @Override
            public String getPathForHandle(String handle) {
                return "/files/test.txt";
            }

            @Override
            public String getId() {
                return "Agent1";
            }
        };

        VFS mockVFS = new VFS() {
            @Override
            public void append(String path, String content) throws ReadOnlyException {
                // Simulates successful append operation
            }
        };

        AppendOperation operation = new AppendOperation("h1", "data to append");
        OperationResult result = operation.execute(agent, mockVFS, lockManager, logger, 10);

        Assert.assertEquals(OperationResult.COMPLETED, result);
        Assert.assertEquals(1, logger.getEventLogs().size());
        Assert.assertEquals("[10] Agent1 APPEND h1 \"data to append\"", logger.getEventLogs().get(0));
    }

    @Test
    public void testExecute_ReadOnlyExceptionHandled() {
        Agent agent = new Agent("Agent1", 1, 0, "program.txt") {
            @Override
            public String getPathForHandle(String handle) {
                return "/readonly/file.txt";
            }

            @Override
            public String getId() {
                return "Agent1";
            }
        };

        VFS mockVFS = new VFS() {
            @Override
            public void append(String path, String content) throws ReadOnlyException {
                throw new ReadOnlyException();
            }
        };

        AppendOperation operation = new AppendOperation("h1", "data");
        OperationResult result = operation.execute(agent, mockVFS, lockManager, logger, 15);

        Assert.assertEquals(OperationResult.COMPLETED, result);
        Assert.assertEquals(1, logger.getEventLogs().size());
        Assert.assertEquals("[15] Greška: Dopisivanje na RO putanju /readonly/file.txt", logger.getEventLogs().get(0));
    }
}