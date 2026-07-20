package com.example.ticketpriceclaculator;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface TicketDao {
    @Insert
    void insert(TicketRecord record);

    @Query("SELECT * FROM ticket_records ORDER BY timestamp DESC")
    List<TicketRecord> getAllRecords();
}
