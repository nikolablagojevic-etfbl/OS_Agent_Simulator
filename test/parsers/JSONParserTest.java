package parsers;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import src.config.JSONParser;
import src.simulation.Scheduler;
import src.vfs.VFS;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class JSONParserTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    private JSONParser jsonParser;
    private VFS vfs;
    private Scheduler scheduler;

    @Before
    public void setUp() {
        jsonParser = new JSONParser();
        vfs = new VFS();
        scheduler = new Scheduler();
    }

    @Test
    public void testSetAndGetMaxRunningAgents() {
        jsonParser.setMaxRunningAgents(5);
        Assert.assertEquals(5, jsonParser.getMaxRunningAgents());
    }

    @Test
    public void testParse_ValidJson() throws IOException {
        File dummyProgram = tempFolder.newFile("a1.txt");

        File jsonFile = tempFolder.newFile("config.json");
        FileWriter writer = new FileWriter(jsonFile);
        writer.write("{\n");
        writer.write("  \"max_running_agents\": 3,\n");
        writer.write("  \"mounts\": [\n");
        writer.write("    { \"source\": \"work\", \"shared\": \"/\", \"mode\": \"rw\" }\n");
        writer.write("  ],\n");
        writer.write("  \"agents\": [\n");
        writer.write("    { \"name\": \"A1\", \"arrival\": 0, \"priority\": 1, \"program\": \""
                + dummyProgram.getAbsolutePath().replace("\\", "/") + "\" }\n");
        writer.write("  ]\n");
        writer.write("}\n");
        writer.close();

        jsonParser.parse(jsonFile.getAbsolutePath(), vfs, scheduler);

        Assert.assertEquals(3, jsonParser.getMaxRunningAgents());
    }

    @Test
    public void testParse_MissingFieldsReturnsDefaults() throws IOException {
        File jsonFile = tempFolder.newFile("incomplete.json");
        FileWriter writer = new FileWriter(jsonFile);
        writer.write("{}");
        writer.close();

        jsonParser.parse(jsonFile.getAbsolutePath(), vfs, scheduler);

        Assert.assertEquals(0, jsonParser.getMaxRunningAgents());
    }

    @Test(expected = IOException.class)
    public void testParse_FileNotFoundThrowsException() throws IOException {
        jsonParser.parse("non_existent_config.json", vfs, scheduler);
    }
}