//package src.simulation.agent.operation;
//
//import src.logger.EventLogger;
//import src.simulation.LockManager;
//import src.simulation.agent.Agent;
//import src.vfs.VFS;
//
//public abstract class Operation {
//    public abstract OperationResult execute(
//            Agent agent,
//            VFS vfs,
//            LockManager lockManager,
//            EventLogger logger,
//            int currentTime
//    );
//}

package src.simulation.agent.operation;

import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.agent.Agent;
import src.vfs.VFS;

public abstract class Operation {
    protected boolean started = false;
    protected boolean finished = false;

    public boolean isInProgress() {
        return started && !finished;
    }

    public abstract OperationResult execute(
            Agent agent,
            VFS vfs,
            LockManager lockManager,
            EventLogger logger,
            int currentTime
    );
}
