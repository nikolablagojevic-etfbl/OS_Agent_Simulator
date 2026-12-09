package src.simulation.agent;

import src.config.AgentOperationParser;
import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.agent.operation.Operation;
import src.simulation.agent.operation.OperationResult;
import src.vfs.VFS;
import src.simulation.agent.operation.operations.CloseOperation;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;

public class Agent {
    private String id;
    private TimeData timeData;
    private int priority;
    private Queue<Operation> operations = new LinkedList<>();
    private int currOperationIndex = 0;
    private String programPath;

    private AgentState state = AgentState.NOT_ARRIVED;
    private int preemptionCount = 0;

    // mapping handles to filePaths
    private final Map<String, String> handleMap = new HashMap<>();

    public Agent(String id, int priority, int arrivalTime, String programPath) {
        this.id = id;
        this.timeData = new TimeData(arrivalTime);
        this.priority = priority;
        this.programPath = programPath;
    }


    public void initOperations() {
        try {
            AgentOperationParser.loadAgentOperations(this.programPath, this.operations);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public OperationResult executeNextOperation(VFS vfs, LockManager lockManager, EventLogger logger, int currentTime) {
        if (isFinished() || operations.isEmpty()) {
            return OperationResult.COMPLETED;
        }

        if (timeData.getStartTime() == -1) {
            timeData.setStartTime(currentTime);
        }

        Operation currentOp = operations.peek();
        OperationResult result = currentOp.execute(this, vfs, lockManager, logger, currentTime);

        if (result == OperationResult.COMPLETED || result == OperationResult.CYCLE_REJECTED) {
            operations.poll();
            currOperationIndex++;

            if (currentOp instanceof CloseOperation) {
                while (!operations.isEmpty() && operations.peek() instanceof CloseOperation) {
                    Operation nextClose = operations.poll();
                    nextClose.execute(this, vfs, lockManager, logger, currentTime);
                    currOperationIndex++;
                }
            }

            if (operations.isEmpty()) {
                setState(AgentState.FINISHED, currentTime);
            }
        }

        return result;
    }

    public void onTick() {
        if (state == AgentState.READY) {
            timeData.setWaitingTime(timeData.getWaitingTime() + 1);
        } else if (state == AgentState.BLOCKED) {
            timeData.setBlockedTime(timeData.getBlockedTime() + 1);
        }
    }

    public void setState(AgentState newState, int currentTime) {
        if (this.state == AgentState.RUNNING && newState == AgentState.READY) {
            preemptionCount++;
        }
        if (newState == AgentState.FINISHED && timeData.getEndTime() == -1) {
            timeData.setEndTime(currentTime);
        }
        this.state = newState;
    }

    public void registerHandle(String handle, String vfsPath) {
        handleMap.put(handle, vfsPath);
    }

    public void unregisterHandle(String handle) {
        handleMap.remove(handle);
    }

    public String getPathForHandle(String handle) {
        String path = handleMap.get(handle);
        if (path == null) {
            throw new IllegalStateException(String.format("Agent %s attempted to access unmapped handle '%s'", id, handle));
        }
        return path;
    }

    public boolean isFinished() {
        return state == AgentState.FINISHED || (operations.isEmpty() && currOperationIndex > 0);
    }

    public int compareByArrivalTime(Agent other) {
        return this.timeData.getEntryTime() - other.getTimeData().getEntryTime();
    }

    public int compareByPriority(Agent other) {
        return this.priority - other.getPriority();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public TimeData getTimeData() { return timeData; }
    public void setTimeData(TimeData timeData) { this.timeData = timeData; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public Queue<Operation> getOperations() { return operations; }
    public void setOperations(Queue<Operation> operations) { this.operations = operations; }

    public int getCurrOperationIndex() { return currOperationIndex; }
    public void setCurrOperationIndex(int currOperationIndex) { this.currOperationIndex = currOperationIndex; }

    public String getProgramPath() { return programPath; }
    public void setProgramPath(String programPath) { this.programPath = programPath; }

    public AgentState getState() { return state; }
    public int getPreemptionCount() { return preemptionCount; }
}
