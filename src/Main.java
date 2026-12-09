package src;

import src.config.JSONParser;
import src.logger.EventLogger;
import src.simulation.LockManager;
import src.simulation.Scheduler;
import src.simulation.Simulator;
import src.simulation.SlotManager;
import src.simulation.agent.Agent;
import src.vfs.VFS;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        EventLogger logger = new EventLogger();
        VFS vfs = new VFS();
        LockManager lockManager = new LockManager();
        Scheduler scheduler = new Scheduler();

        JSONParser jsonParser = new JSONParser();

        Scanner scanner = new Scanner(System.in);

        System.out.println("Unesite naziv konfiguracionog JSON fajla u input/json folderu");
        String fileName = scanner.nextLine();

        try {
            jsonParser.parse("input/json/"+fileName, vfs, scheduler);
        } catch (IOException e) {
            e.printStackTrace();
        }

        int maxSlots = jsonParser.getMaxRunningAgents();
        SlotManager slotManager = new SlotManager(maxSlots);

        Simulator simulator = new Simulator(vfs, lockManager, slotManager, scheduler, logger);
        simulator.start();

        printFinalReport(logger, slotManager, scheduler, lockManager, vfs);
    }

    private static void printFinalReport(EventLogger logger, SlotManager slotManager,
                                         Scheduler scheduler, LockManager lockManager, VFS vfs) {
        System.out.println();

        logger.printLogs();
        System.out.println();

        slotManager.printGanttChart();
        System.out.println();

        System.out.println("=== Završno stanje agenata ===");
        System.out.printf("%-7s %-8s %-7s %-7s %-5s %-7s %-8s %-12s%n",
                "Agent", "Status", "Dolazak", "Početak", "Kraj", "Čekanje", "Blokiran", "Preuzimanja");



        List<Agent> allAgents = scheduler.getAllAgents();
        double totalWaitingTime = 0;
        double totalBlockedTime = 0;

        for (Agent agent : allAgents) {
            String statusText = agent.isFinished() ? "završen" : agent.getState().toString().toLowerCase();
            System.out.printf("%-7s %-8s %-7d %-7d %-5d %-7d %-8d %-12d%n",
                    agent.getId(),
                    statusText,
                    agent.getTimeData().getEntryTime(),
                    agent.getTimeData().getStartTime(),
                    agent.getTimeData().getEndTime(),
                    agent.getTimeData().getWaitingTime(),
                    agent.getTimeData().getBlockedTime(),
                    agent.getPreemptionCount()
            );
            totalWaitingTime += agent.getTimeData().getWaitingTime();
            totalBlockedTime += agent.getTimeData().getBlockedTime();
        }
        System.out.println();

        logger.printRejectedLocks();
        System.out.println();


        System.out.println("=== Završno stanje VFS-a ===");
        vfs.printFiles();
        System.out.println();


        System.out.println("=== Statistika ===");
        System.out.println("Broj spriječenih zastoja: " + logger.getRejectedLocks().size());

        double avgWaiting = allAgents.isEmpty() ? 0 : totalWaitingTime / allAgents.size();
        double avgBlocked = allAgents.isEmpty() ? 0 : totalBlockedTime / allAgents.size();
        System.out.printf("Prosječno vrijeme čekanja: %.2f%n", avgWaiting);
        System.out.printf("Prosječno vrijeme blokiranja: %.2f%n", avgBlocked);
    }
}
