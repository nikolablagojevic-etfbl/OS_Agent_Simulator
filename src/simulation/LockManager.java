package src.simulation;

import java.util.*;

public class LockManager {

    public enum LockType { READ, WRITE }

    public static class LockRequest {
        public String agentId;
        public LockType type;

        public LockRequest(String agentId, LockType type) {
            this.agentId = agentId;
            this.type = type;
        }
    }

    public static class LockState {
        public Set<String> activeReaders = new HashSet<>();
        public String activeWriter = null;
        public LinkedList<LockRequest> waitQueue = new LinkedList<>();

        public boolean isFree() {
            return activeReaders.isEmpty() && activeWriter == null;
        }
    }

    private final Map<String, LockState> fileLocks = new HashMap<>();
    private final List<String> newlyUnblockedAgents = new ArrayList<>();

    public List<String> getAndClearNewlyUnblockedAgents() {
        List<String> list = new ArrayList<>(newlyUnblockedAgents);
        newlyUnblockedAgents.clear();
        return list;
    }

    /**
     * Checks if adding this lock request would create a wait-for cycle (deadlock).
     */
    public boolean wouldCauseCycle(String agentId, String path, String mode) {
        return !detectCyclePath(agentId, path, mode).isEmpty();
    }

    /**
     * Detects a wait-for cycle and returns the exact list of agent IDs involved in the cycle path.
     */
    public List<String> detectCyclePath(String agentId, String path, String mode) {
        LockType reqType = mode.equals("read") ? LockType.READ : LockType.WRITE;
        LockState state = fileLocks.getOrDefault(path, new LockState());

        // If the lock can be granted immediately, it won't block and won't cause a cycle.
        if (isLockable(state, reqType, agentId)) {
            return Collections.emptyList();
        }

        // 1. Build the Wait-For Graph (Adjacency List)
        Map<String, List<String>> graph = new HashMap<>();

        // Add existing wait dependencies across all files
        for (LockState ls : fileLocks.values()) {
            for (LockRequest waitReq : ls.waitQueue) {
                addDependencies(graph, waitReq.agentId, ls);
            }
        }

        // 2. Add the hypothetical dependency for this new request
        addDependencies(graph, agentId, state);

        // 3. Find and return the cycle path using DFS with path tracking
        return findCyclePath(graph);
    }

    private void addDependencies(Map<String, List<String>> graph, String waitingAgent, LockState state) {
        graph.putIfAbsent(waitingAgent, new ArrayList<>());
        if (state.activeWriter != null) {
            graph.get(waitingAgent).add(state.activeWriter);
        }
        for (String reader : state.activeReaders) {
            graph.get(waitingAgent).add(reader);
        }
    }


    public boolean acquireLock(String agentId, String path, String mode) {
        LockType type = mode.equals("read") ? LockType.READ : LockType.WRITE;
        LockState state = fileLocks.computeIfAbsent(path, k -> new LockState());

        if (isLockable(state, type, agentId)) {
            grantLock(state, agentId, type);
            return true; // Lock acquired
        } else {
            state.waitQueue.add(new LockRequest(agentId, type));
            return false; // Agent blocked
        }
    }


    public List<String> releaseLock(String agentId, String path) {
        List<String> wokenAgents = new ArrayList<>();
        LockState state = fileLocks.get(path);
        if (state == null) return wokenAgents;

        state.activeReaders.remove(agentId);
        if (agentId.equals(state.activeWriter)) {
            state.activeWriter = null;
        }

        // Promovisati sve one koji cekaju ako je fajl kompletno otljucan
        if (state.isFree() && !state.waitQueue.isEmpty()) {
            LockRequest nextReq = state.waitQueue.peek();

            if (nextReq.type == LockType.WRITE) {
                // aktivirati sljedeceg agenta sa WRITE zahtjevom
                state.waitQueue.poll();
                grantLock(state, nextReq.agentId, LockType.WRITE);
                wokenAgents.add(nextReq.agentId);
                newlyUnblockedAgents.add(nextReq.agentId);
            } else {
                // aktivirati sve reader-e dok ne dodjemo do write agenta
                while (!state.waitQueue.isEmpty() && state.waitQueue.peek().type == LockType.READ) {
                    LockRequest readReq = state.waitQueue.poll();
                    grantLock(state, readReq.agentId, LockType.READ);
                    wokenAgents.add(readReq.agentId);
                    newlyUnblockedAgents.add(readReq.agentId);
                }
            }
        }
        return wokenAgents;
    }

    private boolean isLockable(LockState state, LockType type, String agentId) {

        if (agentId.equals(state.activeWriter)) return true;

        if (state.activeWriter != null) return false;

        if (type == LockType.READ) {
            // To prevent writer starvation, block new readers if a writer is waiting
            boolean writerWaiting = state.waitQueue.stream().anyMatch(r -> r.type == LockType.WRITE);
            return !writerWaiting;
        } else { // WRITE
            return state.activeReaders.isEmpty();
        }
    }

    private void grantLock(LockState state, String agentId, LockType type) {
        if (type == LockType.READ) {
            state.activeReaders.add(agentId);
        } else {
            state.activeWriter = agentId;
        }
    }

    // --- Cycle Path Detection (DFS with Traversal Stack) ---

    private List<String> findCyclePath(Map<String, List<String>> graph) {
        Map<String, Integer> visited = new HashMap<>(); // 0 = unvisited, 1 = visiting, 2 = visited
        List<String> currentPath = new ArrayList<>();

        for (String node : graph.keySet()) {
            if (visited.getOrDefault(node, 0) == 0) {
                List<String> cycle = dfsPath(node, graph, visited, currentPath);
                if (!cycle.isEmpty()) {
                    return cycle;
                }
            }
        }
        return Collections.emptyList();
    }

    private List<String> dfsPath(String node, Map<String, List<String>> graph,
                                 Map<String, Integer> visited, List<String> currentPath) {
        visited.put(node, 1);
        currentPath.add(node);

        for (String neighbor : graph.getOrDefault(node, Collections.emptyList())) {
            int state = visited.getOrDefault(neighbor, 0);

            if (state == 1) {
                // Found back-edge! Extract the cycle slice from the path stack
                int startIndex = currentPath.indexOf(neighbor);
                List<String> cycleSlice = new ArrayList<>(currentPath.subList(startIndex, currentPath.size()));
                cycleSlice.add(neighbor); // Close the loop (e.g. A1 -> A2 -> A1)
                return cycleSlice;
            }

            if (state == 0) {
                List<String> subCycle = dfsPath(neighbor, graph, visited, currentPath);
                if (!subCycle.isEmpty()) {
                    return subCycle;
                }
            }
        }

        currentPath.remove(currentPath.size() - 1);
        visited.put(node, 2);
        return Collections.emptyList();
    }
}