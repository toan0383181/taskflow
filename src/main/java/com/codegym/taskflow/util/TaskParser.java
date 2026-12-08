package com.codegym.taskflow.util;

import com.codegym.taskflow.model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class TaskParser {
    private static final int COLUMN_COUNT = 9;

    private TaskParser() {
    }

    public static Task fromCsv(List<String> fields) {
        if (fields.size() != COLUMN_COUNT) {
            throw new IllegalArgumentException("Số cột không hợp lệ: " + fields.size());
        }
        String id = requireNonBlank(fields.get(0), "Mã công việc");
        String type = requireNonBlank(fields.get(1), "Loại công việc").toUpperCase();
        String title = requireNonBlank(fields.get(2), "Tiêu đề");
        String description = fields.get(3).trim();
        Priority priority = Priority.valueOf(fields.get(4).trim().toUpperCase());
        LocalDate deadline = DateUtil.parse(fields.get(5));
        Status status = Status.valueOf(fields.get(6).trim().toUpperCase());
        List<String> tags = parseTags(fields.get(7));

        if ("SIMPLE".equals(type)) {
            return new SimpleTask(id, title, description, priority, deadline, status, tags);
        }
        if ("CHECKLIST".equals(type)) {
            List<ChecklistTask.Step> steps = parseSteps(fields.get(8));
            return new ChecklistTask(id, title, description, priority, deadline, status, tags, steps);
        }
        throw new IllegalArgumentException("Loại công việc không hợp lệ: " + type);
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " không được rỗng");
        }
        return value.trim();
    }

    private static List<String> parseTags(String raw) {
        List<String> tags = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) {
            return tags;
        }
        for (String token : raw.split(";")) {
            String tag = token.trim();
            if (!tag.isEmpty()) {
                tags.add(tag);
            }
        }
        return tags;
    }

    private static List<ChecklistTask.Step> parseSteps(String raw) {
        List<ChecklistTask.Step> steps = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) {
            return steps;
        }
        for (String token : raw.split(";")) {
            String item = token.trim();
            if (item.isEmpty()) {
                continue;
            }
            if (item.startsWith("[x]") || item.startsWith("[X]")) {
                steps.add(new ChecklistTask.Step(item.substring(3).trim(), true));
            } else if (item.startsWith("[ ]")) {
                steps.add(new ChecklistTask.Step(item.substring(3).trim(), false));
            } else {
                steps.add(new ChecklistTask.Step(item, false));
            }
        }
        return steps;
    }
}
