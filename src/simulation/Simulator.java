package src.simulation;

import src.logger.EventLogger;
import src.vfs.VFS;

public class Simulator {
    private final VFS vfs;
    private final LockManager lockManager;
    private final SlotManager slotManager;
    private final Scheduler scheduler;
    private final EventLogger logger;

    private int currentTime;

    public Simulator(VFS vfs, LockManager lockManager, SlotManager slotManager,
                     Scheduler scheduler, EventLogger logger) {
        this.vfs = vfs;
        this.lockManager = lockManager;
        this.slotManager = slotManager;
        this.scheduler = scheduler;
        this.logger = logger;
        this.currentTime = 0;
    }


    public void start() {
        logger.log(currentTime, "Simulacija pokrenuta.");

        while (!scheduler.isFinished()) {


            scheduler.tick(currentTime, slotManager, vfs, lockManager, logger);

            currentTime++;
        }

        logger.log(currentTime, "Simulacija završena.");


        //slotManager.printGanttChart();
    }

    public int getCurrentTime() {
        return currentTime;
    }
}