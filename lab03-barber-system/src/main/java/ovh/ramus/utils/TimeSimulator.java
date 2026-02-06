package ovh.ramus.utils;

import ovh.ramus.exceptions.DatabaseException;

import java.time.LocalDateTime;
import java.time.ZoneId;


public class TimeSimulator {
    private static final int TIME_ACCELERATION = 15; // multiplier for every second
    private static final LocalDateTime BASE_TIME = LocalDateTime.of(2025, 11, 13, 9, 0, 0);
    private static final long START_TIMESTAMP = BASE_TIME.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();


    public LocalDateTime getCurrentTime() throws DatabaseException {
        // Calculate elapsed real time since start reference
        long currentTimestamp = System.currentTimeMillis();
        long elapsedSeconds = (currentTimestamp - START_TIMESTAMP) / 1000;

        // Apply time acceleration
        long simulatedSeconds = elapsedSeconds * TIME_ACCELERATION;

        // Start from base time and add simulated seconds
        return BASE_TIME.plusSeconds(simulatedSeconds);
    }
}
