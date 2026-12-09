package logger;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import src.logger.EventLogger;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

public class EventLoggerTest {

    private EventLogger logger;

    @Before
    public void setUp() {
        logger = new EventLogger();
    }

    @Test
    public void testLog_FormatsAndStoresEvent() {
        logger.log(10, "Slot_1 -> A1");

        List<String> logs = logger.getEventLogs();
        Assert.assertEquals(1, logs.size());
        Assert.assertEquals("[10] Slot_1 -> A1", logs.get(0));
    }

    @Test
    public void testLogRejectedLock_FormatsAndStoresRejectedLock() {
        logger.logRejectedLock(15, "Blokiran, ceka A2");

        List<String> rejected = logger.getRejectedLocks();
        Assert.assertEquals(1, rejected.size());
        Assert.assertEquals("[15] Blokiran, ceka A2", rejected.get(0));
    }

    @Test
    public void testPrintLogs_OutputsToConsole() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            logger.log(5, "Test event");
            logger.printLogs();

            String expectedOutput = "=== Dnevnik događaja ===" + System.lineSeparator()
                    + "[5] Test event" + System.lineSeparator();
            Assert.assertEquals(expectedOutput, outContent.toString());
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testPrintRejectedLocks_EmptyList() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            logger.printRejectedLocks();

            String expectedOutput = "=== Odbijena zaključavanja ===" + System.lineSeparator()
                    + "Nema odbijenih zaključavanja." + System.lineSeparator();
            Assert.assertEquals(expectedOutput, outContent.toString());
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testPrintRejectedLocks_WithElements() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            logger.logRejectedLock(12, "Blokiran -> A1");
            logger.printRejectedLocks();

            String expectedOutput = "=== Odbijena zaključavanja ===" + System.lineSeparator()
                    + "[12] Blokiran -> A1" + System.lineSeparator();
            Assert.assertEquals(expectedOutput, outContent.toString());
        } finally {
            System.setOut(originalOut);
        }
    }
}
