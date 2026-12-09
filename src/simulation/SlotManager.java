package src.simulation;

import src.simulation.agent.Agent;

import java.util.*;

public class SlotManager {
    private final int maxSlots;
    private final Agent[] slots;

    //za svaki slot cuva stanje slota po svakom ticku
    private final Map<Integer, List<String>> slotTimeline = new HashMap<>();

    public SlotManager(int maxSlots) {
        this.maxSlots = maxSlots;
        this.slots = new Agent[maxSlots];

        for (int i = 1; i <= maxSlots; i++) {
            slotTimeline.put(i, new ArrayList<>());
        }
    }

    public boolean hasFreeSlot() {
        for (int i = 0; i < maxSlots; i++) {
            if (slots[i] == null) {
                return true;
            }
        }
        return false;
    }

    public int assignSlot(Agent agent) {
        for (int i = 0; i < maxSlots; i++) {
            if (slots[i] == null) {
                slots[i] = agent;
                return i + 1;
            }
        }
        return -1;
    }

    public boolean releaseSlot(Agent agent) {
        for (int i = 0; i < maxSlots; i++) {
            if (slots[i] != null && slots[i].getId().equals(agent.getId())) {
                slots[i] = null;
                return true;
            }
        }
        return false;
    }

    public int getSlotForAgent(Agent agent) {
        for (int i = 0; i < maxSlots; i++) {
            if (slots[i] != null && slots[i].getId().equals(agent.getId())) {
                return i + 1;
            }
        }
        return -1;
    }

    public List<Agent> getRunningAgents() {
        List<Agent> running = new ArrayList<>();
        for (Agent agent : slots) {
            if (agent != null) {
                running.add(agent);
            }
        }
        return running;
    }

    public void recordTick() {
        for (int i = 0; i < maxSlots; i++) {
            int slotNumber = i + 1;
            String occupant = (slots[i] != null) ? slots[i].getId() : "idle";
            slotTimeline.get(slotNumber).add(occupant);
        }
    }

    public void printGanttChart() {
        System.out.println("=== Gantova karta ===");

        for (int i = 1; i <= maxSlots; i++) {
            List<String> history = slotTimeline.get(i);
            if (history.isEmpty()) {
                System.out.printf("slot_%d: prazno%n", i);
                continue;
            }

            List<String> segments = new ArrayList<>();
            String currentOccupant = history.get(0);
            int startTime = 0;

            for (int t = 1; t < history.size(); t++) {
                String occupantAtT = history.get(t);
                if (!occupantAtT.equals(currentOccupant)) {
                    segments.add(String.format("[%d,%d] %s", startTime, t, currentOccupant));
                    currentOccupant = occupantAtT;
                    startTime = t;
                }
            }

            segments.add(String.format("[%d,%d] %s", startTime, history.size(), currentOccupant));

            System.out.printf("slot_%d: %s%n", i, String.join(" | ", segments));
        }
    }

    public int getMaxSlots() { return maxSlots; }
    public Agent[] getSlots() { return slots; }
}