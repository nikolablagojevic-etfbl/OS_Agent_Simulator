package src.simulation;

import src.logger.EventLogger;
import src.simulation.agent.operation.Operation;
import src.simulation.agent.operation.OperationResult;
import src.simulation.agent.Agent;
import src.simulation.agent.AgentState;
import src.vfs.VFS;

import java.util.*;

public class Scheduler {
    // Queue for agents that have not yet arrived in the simulation
    private final PriorityQueue<Agent> futureAgents = new PriorityQueue<>(
            Comparator.comparingInt((Agent a) -> a.getTimeData().getEntryTime())
    );

    // Min-Heap for ready agents: lower priority number = higher priority.
    // Breaks ties using arrival/entry time (FCFS).
    private final PriorityQueue<Agent> readyQueue = new PriorityQueue<>(
            (a, b) -> {
                if (a.getPriority() != b.getPriority()) {
                    return Integer.compare(a.getPriority(), b.getPriority());
                }
                return Integer.compare(a.getTimeData().getEntryTime(), b.getTimeData().getEntryTime());
            }
    );

    // Map of blocked agents waiting for file locks (Key: Agent ID)
    private final Map<String, Agent> blockedAgents = new HashMap<>();

    // Master list of all agents in the simulation (for final statistics)
    private final List<Agent> allAgents = new ArrayList<>();

    private final List<String> executedThisTick = new ArrayList<>();

    public void addAgent(Agent agent) {
        futureAgents.add(agent);
        allAgents.add(agent);
    }

    /**
     * Executes one discrete tick of the scheduling cycle.
     */
    public void tick(int currentTime, SlotManager slotManager, VFS vfs, LockManager lockManager, EventLogger logger) {
        executedThisTick.clear();

        handleArrivals(currentTime, logger);
        handlePreemption(currentTime, slotManager);

        //freeFinishedAgents(slotManager, currentTime);

        fillSlots(currentTime, slotManager, logger);
        //slotManager.recordTick();

        if(currentTime != 0) {
            // 4. Execute One Operation Step for Each Running Agent
            executeRunningAgents(currentTime, slotManager, vfs, lockManager, logger);
        }




        List<String> unblocked = lockManager.getAndClearNewlyUnblockedAgents();
        if (!unblocked.isEmpty()) {
            unblockAgents(unblocked, currentTime);

            fillSlots(currentTime, slotManager, logger);
            //slotManager.recordTick();

            executeRunningAgents(currentTime, slotManager, vfs, lockManager, logger);
        }



        updateTickMetrics();


            slotManager.recordTick();


        freeFinishedAgents(slotManager, currentTime);


    }

    private void handleArrivals(int currentTime, EventLogger logger) {
        while (!futureAgents.isEmpty() && futureAgents.peek().getTimeData().getEntryTime() <= currentTime) {
            Agent agent = futureAgents.poll();
            agent.setState(AgentState.READY, currentTime);
            readyQueue.add(agent);
            logger.log(currentTime, String.format("Agent %s stigao, prioritet=%d", agent.getId(), agent.getPriority()));
        }
    }


    private void handlePreemption(int currentTime, SlotManager slotManager) {
        List<Agent> running = slotManager.getRunningAgents();

        while (!readyQueue.isEmpty() && !running.isEmpty()) {
            Agent highestReady = readyQueue.peek();

            //trazi najpovoljnijeg agenta za pretpraznjenje ako takav postoji
            Agent lowestPreemptibleRunning = running.stream()
                    .filter(agent -> {
                        Operation op = agent.getOperations().peek();
                        return op == null || !op.isInProgress();
                    })
                    .max(Comparator.comparingInt(Agent::getPriority))
                    .orElse(null);

            //ukoliko postoji samo se jedan agent skida sa najnizim prioritetom
            if (lowestPreemptibleRunning != null && highestReady.getPriority() < lowestPreemptibleRunning.getPriority()) {
                slotManager.releaseSlot(lowestPreemptibleRunning);
                lowestPreemptibleRunning.setState(AgentState.READY, currentTime);
                readyQueue.add(lowestPreemptibleRunning);


                running = slotManager.getRunningAgents();

                break;
            } else {
                break;
            }
        }
    }

    private void fillSlots(int currentTime, SlotManager slotManager, EventLogger logger) {
        while (slotManager.hasFreeSlot() && !readyQueue.isEmpty()) {
            Agent agent = readyQueue.poll();
            agent.setState(AgentState.RUNNING, currentTime);
            int slotId = slotManager.assignSlot(agent);
            logger.log(currentTime, String.format("slot_%d <- %s", slotId, agent.getId()));

        }

    }

    private void executeRunningAgents(int currentTime, SlotManager slotManager, VFS vfs, LockManager lockManager, EventLogger logger) {
        List<Agent> running = new ArrayList<>(slotManager.getRunningAgents());

        for (Agent agent : running) {

            if (executedThisTick.contains(agent.getId())) {
                continue;
            }

            executedThisTick.add(agent.getId());

            OperationResult result = agent.executeNextOperation(vfs, lockManager, logger, currentTime);

            if (result == OperationResult.BLOCKED) {
                // Agent cannot proceed; release execution slot and move to blocked state
                slotManager.releaseSlot(agent);
                agent.setState(AgentState.BLOCKED, currentTime);
                blockedAgents.put(agent.getId(), agent);

            }
//            else if (agent.isFinished()) {
//                // Agent finished operations; release slot
//                slotManager.releaseSlot(agent);
//                agent.getTimeData().setEndTime(currentTime);
//            }
        }

    }

    private void freeFinishedAgents(SlotManager slotManager, int currentTime) {
        List<Agent> running = new ArrayList<>(slotManager.getRunningAgents());

        for(Agent agent : running) {
            if (agent.isFinished()) {
                slotManager.releaseSlot(agent);
                agent.getTimeData().setEndTime(currentTime);
            }
        }
    }

    public void unblockAgents(List<String> agentIds, int currentTime) {
        for (String id : agentIds) {
            Agent agent = blockedAgents.remove(id);
            if (agent != null) {
                agent.setState(AgentState.READY, currentTime);
                readyQueue.add(agent);
            }
        }
    }

    private void updateTickMetrics() {
        for (Agent agent : allAgents) {
            agent.onTick();
        }
    }

    public boolean isFinished() {
        return futureAgents.isEmpty()
                && readyQueue.isEmpty()
                && blockedAgents.isEmpty()
                && allAgents.stream().allMatch(Agent::isFinished);
    }

    public List<Agent> getAllAgents() { return allAgents; }
    public Map<String, Agent> getBlockedAgents() { return blockedAgents; }
}