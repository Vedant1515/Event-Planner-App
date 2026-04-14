package com.example.eventplanner.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.eventplanner.database.AppDatabase;
import com.example.eventplanner.database.EventDao;
import com.example.eventplanner.model.Event;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EventRepository {

    private final EventDao eventDao;
    private final LiveData<List<Event>> allEvents;
    private final ExecutorService executor;

    public EventRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        eventDao = db.eventDao();
        allEvents = eventDao.getAllEvents();
        executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<Event>> getAllEvents() {
        return allEvents;
    }

    public LiveData<Event> getEventById(int id) {
        return eventDao.getEventById(id);
    }

    public void insert(Event event) {
        executor.execute(() -> eventDao.insert(event));
    }

    public void update(Event event) {
        executor.execute(() -> eventDao.update(event));
    }

    public void delete(Event event) {
        executor.execute(() -> eventDao.delete(event));
    }
}
