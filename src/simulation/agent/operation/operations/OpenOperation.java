package src.simulation.agent.operation.operations;

import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.agent.Agent;
import src.simulation.agent.operation.Operation;
import src.simulation.agent.operation.OperationResult;
import src.vfs.VFS;

import java.util.List;

public class OpenOperation extends Operation {
    private final String path;
    private final String mode;
    private final String handle;

    public OpenOperation(String path, String mode, String handle) {
        this.path = path;
        this.mode = mode;
        this.handle = handle;
    }

    @Override
    public OperationResult execute(Agent agent, VFS vfs, LockManager lockManager, EventLogger logger, int currentTime) {
        //detekcija ciklusa
        List<String> cycle = lockManager.detectCyclePath(agent.getId(), path, mode);
        if (!cycle.isEmpty()) {
            String cycleString = String.join(" -> ", cycle);

            logger.log(currentTime, String.format("%s OPEN %s %s as %s -> odbijeno, nastao bi ciklus %s",
                    agent.getId(), path, mode, handle, cycleString));

            logger.logRejectedLock(currentTime, String.format("%s nije dobio zaključavanje nad %s zbog ciklusa %s",
                    agent.getId(), path, cycleString));

            return OperationResult.CYCLE_REJECTED;
        }

        //zakljucavanje datoteke
        boolean acquired = lockManager.acquireLock(agent.getId(), path, mode);

        if (acquired) {
            agent.registerHandle(handle, path);
            logger.log(currentTime, String.format("%s OPEN %s %s as %s -> zaključano",
                    agent.getId(), path, mode, handle));
            return OperationResult.COMPLETED;
        } else {
            logger.log(currentTime, String.format("%s OPEN %s %s as %s -> blokiran",
                    agent.getId(), path, mode, handle));
            return OperationResult.BLOCKED;
        }
    }
}