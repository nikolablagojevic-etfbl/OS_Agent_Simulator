package simulation;

import org.junit.Assert;
import org.junit.Test;

import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.Scheduler;
import src.simulation.SlotManager;
import src.simulation.agent.Agent;
import src.simulation.agent.AgentState;
import src.simulation.agent.operation.Operation;
import src.simulation.agent.operation.OperationResult;
import src.vfs.VFS;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class SchedulerTest {

    private Scheduler scheduler;
    private EventLogger logger;
    private LockManager lockManager;
    private VFS vfs;
    private SlotManager slotManager;


    public void setUp(int numSlots) {
        scheduler = new Scheduler();
        logger = new EventLogger();
        lockManager = new LockManager();
        vfs = new VFS();

        // Pass the total slot count if your SlotManager constructor expects an integer parameter (e.g., new SlotManager(1))
        slotManager = new SlotManager(numSlots);
    }

    //testovi sa jednim slotom

    @Test
    public void single_slot_testAddAgentAndArrival() {
        setUp(1);
        Agent agent = new Agent("Agent1", 1, 2, "prog.txt");
        scheduler.addAgent(agent);

        Assert.assertEquals(1, scheduler.getAllAgents().size());

        // 1, agent nije stigao
        scheduler.tick(1, slotManager, vfs, lockManager, logger);
        Assert.assertEquals(AgentState.NOT_ARRIVED, agent.getState());

        // 2, agent stize
        scheduler.tick(2, slotManager, vfs, lockManager, logger);
        Assert.assertEquals(AgentState.RUNNING, agent.getState());
    }

    @Test
    public void single_slot_testPreemption_HigherPriorityPreemptsLower() {
        setUp(1);
        // Low priority agent arrives at t=0
        Agent lowPriorityAgent = new Agent("LowPri", 10, 0, "prog.txt");
        scheduler.addAgent(lowPriorityAgent);

        scheduler.tick(1, slotManager, vfs, lockManager, logger);
        Assert.assertEquals(AgentState.RUNNING, lowPriorityAgent.getState());

        Agent highPriorityAgent = new Agent("HighPri", 1, 2, "prog.txt");
        scheduler.addAgent(highPriorityAgent);

        scheduler.tick(2, slotManager, vfs, lockManager, logger);
        Assert.assertEquals(AgentState.READY, lowPriorityAgent.getState());
        Assert.assertEquals(AgentState.RUNNING, highPriorityAgent.getState());
        Assert.assertEquals(1, lowPriorityAgent.getPreemptionCount());
    }

    @Test
    public void single_slot_testExecute_BlockedAgentMovedToBlockedMap() {
        setUp(1);
        Agent agent = new Agent("Agent1", 1, 0, "prog.txt");


        Operation blockingOp = new Operation() {
            @Override
            public OperationResult execute(Agent a, VFS v, LockManager lm, EventLogger log, int time) {
                return OperationResult.BLOCKED;
            }
        };

        Queue<Operation> ops = new LinkedList<>();
        ops.add(blockingOp);
        agent.setOperations(ops);

        scheduler.addAgent(agent);


        scheduler.tick(1, slotManager, vfs, lockManager, logger);

        Assert.assertEquals(AgentState.BLOCKED, agent.getState());
        Assert.assertTrue(scheduler.getBlockedAgents().containsKey("Agent1"));
        Assert.assertTrue(slotManager.getRunningAgents().isEmpty());
    }

    @Test
    public void single_slot_testUnblockAgents_RestoresAgentToReady() {
        setUp(1);
        Agent agent = new Agent("Agent1", 1, 0, "prog.txt");
        scheduler.addAgent(agent);

        // Simulisemo blokiranje agenta
        scheduler.tick(1, slotManager, vfs, lockManager, logger);
        agent.setState(AgentState.BLOCKED, 1);
        scheduler.getBlockedAgents().put("Agent1", agent);

        // simulisemo odblokiranje agenta
        List<String> toUnblock = new ArrayList<>();
        toUnblock.add("Agent1");
        scheduler.unblockAgents(toUnblock, 2);

        Assert.assertFalse(scheduler.getBlockedAgents().containsKey("Agent1"));
        Assert.assertEquals(AgentState.READY, agent.getState());
    }

    @Test
    public void single_slot_testIsFinished_ReturnsTrueWhenAllComplete() {
        setUp(1);
        Agent agent = new Agent("Agent1", 1, 0, "prog.txt");

        Operation completedOp = new Operation() {
            @Override
            public OperationResult execute(Agent a, VFS v, LockManager lm, EventLogger log, int time) {
                return OperationResult.COMPLETED;
            }
        };

        Queue<Operation> ops = new LinkedList<>();
        ops.add(completedOp);
        agent.setOperations(ops);

        scheduler.addAgent(agent);

        Assert.assertFalse(scheduler.isFinished());

        scheduler.tick(1, slotManager, vfs, lockManager, logger);

        Assert.assertTrue(scheduler.isFinished());
    }


// testovi sa dva slota (ako funkcionise ok za dva, funkcionisace i za vise)

    @Test
    public void dual_slot_testAddAgentAndArrival() {
        setUp(2);
        Agent agent1 = new Agent("Agent1", 1, 2, "prog1.txt");
        Agent agent2 = new Agent("Agent2", 2, 2, "prog2.txt");

        scheduler.addAgent(agent1);
        scheduler.addAgent(agent2);

        Assert.assertEquals(2, scheduler.getAllAgents().size());

        // 1 - nijedan nije stigao
        scheduler.tick(1, slotManager, vfs, lockManager, logger);
        Assert.assertEquals(AgentState.NOT_ARRIVED, agent1.getState());
        Assert.assertEquals(AgentState.NOT_ARRIVED, agent2.getState());

        // 2 oba stigla
        scheduler.tick(2, slotManager, vfs, lockManager, logger);
        Assert.assertEquals(AgentState.RUNNING, agent1.getState());
        Assert.assertEquals(AgentState.RUNNING, agent2.getState());
        Assert.assertEquals(2, slotManager.getRunningAgents().size());
    }

    @Test
    public void dual_slot_testPreemption_HigherPriorityPreemptsLowestRunning() {
        setUp(2);

        Agent lowPriAgent = new Agent("LowPri", 10, 0, "prog1.txt");
        Agent medPriAgent = new Agent("MedPri", 5, 0, "prog2.txt");
        scheduler.addAgent(lowPriAgent);
        scheduler.addAgent(medPriAgent);

        Assert.assertEquals(2, slotManager.getMaxSlots());


        scheduler.tick(1, slotManager, vfs, lockManager, logger);
        Assert.assertEquals(AgentState.RUNNING, lowPriAgent.getState());
        Assert.assertEquals(AgentState.RUNNING, medPriAgent.getState());


        Agent highPriAgent = new Agent("HighPri", 1, 2, "prog3.txt");
        scheduler.addAgent(highPriAgent);


        scheduler.tick(2, slotManager, vfs, lockManager, logger);

        Assert.assertEquals(AgentState.RUNNING, highPriAgent.getState());
        Assert.assertEquals(AgentState.RUNNING, medPriAgent.getState());
        Assert.assertEquals(AgentState.READY, lowPriAgent.getState());

        Assert.assertEquals(1, lowPriAgent.getPreemptionCount());
        Assert.assertEquals(0, medPriAgent.getPreemptionCount());
    }

    @Test
    public void dual_slot_testExecute_OneBlockedOneStaysRunning() {
        setUp(2);
        Agent blockingAgent = new Agent("Blocker", 1, 0, "prog1.txt");
        Agent normalAgent = new Agent("Worker", 2, 0, "prog2.txt");


        Operation blockingOp = new Operation() {
            @Override
            public OperationResult execute(Agent a, VFS v, LockManager lm, EventLogger log, int time) {
                return OperationResult.BLOCKED;
            }
        };
        Queue<Operation> ops1 = new LinkedList<>();
        ops1.add(blockingOp);
        blockingAgent.setOperations(ops1);


        Operation workerOp = new Operation() {
            @Override
            public OperationResult execute(Agent a, VFS v, LockManager lm, EventLogger log, int time) {
                return OperationResult.COMPLETED;
            }
        };
        Queue<Operation> ops2 = new LinkedList<>();
        ops2.add(workerOp);
        normalAgent.setOperations(ops2);

        scheduler.addAgent(blockingAgent);
        scheduler.addAgent(normalAgent);


        scheduler.tick(1, slotManager, vfs, lockManager, logger);

        Assert.assertEquals(AgentState.BLOCKED, blockingAgent.getState());
        Assert.assertTrue(scheduler.getBlockedAgents().containsKey("Blocker"));

        // Slot from blocking agent is freed, leaving at most 1 agent active in slot manager
        Assert.assertFalse(slotManager.getRunningAgents().contains(blockingAgent));
    }

    @Test
    public void dual_slot_testUnblockAgents_FillsSecondSlotConcurrently() {
        setUp(2);
        Agent runningAgent = new Agent("Runner", 1, 0, "prog1.txt");
        Agent blockedAgent = new Agent("Blocked", 2, 0, "prog2.txt");

        scheduler.addAgent(runningAgent);
        scheduler.addAgent(blockedAgent);


        scheduler.tick(1, slotManager, vfs, lockManager, logger);

        // simulacija blokiranje agenta
        blockedAgent.setState(AgentState.BLOCKED, 1);
        scheduler.getBlockedAgents().put("Blocked", blockedAgent);
        slotManager.releaseSlot(blockedAgent);

        // odblokiranje drugog agenta
        List<String> toUnblock = new ArrayList<>();
        toUnblock.add("Blocked");
        scheduler.unblockAgents(toUnblock, 2);

        scheduler.tick(2, slotManager, vfs, lockManager, logger);

        Assert.assertEquals(AgentState.RUNNING, runningAgent.getState());
        Assert.assertEquals(AgentState.RUNNING, blockedAgent.getState());
        Assert.assertEquals(2, slotManager.getRunningAgents().size());
    }

    @Test
    public void dual_slot_testIsFinished_RequiresAllConcurrentAgentsToComplete() {
        setUp(2);
        Agent agent1 = new Agent("Agent1", 1, 0, "prog1.txt");
        Agent agent2 = new Agent("Agent2", 2, 0, "prog2.txt");

        Operation singleTickOp = new Operation() {
            @Override
            public OperationResult execute(Agent a, VFS v, LockManager lm, EventLogger log, int time) {
                return OperationResult.COMPLETED;
            }
        };
        Queue<Operation> ops1 = new LinkedList<>();
        ops1.add(singleTickOp);
        agent1.setOperations(ops1);

        Operation multiTickOp = new Operation() {
            private int ticks = 2;
            @Override
            public OperationResult execute(Agent a, VFS v, LockManager lm, EventLogger log, int time) {
                ticks--;
                return ticks == 0 ? OperationResult.COMPLETED : OperationResult.IN_PROGRESS;
            }
        };
        Queue<Operation> ops2 = new LinkedList<>();
        ops2.add(multiTickOp);
        agent2.setOperations(ops2);

        scheduler.addAgent(agent1);
        scheduler.addAgent(agent2);

        // Tick 1: Agent1 finishes, Agent2 is still IN_PROGRESS
        scheduler.tick(1, slotManager, vfs, lockManager, logger);
        Assert.assertFalse(scheduler.isFinished());

        // Tick 2: Agent2 finishes
        scheduler.tick(2, slotManager, vfs, lockManager, logger);
        Assert.assertTrue(scheduler.isFinished());
    }

}