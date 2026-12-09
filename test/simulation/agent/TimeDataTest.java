package simulation.agent;

import org.junit.Assert;
import org.junit.Test;

import src.simulation.agent.TimeData;

public class TimeDataTest {

    @Test
    public void testSingleArgumentConstructorDefaults() {
        TimeData timeData = new TimeData(5);

        Assert.assertEquals(5, timeData.getEntryTime());
        Assert.assertEquals(-1, timeData.getStartTime());
        Assert.assertEquals(-1, timeData.getEndTime());
        Assert.assertEquals(0, timeData.getBlockedTime());
        Assert.assertEquals(0, timeData.getWaitingTime());
    }

    @Test
    public void testAllArgumentsConstructor() {
        TimeData timeData = new TimeData(0, 2, 10, 3, 4);

        Assert.assertEquals(0, timeData.getEntryTime());
        Assert.assertEquals(2, timeData.getStartTime());
        Assert.assertEquals(10, timeData.getEndTime());
        Assert.assertEquals(3, timeData.getBlockedTime());
        Assert.assertEquals(4, timeData.getWaitingTime());
    }

    @Test
    public void testGettersAndSetters() {
        TimeData timeData = new TimeData(0);

        timeData.setEntryTime(1);
        timeData.setStartTime(2);
        timeData.setEndTime(15);
        timeData.setBlockedTime(4);
        timeData.setWaitingTime(5);

        Assert.assertEquals(1, timeData.getEntryTime());
        Assert.assertEquals(2, timeData.getStartTime());
        Assert.assertEquals(15, timeData.getEndTime());
        Assert.assertEquals(4, timeData.getBlockedTime());
        Assert.assertEquals(5, timeData.getWaitingTime());
    }
}