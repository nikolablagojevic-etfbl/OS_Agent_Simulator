package simulation;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import src.simulation.SlotManager;
import src.simulation.agent.Agent;

import java.util.List;

public class SlotManagerTest {

    private SlotManager slotManager;
    private Agent agent1;
    private Agent agent2;

    @Before
    public void setUp() {
        slotManager = new SlotManager(2);
        agent1 = new Agent("Agent1", 1, 0, "prog1.txt");
        agent2 = new Agent("Agent2", 2, 0, "prog2.txt");
    }

    @Test
    public void testAssignSlot_FillsAvailableSlotsInOrder() {
        Assert.assertTrue(slotManager.hasFreeSlot());

        int slot1 = slotManager.assignSlot(agent1);
        Assert.assertEquals(1, slot1);
        Assert.assertTrue(slotManager.hasFreeSlot());

        int slot2 = slotManager.assignSlot(agent2);
        Assert.assertEquals(2, slot2);
        Assert.assertFalse(slotManager.hasFreeSlot());
    }

    @Test
    public void testAssignSlot_ReturnsMinusOneWhenFull() {
        slotManager.assignSlot(agent1);
        slotManager.assignSlot(agent2);

        Agent agent3 = new Agent("Agent3", 3, 0, "prog3.txt");
        int assigned = slotManager.assignSlot(agent3);

        Assert.assertEquals(-1, assigned);
    }

    @Test
    public void testReleaseSlot_FreesOccupiedSlot() {
        slotManager.assignSlot(agent1);
        slotManager.assignSlot(agent2);

        boolean released = slotManager.releaseSlot(agent1);
        Assert.assertTrue(released);
        Assert.assertTrue(slotManager.hasFreeSlot());
        Assert.assertEquals(-1, slotManager.getSlotForAgent(agent1));
    }

    @Test
    public void testReleaseSlot_ReturnsFalseForUnassignedAgent() {
        boolean released = slotManager.releaseSlot(agent1);
        Assert.assertFalse(released);
    }

    @Test
    public void testGetSlotForAgent() {
        slotManager.assignSlot(agent1);
        slotManager.assignSlot(agent2);

        Assert.assertEquals(1, slotManager.getSlotForAgent(agent1));
        Assert.assertEquals(2, slotManager.getSlotForAgent(agent2));
    }

    @Test
    public void testGetRunningAgents() {
        slotManager.assignSlot(agent1);

        List<Agent> running = slotManager.getRunningAgents();
        Assert.assertEquals(1, running.size());
        Assert.assertEquals("Agent1", running.get(0).getId());

        slotManager.assignSlot(agent2);
        Assert.assertEquals(2, slotManager.getRunningAgents().size());
    }

    @Test
    public void testRecordTick_TracksOccupantsAndIdleState() {
        slotManager.assignSlot(agent1);
        slotManager.recordTick();

        slotManager.assignSlot(agent2);
        slotManager.recordTick();

        slotManager.releaseSlot(agent1);
        slotManager.recordTick();

        List<Agent> running = slotManager.getRunningAgents();
        Assert.assertEquals(1, running.size());
        Assert.assertEquals("Agent2", running.get(0).getId());
    }
}