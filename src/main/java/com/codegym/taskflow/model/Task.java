package com.codegym.taskflow.model;

import com.codegym.taskflow.exception.InvalidStatusTransitionException;
import com.codegym.taskflow.util.CsvUtil;
import com.codegym.taskflow.util.DateUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public abstract class Task {
    private static int nextNumber = 1;

    private final String id;
    private String title;
    private String description;
    private Priority priority;
    private LocalDate deadline;
    private Status status;
    private List<String> tags;

    protected Task(String id, String title, String description, Priority priority,
            LocalDate deadline, Status status, List<String> tags) {
        this.id = id;
        this.title = title;
        this.description = description == null ? "" : description;
        this.priority = priority;
        this.deadline = deadline;
        this.status = status;
        this.tags = tags == null ? new ArrayList<>() : new ArrayList<>(tags);
        syncNextNumber(id);
    }

    private static void syncNextNumber(String id) {
        if (id == null || !id.startsWith("T") || id.length() < 2) {
            return;
        }
        String suffix = id.substring(1);
        for (int i = 0; i < suffix.length(); i++) {
            if (!Character.isDigit(suffix.charAt(i))) {
                return;
            }
        }
        int num = Integer.parseInt(suffix);
        if (num >= nextNumber) {
            nextNumber = num + 1;
        }
    }

    public static void resetCounter() {
        nextNumber = 1;
    }

    /** Sinh mã công việc mới theo dạng T001, T002, ... (nối tiếp mã lớn nhất đã có). */
    public static String generateId() {
        return String.format("T%03d", nextNumber++);
    }

    public void moveToNextStatus() {
        if (status == Status.TODO) {
            status = Status.IN_PROGRESS;
        } else if (status == Status.IN_PROGRESS) {
            status = Status.DONE;
        } else {
            throw new InvalidStatusTransitionException(
                    "Công việc " + id + " đã hoàn thành (DONE), không thể chuyển tiếp.");
        }
    }

    public abstract int getProgress();

    public abstract String getType();

    protected abstract String stepsToCsv();

    public String toCsv() {
        String joinedTags = String.join(";", tags);
        return String.join(",",
                id,
                getType(),
                CsvUtil.escape(title),
                CsvUtil.escape(description),
                priority.name(),
                DateUtil.format(deadline),
                status.name(),
                CsvUtil.escape(joinedTags),
                CsvUtil.escape(stepsToCsv()));
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public Status getStatus() {
        return status;
    }

    public List<String> getTags() {
        return new ArrayList<>(tags);
    }

    public void setTags(List<String> tags) {
        this.tags = new ArrayList<>(tags);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s | %s | %d%%)", id, title, priority, DateUtil.format(deadline), getProgress());
    }
}
