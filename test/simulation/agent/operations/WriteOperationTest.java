package simulation.agent.operations;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.agent.Agent;
import src.simulation.agent.operation.OperationResult;
import src.simulation.agent.operation.operations.WriteOperation;
import src.vfs.VFS;
import src.vfs.exceptions.ReadOnlyException;

public class WriteOperationTest {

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
                return "/files/data.txt";
            }

            @Override
            public String getId() {
                return "Agent1";
            }
        };

        VFS mockVFS = new VFS() {
            @Override
            public void write(String path, String content) throws ReadOnlyException {
                // Simulates successful write operation
            }
        };

        WriteOperation operation = new WriteOperation("h1", "hello world");
        OperationResult result = operation.execute(agent, mockVFS, lockManager, logger, 10);

        Assert.assertEquals(OperationResult.COMPLETED, result);
        Assert.assertEquals(1, logger.getEventLogs().size());
        Assert.assertEquals("[10] Agent1 WRITE h1 \"hello world\"", logger.getEventLogs().get(0));
    }

    @Test
    public void testExecute_ReadOnlyExceptionHandled() {
        Agent agent = new Agent("Agent1", 1, 0, "program.txt") {
            @Override
            public String getPathForHandle(String handle) {
                return "/readonly/data.txt";
            }

            @Override
            public String getId() {
                return "Agent1";
            }
        };

        VFS mockVFS = new VFS() {
            @Override
            public void write(String path, String content) throws ReadOnlyException {
                throw new ReadOnlyException();
            }
        };

        WriteOperation operation = new WriteOperation("h1", "hello world");
        OperationResult result = operation.execute(agent, mockVFS, lockManager, logger, 15);

        Assert.assertEquals(OperationResult.COMPLETED, result);
        Assert.assertEquals(1, logger.getEventLogs().size());
        Assert.assertEquals("[15] Greška: Upis na RO putanju /readonly/data.txt", logger.getEventLogs().get(0));
    }
}