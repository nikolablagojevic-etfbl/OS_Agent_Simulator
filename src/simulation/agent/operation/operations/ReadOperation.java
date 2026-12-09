package src.simulation.agent.operation.operations;

import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.agent.Agent;
import src.simulation.agent.operation.Operation;
import src.simulation.agent.operation.OperationResult;
import src.vfs.VFS;

public class ReadOperation extends Operation {
    private final String handle;

    public ReadOperation(String handle) {
        this.handle = handle;
    }

    @Override
    public OperationResult execute(Agent agent, VFS vfs, LockManager lockManager, EventLogger logger, int currentTime) {
        String path = agent.getPathForHandle(handle);
        String content = vfs.read(path);

        logger.log(currentTime, String.format("%s READ %s", agent.getId(), handle));
        return OperationResult.COMPLETED;
    }
}