package src.simulation.agent.operation.operations;

import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.agent.Agent;
import src.simulation.agent.operation.Operation;
import src.simulation.agent.operation.OperationResult;
import src.vfs.VFS;
import src.vfs.exceptions.ReadOnlyException;

public class WriteOperation extends Operation {
    private final String handle;
    private final String newContent;

    public WriteOperation(String handle, String data) {
        this.handle = handle;
        this.newContent = data;
    }

    @Override
    public OperationResult execute(Agent agent, VFS vfs, LockManager lockManager, EventLogger logger, int currentTime) {
        String path = agent.getPathForHandle(handle);
        try {
            vfs.write(path, newContent);
            logger.log(currentTime, String.format("%s WRITE %s \"%s\"", agent.getId(), handle, newContent));
            return OperationResult.COMPLETED;
        } catch (ReadOnlyException e) {
            logger.log(currentTime, String.format("Greška: Upis na RO putanju %s", path));
            return OperationResult.COMPLETED;
        }
    }
}
