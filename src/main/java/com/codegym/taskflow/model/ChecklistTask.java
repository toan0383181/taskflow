package com.codegym.taskflow.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ChecklistTask extends Task {
    private final List<Step> steps;

    public ChecklistTask(String id, String title, String description, Priority priority,
            LocalDate deadline, Status status, List<String> tags, List<Step> steps) {
        super(id, title, description, priority, deadline, status, tags);
        this.steps = steps == null ? new ArrayList<>() : new ArrayList<>(steps);
    }

    public List<Step> getSteps() {
        return new ArrayList<>(steps);
    }

    @Override
    public int getProgress() {
        if (steps.isEmpty()) {
            return getStatus() == Status.DONE ? 100 : 0;
        }
        int doneCount = 0;
        for (Step step : steps) {
            if (step.isDone()) {
                doneCount++;
            }
        }
        return (doneCount * 100) / steps.size();
    }

    @Override
    public String getType() {
        return "CHECKLIST";
    }

    @Override
    protected String stepsToCsv() {
        List<String> parts = new ArrayList<>();
        for (Step step : steps) {
            parts.add(step.toCsvToken());
        }
        return String.join("; ", parts);
    }

    public static class Step {
        private final String text;
        private boolean done;

        public Step(String text, boolean done) {
            this.text = text;
            this.done = done;
        }

        public String getText() {
            return text;
        }

        public boolean isDone() {
            return done;
        }

        public void setDone(boolean done) {
            this.done = done;
        }

        public String toCsvToken() {
            return (done ? "[x] " : "[ ] ") + text;
        }

    }

}
