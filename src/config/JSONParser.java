package src.config;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

import src.simulation.Scheduler;
import src.vfs.Mount;
import src.simulation.agent.Agent;
import src.vfs.VFS;

public class JSONParser {

    private int maxRunningAgents;

    public void setMaxRunningAgents(int maxRunningAgents) {
        this.maxRunningAgents = maxRunningAgents;
    }

    public int getMaxRunningAgents() {
        return maxRunningAgents;
    }


    public void parse(String filePath, VFS vfs, Scheduler scheduler) throws IOException {
        String jsonContent = readFileContent(filePath);


        this.maxRunningAgents = parseMaxRunningAgents(jsonContent);

        parseMounts(jsonContent, vfs);

        parseAgents(jsonContent, scheduler);
    }


    private String readFileContent(String filePath) throws IOException {
        StringBuilder builder = new StringBuilder();
        BufferedReader reader = new BufferedReader(new FileReader(filePath));
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        } finally {
            reader.close();
        }
        return builder.toString();
    }

    private int parseMaxRunningAgents(String json) {
        String key = "\"max_running_agents\"";
        int keyIndex = json.indexOf(key);
        if (keyIndex == -1) return 0;

        int colonIndex = json.indexOf(":", keyIndex + key.length());
        int start = colonIndex + 1;
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
            start++;
        }
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) {
            end++;
        }
        return Integer.parseInt(json.substring(start, end).trim());
    }

    private void parseMounts(String json, VFS vfs) {
        int mountsIndex = json.indexOf("\"mounts\"");
        if (mountsIndex == -1) return;

        int arrayStart = json.indexOf("[", mountsIndex);
        int arrayEnd = json.indexOf("]", arrayStart);
        String arrayContent = json.substring(arrayStart + 1, arrayEnd);

        List<String> objectBlocks = extractObjectBlocks(arrayContent);
        for (int i = 0; i < objectBlocks.size(); i++) {
            String block = objectBlocks.get(i);

            String source = getStringValue(block, "source");
            String target = getStringValue(block, "target");
            String mode = getStringValue(block, "mode");

            vfs.mount(source, target, mode);
        }
    }

    private void parseAgents(String json, Scheduler scheduler) {
        int agentsIndex = json.indexOf("\"agents\"");
        if (agentsIndex == -1) return;

        int arrayStart = json.indexOf("[", agentsIndex);
        int arrayEnd = json.indexOf("]", arrayStart);
        String arrayContent = json.substring(arrayStart + 1, arrayEnd);

        List<String> objectBlocks = extractObjectBlocks(arrayContent);
        for (int i = 0; i < objectBlocks.size(); i++) {
            String block = objectBlocks.get(i);

            String name = getStringValue(block, "name");
            int arrival = getIntValue(block, "arrival");
            int priority = getIntValue(block, "priority");
            String program = getStringValue(block, "program");


            Agent agent = new Agent(name, priority, arrival, program);
            agent.initOperations();
            scheduler.addAgent(agent);
        }
    }

    private List<String> extractObjectBlocks(String content) {
        List<String> blocks = new ArrayList<String>();
        int depth = 0;
        int start = -1;

        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (c == '{') {
                if (depth == 0) {
                    start = i;
                }
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && start != -1) {
                    blocks.add(content.substring(start, i + 1));
                    start = -1;
                }
            }
        }
        return blocks;
    }

    private String getStringValue(String block, String key) {
        String searchKey = "\"" + key + "\"";
        int keyIndex = block.indexOf(searchKey);
        if (keyIndex == -1) return "";

        int colonIndex = block.indexOf(":", keyIndex + searchKey.length());
        int startQuote = block.indexOf("\"", colonIndex);
        int endQuote = block.indexOf("\"", startQuote + 1);

        return block.substring(startQuote + 1, endQuote);
    }

    private int getIntValue(String block, String key) {
        String searchKey = "\"" + key + "\"";
        int keyIndex = block.indexOf(searchKey);
        if (keyIndex == -1) return 0;

        int colonIndex = block.indexOf(":", keyIndex + searchKey.length());
        int start = colonIndex + 1;

        while (start < block.length() && (Character.isWhitespace(block.charAt(start)))) {
            start++;
        }

        int end = start;
        while (end < block.length() && (Character.isDigit(block.charAt(end)) || block.charAt(end) == '-')) {
            end++;
        }

        return Integer.parseInt(block.substring(start, end).trim());
    }




}
