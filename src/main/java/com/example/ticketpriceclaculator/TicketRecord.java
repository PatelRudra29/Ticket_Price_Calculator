package com.example.ticketpriceclaculator;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "ticket_records")
public class TicketRecord {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String passengerName;
    private int age;
    private String transportMode;
    private String ticketType;
    private String fromDest;
    private String toDest;
    private double price;
    private long timestamp;

    public TicketRecord(String passengerName, int age, String transportMode, String ticketType, 
                        String fromDest, String toDest, double price, long timestamp) {
        this.passengerName = passengerName;
        this.age = age;
        this.transportMode = transportMode;
        this.ticketType = ticketType;
        this.fromDest = fromDest;
        this.toDest = toDest;
        this.price = price;
        this.timestamp = timestamp;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPassengerName() { return passengerName; }
    public int getAge() { return age; }
    public String getTransportMode() { return transportMode; }
    public String getTicketType() { return ticketType; }
    public String getFromDest() { return fromDest; }
    public String getToDest() { return toDest; }
    public double getPrice() { return price; }
    public long getTimestamp() { return timestamp; }
}
