package src.config;

import src.simulation.agent.operation.Operation;
import src.simulation.agent.operation.operations.*;


import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Queue;

public class AgentOperationParser {

    // nema potrebe da se ova klasa instancijra kad je jedina javna metoda staticka
    private AgentOperationParser() {}


    public static void loadAgentOperations(String programPath, Queue<Operation> operationsQueue) throws IOException {
        File file = new File(programPath);

        BufferedReader reader = new BufferedReader(new FileReader(file));
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                // preskoci linije i komentare
                if (line.isEmpty() || line.startsWith("#") || line.startsWith("//")) {
                    continue;
                }

                Operation op = parseLine(line);
                operationsQueue.offer(op);
            }
        } finally {
            reader.close();
        }
    }

    private static Operation parseLine(String line) {
        String[] tokens = line.trim().split("\\s+");
        String command = tokens[0].toUpperCase();

        switch (command) {
            case "THINK":
                int duration = Integer.parseInt(tokens[1]);
                return new ThinkOperation(duration);

            case "OPEN":
                String path = tokens[1];
                String mode = tokens[2];
                String handle = tokens[4];
                return new OpenOperation(path, mode, handle);

            case "READ":
                return new ReadOperation(tokens[1]);

            case "WRITE":
                return new WriteOperation(tokens[1], extractData(tokens, 2));

            case "APPEND":
                return new AppendOperation(tokens[1], extractData(tokens, 2));

            case "CLOSE":
                return new CloseOperation(tokens[1]);
            default:
                throw new IllegalArgumentException("Unknown operation: " + command);
        }
    }

    private static String extractData(String[] tokens, int startIndex) {
        StringBuilder sb = new StringBuilder();
        for (int i = startIndex; i < tokens.length; i++) {
            sb.append(tokens[i]).append(i == tokens.length - 1 ? "" : " ");
        }
        return sb.toString().replace("\"", "");
    }
}
