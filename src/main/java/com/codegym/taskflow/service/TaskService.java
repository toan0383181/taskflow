package com.codegym.taskflow.service;

import com.codegym.taskflow.exception.TaskNotFoundException;
import com.codegym.taskflow.model.*;
import com.codegym.taskflow.repository.TaskRepository;
import com.codegym.taskflow.util.SearchUtil;
import com.codegym.taskflow.util.SortUtil;

import java.time.LocalDate;
import java.util.*;

public class TaskService {
    private final TaskRepository repository;
    private final SortUtil<Task> sortUtil = new SortUtil<>();
    private final List<Task> tasks;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
        this.tasks = new ArrayList<>(repository.findAll());
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public List<Task> getTasksByStatus(Status status) {
        List<Task> filtered = new ArrayList<>();
        for (Task task : tasks) {
            if (task.getStatus() == status) {
                filtered.add(task);
            }
        }
        return filtered;
    }

    public Task addSimpleTask(String title, String description, Priority priority,
            LocalDate deadline, List<String> tags) {
        validateTitleAndDeadline(title, deadline);
        Task task = new SimpleTask(Task.generateId(), title.trim(), description,
                priority, deadline, Status.TODO, tags);
        tasks.add(task);
        repository.saveAll(tasks);
        return task;
    }

    public Task addChecklistTask(String title, String description, Priority priority,
            LocalDate deadline, List<String> tags, List<ChecklistTask.Step> steps) {
        validateTitleAndDeadline(title, deadline);
        Task task = new ChecklistTask(Task.generateId(), title.trim(), description,
                priority, deadline, Status.TODO, tags, steps);
        tasks.add(task);
        repository.saveAll(tasks);
        return task;
    }

    public void updateTask(String id, String newTitle, String newDescription,
            Priority newPriority, LocalDate newDeadline) {
        Task task = findById(id);
        if (newTitle != null) {
            if (newTitle.trim().isEmpty()) {
                throw new IllegalArgumentException("Tiêu đề không được rỗng.");
            }
            task.setTitle(newTitle.trim());
        }
        if (newDescription != null) {
            task.setDescription(newDescription);
        }
        if (newPriority != null) {
            task.setPriority(newPriority);
        }
        if (newDeadline != null) {
            if (newDeadline.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Hạn chót không được ở quá khứ.");
            }
            task.setDeadline(newDeadline);
        }
        repository.saveAll(tasks);
    }

    public void moveToNextStatus(String id) {
        Task task = findById(id);
        task.moveToNextStatus();
        repository.saveAll(tasks);
    }

    public void deleteTask(String id) {
        Task task = findById(id);
        tasks.remove(task);
        repository.saveAll(tasks);
    }

    public Task findById(String id) {
        List<Task> sorted = new ArrayList<>(tasks);
        sortUtil.insertionSort(sorted, Comparator.comparing(Task::getId));
        int index = SearchUtil.binarySearchById(sorted, id);
        if (index == -1) {
            throw new TaskNotFoundException("Không tìm thấy công việc mã: " + id);
        }
        return sorted.get(index);
    }

    public List<Task> searchByTitle(String keyword) {
        return SearchUtil.linearSearchByTitle(tasks, keyword);
    }

    public List<Task> sortByDeadline() {
        List<Task> copy = new ArrayList<>(tasks);
        sortUtil.bubbleSort(copy, Comparator.comparing(Task::getDeadline));
        return copy;
    }

    public List<Task> sortByPriority() {
        List<Task> copy = new ArrayList<>(tasks);
        sortUtil.insertionSort(copy,
                Comparator.comparingInt((Task t) -> t.getPriority().getWeight()).reversed());
        return copy;
    }

    // --- Chức năng nâng cao A1: Thống kê ---
    public Map<Status, Integer> countByStatus() {
        Map<Status, Integer> stats = new EnumMap<>(Status.class);
        for (Status s : Status.values()) {
            stats.put(s, 0);
        }
        for (Task task : tasks) {
            stats.put(task.getStatus(), stats.get(task.getStatus()) + 1);
        }
        return stats;
    }

    public Map<Priority, Integer> countByPriority() {
        Map<Priority, Integer> stats = new EnumMap<>(Priority.class);
        for (Priority p : Priority.values()) {
            stats.put(p, 0);
        }
        for (Task task : tasks) {
            stats.put(task.getPriority(), stats.get(task.getPriority()) + 1);
        }
        return stats;
    }

    public List<Task> getOverdueTasks() {
        List<Task> overdue = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (Task task : tasks) {
            if (task.getStatus() != Status.DONE && task.getDeadline().isBefore(today)) {
                overdue.add(task);
            }
        }
        return overdue;
    }

    // --- Chức năng nâng cao A2: Gom nhóm theo nhãn (tag) ---
    public Map<String, List<Task>> groupByTag() {
        Map<String, List<Task>> result = new TreeMap<>();
        for (Task task : tasks) {
            for (String tag : task.getTags()) {
                result.computeIfAbsent(tag.toLowerCase(), k -> new ArrayList<>()).add(task);
            }
        }
        return result;
    }

    private void validateTitleAndDeadline(String title, LocalDate deadline) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Tiêu đề không được rỗng.");
        }
        if (deadline == null || deadline.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Hạn chót không được ở quá khứ.");
        }
    }
}
