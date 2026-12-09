package src.simulation.agent.operation.operations;

import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.agent.Agent;
import src.simulation.agent.operation.Operation;
import src.simulation.agent.operation.OperationResult;
import src.vfs.VFS;

import java.util.List;

public class CloseOperation extends Operation {
    private final String handle;

    public CloseOperation(String handle) {
        this.handle = handle;
    }

    @Override
    public OperationResult execute(Agent agent, VFS vfs, LockManager lockManager, EventLogger logger, int currentTime) {
        String path = agent.getPathForHandle(handle);

        List<String> unblockedAgents = lockManager.releaseLock(agent.getId(), path);
        agent.unregisterHandle(handle);

        logger.log(currentTime, String.format("%s CLOSE %s", agent.getId(), handle));
        return OperationResult.COMPLETED;
    }
}