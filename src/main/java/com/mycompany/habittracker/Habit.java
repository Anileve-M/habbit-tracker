package com.mycompany.habittracker;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Habit {
    private String name;
    private String description;
    private List<LocalDate> completionDates;

    public Habit(String name, String description) {
        this.name = name;
        this.description = description;
        this.completionDates = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void addCompletion(LocalDate date) {
        if (!completionDates.contains(date)) {
            completionDates.add(date);
        }
    }

    public int getCurrentStreak() {
        if (completionDates.isEmpty()) return 0;

        Collections.sort(completionDates);
        int streak = 0;
        LocalDate today = LocalDate.now();

        for (int i = completionDates.size() - 1; i >= 0; i--) {
            LocalDate date = completionDates.get(i);
            if (date.equals(today.minusDays(streak))) {
                streak++;
            } else {
                break;
            }
        }
        return streak;
    }

    public int getTotalCompletions() {
        return completionDates.size();
    }

    public boolean isCompletedToday() {
        return completionDates.stream()
                .anyMatch(date -> date.equals(LocalDate.now()));
    }

    public boolean isCompletedOnDate(LocalDate date) {
        return completionDates.stream()
                .anyMatch(d -> d.equals(date));
    }

    public boolean isActive() {
        if (completionDates.isEmpty()) return true;
        LocalDate lastDate = completionDates.get(completionDates.size() - 1);
        return !lastDate.isBefore(LocalDate.now().minusDays(3));
    }

    public void complete() {
        LocalDate today = LocalDate.now();
        if (!completionDates.contains(today)) {
            completionDates.add(today);
        }
    }

    public void toggleComplete() {
        LocalDate today = LocalDate.now();
        if (completionDates.contains(today)) {
            completionDates.remove(today);
        } else {
            completionDates.add(today);
        }
    }
}