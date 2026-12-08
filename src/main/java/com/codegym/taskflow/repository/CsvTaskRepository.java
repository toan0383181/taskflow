package com.codegym.taskflow.repository;

import com.codegym.taskflow.exception.DataAccessException;
import com.codegym.taskflow.model.Task;
import com.codegym.taskflow.util.CsvUtil;
import com.codegym.taskflow.util.TaskParser;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class CsvTaskRepository implements TaskRepository {
    private static final String HEADER = "id,type,title,description,priority,deadline,status,tags,steps";

    private final File dataFile;
    private final File errorLogFile;

    public CsvTaskRepository(String dataPath, String errorLogPath) {
        this.dataFile = new File(dataPath);
        this.errorLogFile = new File(errorLogPath);
    }

    @Override
    public List<Task> findAll() {
        if (!dataFile.exists()) {
            writeFile(Collections.emptyList());
            return new ArrayList<>();
        }
        List<Task> tasks = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        Set<String> seenIds = new HashSet<>();
        readCsvLines(tasks, errors, seenIds);
        if (!errors.isEmpty()) {
            appendErrors(errors);
        }
        return tasks;
    }

    private void readCsvLines(List<Task> tasks, List<String> errors, Set<String> seenIds) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(dataFile), StandardCharsets.UTF_8))) {
            reader.readLine(); // Bỏ qua dòng tiêu đề
            String line;
            int lineNum = 1;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                parseAndCollect(line, lineNum, tasks, errors, seenIds);
            }
        } catch (IOException e) {
            throw new DataAccessException("Không thể đọc file: " + dataFile.getPath(), e);
        }
    }

    private void parseAndCollect(String line, int lineNum, List<Task> tasks,
            List<String> errors, Set<String> seenIds) {
        try {
            Task task = TaskParser.fromCsv(CsvUtil.parseLine(line));
            if (!seenIds.add(task.getId())) {
                errors.add("Dòng " + lineNum + ": Trùng mã công việc " + task.getId());
                return;
            }
            tasks.add(task);
        } catch (RuntimeException e) {
            errors.add("Dòng " + lineNum + ": " + e.getMessage());
        }
    }

    @Override
    public void saveAll(List<Task> tasks) {
        List<String> csvLines = new ArrayList<>();
        for (Task task : tasks) {
            csvLines.add(task.toCsv());
        }
        writeFile(csvLines);
    }

    private void writeFile(List<String> csvLines) {
        ensureParentDir(dataFile);
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(dataFile), StandardCharsets.UTF_8))) {
            writer.write(HEADER);
            writer.newLine();
            for (String line : csvLines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new DataAccessException("Không thể ghi file: " + dataFile.getPath(), e);
        }
    }

    private void appendErrors(List<String> errors) {
        ensureParentDir(errorLogFile);
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(errorLogFile, true), StandardCharsets.UTF_8))) {
            for (String err : errors) {
                writer.write(err);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new DataAccessException("Không thể ghi error.log", e);
        }
    }

    private void ensureParentDir(File file) {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }
}
