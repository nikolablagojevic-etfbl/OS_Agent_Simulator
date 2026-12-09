package simulation.agent;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.agent.Agent;
import src.simulation.agent.AgentState;
import src.simulation.agent.operation.Operation;
import src.simulation.agent.operation.OperationResult;
import src.simulation.agent.operation.operations.CloseOperation;
import src.vfs.VFS;

import java.util.LinkedList;
import java.util.Queue;

public class AgentTest {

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
    public void testHandleRegistrationAndLookup() {
        Agent agent = new Agent("Agent1", 1, 0, "program.txt");

        agent.registerHandle("h1", "/shared/file.txt");
        Assert.assertEquals("/shared/file.txt", agent.getPathForHandle("h1"));

        agent.unregisterHandle("h1");
    }

    @Test(expected = IllegalStateException.class)
    public void testGetPathForUnmappedHandle_ThrowsException() {
        Agent agent = new Agent("Agent1", 1, 0, "program.txt");
        agent.getPathForHandle("unmapped_handle");
    }

    @Test
    public void testStateAndPreemptionTracking() {
        Agent agent = new Agent("Agent1", 1, 0, "program.txt");

        // Simulate preemption: RUNNING -> READY
        agent.setState(AgentState.RUNNING, 5);
        agent.setState(AgentState.READY, 6);

        Assert.assertEquals(1, agent.getPreemptionCount());

        // Finish state sets end time
        agent.setState(AgentState.FINISHED, 10);
        Assert.assertEquals(AgentState.FINISHED, agent.getState());
        Assert.assertEquals(10, agent.getTimeData().getEndTime());
    }

    @Test
    public void testOnTick_IncrementsWaitingAndBlockedTime() {
        Agent agent = new Agent("Agent1", 1, 0, "program.txt");

        // Test READY state increments waiting time
        agent.setState(AgentState.READY, 0);
        agent.onTick();
        Assert.assertEquals(1, agent.getTimeData().getWaitingTime());

        // Test BLOCKED state increments blocked time
        agent.setState(AgentState.BLOCKED, 0);
        agent.onTick();
        Assert.assertEquals(1, agent.getTimeData().getBlockedTime());
    }

    @Test
    public void testExecuteNextOperation_SingleOperationCompletesAgent() {
        Agent agent = new Agent("Agent1", 1, 0, "program.txt");

        // Custom dummy operation returning COMPLETED
        Operation dummyOp = new Operation() {
            @Override
            public OperationResult execute(Agent a, VFS v, LockManager lm, EventLogger log, int time) {
                return OperationResult.COMPLETED;
            }
        };

        Queue<Operation> ops = new LinkedList<>();
        ops.add(dummyOp);
        agent.setOperations(ops);

        OperationResult result = agent.executeNextOperation(vfs, lockManager, logger, 5);

        Assert.assertEquals(OperationResult.COMPLETED, result);
        Assert.assertEquals(5, agent.getTimeData().getStartTime());
        Assert.assertEquals(1, agent.getCurrOperationIndex());
        Assert.assertEquals(AgentState.FINISHED, agent.getState());
        Assert.assertTrue(agent.isFinished());
    }

    @Test
    public void testExecuteNextOperation_CascadingClose() {
        Agent agent = new Agent("Agent1", 1, 0, "program.txt");
        agent.registerHandle("h1", "/file1.txt");
        agent.registerHandle("h2", "/file2.txt");

        // Sequence of contiguous CloseOperations
        CloseOperation close1 = new CloseOperation("h1");
        CloseOperation close2 = new CloseOperation("h2");

        Queue<Operation> ops = new LinkedList<>();
        ops.add(close1);
        ops.add(close2);
        agent.setOperations(ops);

        // First execution should process close1 AND automatically consume close2
        OperationResult result = agent.executeNextOperation(vfs, lockManager, logger, 10);

        Assert.assertEquals(OperationResult.COMPLETED, result);
        Assert.assertEquals(2, agent.getCurrOperationIndex());
        Assert.assertTrue(agent.getOperations().isEmpty());
        Assert.assertEquals(AgentState.FINISHED, agent.getState());
    }

    @Test
    public void testSortingComparators() {
        Agent agentA = new Agent("AgentA", 2, 10, "p1.txt");
        Agent agentB = new Agent("AgentB", 1, 5, "p2.txt");

        // Arrival comparison (10 - 5 = 5)
        Assert.assertTrue(agentA.compareByArrivalTime(agentB) > 0);

        // Priority comparison (2 - 1 = 1)
        Assert.assertTrue(agentA.compareByPriority(agentB) > 0);
    }
}