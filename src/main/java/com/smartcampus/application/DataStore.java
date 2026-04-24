package com.smartcampus.application;

import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DataStore {

    private static final DataStore INSTANCE = new DataStore();

    // Thread-safe collections for all entities
    private final Map<String, Room>          rooms          = new ConcurrentHashMap<>();
    private final Map<String, Sensor>        sensors        = new ConcurrentHashMap<>();
    private final Map<String, List<SensorReading>> sensorReadings = new ConcurrentHashMap<>();

    private DataStore() {
        seedData();
    }

    public static DataStore getInstance() {
        return INSTANCE;
    }

    // -----------------------------------------------------------------------
    // Seed data — pre-populate the store so the API is usable on first launch
    // -----------------------------------------------------------------------
    private void seedData() {

        // Rooms
        Room r1 = new Room("LIB-301",  "Library",  40);
        Room r2 = new Room("LAB-102",  "Science Lab",  25);
        Room r3 = new Room("HALL-01",  "Lecture Hall",    200); 
        rooms.put(r1.getId(), r1);
        rooms.put(r2.getId(), r2);
        rooms.put(r3.getId(), r3);

        // Sensors
        Sensor s1 = new Sensor("TEMP-001", "Temperature", "ACTIVE",      22.5, "LIB-301");
        Sensor s2 = new Sensor("CO2-001",  "CO2",         "ACTIVE",     450.0, "LIB-301");
        Sensor s3 = new Sensor("OCC-001",  "Occupancy",   "MAINTENANCE",  0.0, "LAB-102");
        sensors.put(s1.getId(), s1);
        sensors.put(s2.getId(), s2);
        sensors.put(s3.getId(), s3);

        // Link sensors to their rooms
        r1.getSensorIds().add(s1.getId());
        r1.getSensorIds().add(s2.getId());
        r2.getSensorIds().add(s3.getId());

        // Seed some historical readings
        List<SensorReading> readings1 = new ArrayList<>();
        readings1.add(new SensorReading(21.0));
        readings1.add(new SensorReading(22.5));
        sensorReadings.put(s1.getId(), readings1);
        sensorReadings.put(s2.getId(), new ArrayList<>(Collections.singletonList(new SensorReading(450.0))));
        sensorReadings.put(s3.getId(), new ArrayList<>());
    }

    // -----------------------------------------------------------------------
    // Accessors
    // -----------------------------------------------------------------------
    public Map<String, Room>   getRooms()   { return rooms; }
    public Map<String, Sensor> getSensors() { return sensors; }

    public List<SensorReading> getReadingsForSensor(String sensorId) {
        return sensorReadings.computeIfAbsent(sensorId, k -> new ArrayList<>());
    }

    public void addReading(String sensorId, SensorReading reading) {
        getReadingsForSensor(sensorId).add(reading);
    }
}
