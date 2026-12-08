package com.codegym.taskflow.model;

import java.time.LocalDate;
import java.util.List;

public class SimpleTask extends Task {
    public SimpleTask(String id, String title, String description, Priority priority,
            LocalDate deadline, Status status, List<String> tags) {
        super(id, title, description, priority, deadline, status, tags);
    }

    @Override
    public int getProgress() {
        return getStatus() == Status.DONE ? 100 : 0;
    }

    @Override
    public String getType() {
        return "SIMPLE";
    }

    @Override
    protected String stepsToCsv() {
        return "";
    }
}
