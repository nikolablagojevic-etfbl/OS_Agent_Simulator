package src.simulation.agent.operation.operations;

import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.agent.Agent;
import src.simulation.agent.operation.Operation;
import src.simulation.agent.operation.OperationResult;
import src.vfs.VFS;

public class ThinkOperation extends Operation {
    private int duration;
    private int remainingTicks;
    private boolean initialized = false;

    public ThinkOperation(int duration) {
        this.duration = duration;
        this.remainingTicks = duration;
    }

    @Override
    public OperationResult execute(Agent agent, VFS vfs, LockManager lockManager, EventLogger logger, int currentTime) {
        if (!initialized) {
            started = true;
            remainingTicks = duration;
            initialized = true;
            logger.log(currentTime, String.format("%s THINK %s", agent.getId(), duration));
        }

        remainingTicks--;

        if (remainingTicks == 0) {
            finished = true;
            return OperationResult.COMPLETED;
        }


        return OperationResult.IN_PROGRESS;
    }
}