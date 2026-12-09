package parsers;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import src.config.AgentOperationParser;
import src.simulation.agent.operation.Operation;
import src.simulation.agent.operation.operations.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedList;
import java.util.Queue;

public class AgentOperationParserTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    private Queue<Operation> operationsQueue;

    @Before
    public void setUp() {
        operationsQueue = new LinkedList<>();
    }

    @Test
    public void testLoadAgentOperations_AllValidOperations() throws IOException {
        File configFile = tempFolder.newFile("agent.txt");
        FileWriter writer = new FileWriter(configFile);
        writer.write("THINK 50\n");
        writer.write("OPEN /nekifolder/ rw as h1\n");
        writer.write("READ h1\n");
        writer.write("WRITE h1 \"ispis\"\n");
        writer.write("APPEND h1 \" append\"\n");
        writer.write("CLOSE h1\n");
        writer.close();

        AgentOperationParser.loadAgentOperations(configFile.getAbsolutePath(), operationsQueue);

        Assert.assertEquals(6, operationsQueue.size());
        Assert.assertTrue(operationsQueue.poll() instanceof ThinkOperation);
        Assert.assertTrue(operationsQueue.poll() instanceof OpenOperation);
        Assert.assertTrue(operationsQueue.poll() instanceof ReadOperation);
        Assert.assertTrue(operationsQueue.poll() instanceof WriteOperation);
        Assert.assertTrue(operationsQueue.poll() instanceof AppendOperation);
        Assert.assertTrue(operationsQueue.poll() instanceof CloseOperation);
    }

    @Test
    public void testLoadAgentOperations_IgnoresCommentsAndEmptyLines() throws IOException {
        File configFile = tempFolder.newFile("comments.txt");
        FileWriter writer = new FileWriter(configFile);
        writer.write("# This is a full line comment\n");
        writer.write("   \n");
        writer.write("// Another comment style\n");
        writer.write("THINK 100\n");
        writer.write("\n");
        writer.close();

        AgentOperationParser.loadAgentOperations(configFile.getAbsolutePath(), operationsQueue);

        Assert.assertEquals(1, operationsQueue.size());
        Assert.assertTrue(operationsQueue.peek() instanceof ThinkOperation);
    }

    @Test
    public void testLoadAgentOperations_CaseInsensitiveCommands() throws IOException {
        File configFile = tempFolder.newFile("lowercase.txt");
        FileWriter writer = new FileWriter(configFile);
        writer.write("think 10\n");
        writer.write("close h1\n");
        writer.close();

        AgentOperationParser.loadAgentOperations(configFile.getAbsolutePath(), operationsQueue);

        Assert.assertEquals(2, operationsQueue.size());
        Assert.assertTrue(operationsQueue.poll() instanceof ThinkOperation);
        Assert.assertTrue(operationsQueue.poll() instanceof CloseOperation);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLoadAgentOperations_UnknownCommandThrowsException() throws IOException {
        File configFile = tempFolder.newFile("invalid_cmd.txt");
        FileWriter writer = new FileWriter(configFile);
        writer.write("EXECUTE program.bin\n");
        writer.close();

        AgentOperationParser.loadAgentOperations(configFile.getAbsolutePath(), operationsQueue);
    }

    @Test(expected = IOException.class)
    public void testLoadAgentOperations_FileNotFoundThrowsIOException() throws IOException {
        AgentOperationParser.loadAgentOperations("non_existent_file.txt", operationsQueue);
    }
}