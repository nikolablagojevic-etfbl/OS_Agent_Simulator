package src.simulation.agent.operation.operations;

import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.agent.Agent;
import src.simulation.agent.operation.Operation;
import src.simulation.agent.operation.OperationResult;
import src.vfs.VFS;
import src.vfs.exceptions.ReadOnlyException;

public class AppendOperation extends Operation {
    private final String handle;
    private final String appendContent;

    public AppendOperation(String handle, String appendContent) {
        this.handle = handle;
        this.appendContent = appendContent;
    }

    @Override
    public OperationResult execute(Agent agent, VFS vfs, LockManager lockManager, EventLogger logger, int currentTime) {
        String path = agent.getPathForHandle(handle);
        try {
            vfs.append(path, appendContent);
            logger.log(currentTime, String.format("%s APPEND %s \"%s\"", agent.getId(), handle, appendContent));
            return OperationResult.COMPLETED;
        } catch (ReadOnlyException e) {
            logger.log(currentTime, String.format("Greška: Dopisivanje na RO putanju %s", path));
            return OperationResult.COMPLETED;
        }
    }
}