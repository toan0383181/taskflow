package com.codegym.taskflow;

import com.codegym.taskflow.exception.InvalidStatusTransitionException;
import com.codegym.taskflow.exception.TaskNotFoundException;
import com.codegym.taskflow.model.*;
import com.codegym.taskflow.repository.CsvTaskRepository;
import com.codegym.taskflow.service.TaskService;
import com.codegym.taskflow.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class TaskFlowTest {
    @TempDir
    Path tempDir;

    @BeforeEach
    void resetIds() {
        Task.resetCounter();
    }

    // --- Nhóm 1: CsvUtil & TaskParser ---
    @Test
    void parseLine_handlesQuotedCommas() {
        List<String> fields = CsvUtil.parseLine("T001,SIMPLE,\"Ôn tập, IO\",Mô tả,HIGH,15/12/2026,TODO,java;io,");
        assertEquals(9, fields.size());
        assertEquals("Ôn tập, IO", fields.get(2));
    }

    @Test
    void fromCsv_validChecklistTask_calculatesProgress() {
        List<String> fields = CsvUtil.parseLine(
                "T002,CHECKLIST,Mini project,Thiết kế,MEDIUM,20/12/2026,IN_PROGRESS,java,[x] UML; [ ] Code");
        Task task = TaskParser.fromCsv(fields);
        assertInstanceOf(ChecklistTask.class, task);
        assertEquals(50, task.getProgress());
    }

    @Test
    void fromCsv_missingColumns_throwsException() {
        List<String> fields = CsvUtil.parseLine("T001,SIMPLE,Thiếu cột");
        assertThrows(IllegalArgumentException.class, () -> TaskParser.fromCsv(fields));
    }

    @Test
    void fromCsv_invalidCalendarDate_throwsException() {
        List<String> fields = CsvUtil.parseLine("T001,SIMPLE,Test,,HIGH,31/02/2026,TODO,,");
        assertThrows(DateTimeParseException.class, () -> TaskParser.fromCsv(fields));
    }

    // --- Nhóm 2: CsvTaskRepository ---
    @Test
    void findAll_createsFileWhenMissing() {
        Path csv = tempDir.resolve("nested/tasks.csv");
        Path log = tempDir.resolve("nested/error.log");
        CsvTaskRepository repo = new CsvTaskRepository(csv.toString(), log.toString());

        List<Task> tasks = repo.findAll();
        assertTrue(tasks.isEmpty());
        assertTrue(Files.exists(csv));
    }

    @Test
    void saveAllThenFindAll_preservesVietnameseAndCommas() {
        CsvTaskRepository repo = new CsvTaskRepository(
                tempDir.resolve("tasks.csv").toString(),
                tempDir.resolve("error.log").toString());
        Task t = new SimpleTask("T001", "Ôn tập, IO", "Bài 21", Priority.HIGH,
                LocalDate.of(2026, 12, 18), Status.TODO, List.of("java", "io"));

        repo.saveAll(List.of(t));
        List<Task> loaded = repo.findAll();
        assertEquals(1, loaded.size());
        assertEquals("Ôn tập, IO", loaded.get(0).getTitle());
        assertEquals(List.of("java", "io"), loaded.get(0).getTags());
    }

    @Test
    void findAll_skipsBadRowsAndWritesErrorLog() throws IOException {
        Path csv = tempDir.resolve("tasks.csv");
        Path log = tempDir.resolve("error.log");
        String content = "id,type,title,description,priority,deadline,status,tags,steps\n"
                + "T001,SIMPLE,Hợp lệ,,HIGH,20/12/2026,TODO,java,\n"
                + "T002,SIMPLE,Sai ngày,,HIGH,32/13/2026,TODO,java,\n"
                + "T001,SIMPLE,Trùng mã,,LOW,21/12/2026,TODO,java,\n";
        Files.writeString(csv, content, StandardCharsets.UTF_8);

        CsvTaskRepository repo = new CsvTaskRepository(csv.toString(), log.toString());
        List<Task> loaded = repo.findAll();

        assertEquals(1, loaded.size());
        assertTrue(Files.exists(log));
        String logText = Files.readString(log, StandardCharsets.UTF_8);
        assertTrue(logText.contains("Dòng 3"));
        assertTrue(logText.contains("Dòng 4"));
    }

    // --- Nhóm 3: TaskService & Util ---
    @Test
    void moveToNextStatus_fromDone_throwsInvalidStatusTransitionException() {
        CsvTaskRepository repo = new CsvTaskRepository(
                tempDir.resolve("tasks.csv").toString(), tempDir.resolve("error.log").toString());
        TaskService service = new TaskService(repo);
        Task t = service.addSimpleTask("Test", "", Priority.LOW, LocalDate.now().plusDays(2), List.of());

        service.moveToNextStatus(t.getId()); // IN_PROGRESS
        service.moveToNextStatus(t.getId()); // DONE
        assertThrows(InvalidStatusTransitionException.class, () -> service.moveToNextStatus(t.getId()));
    }

    @Test
    void findById_notFound_throwsTaskNotFoundException() {
        CsvTaskRepository repo = new CsvTaskRepository(
                tempDir.resolve("tasks.csv").toString(), tempDir.resolve("error.log").toString());
        TaskService service = new TaskService(repo);
        assertThrows(TaskNotFoundException.class, () -> service.findById("T999"));
    }

    @Test
    void sortByDeadline_ordersAscending() {
        CsvTaskRepository repo = new CsvTaskRepository(
                tempDir.resolve("tasks.csv").toString(), tempDir.resolve("error.log").toString());
        TaskService service = new TaskService(repo);
        service.addSimpleTask("Muộn", "", Priority.LOW, LocalDate.now().plusDays(10), List.of());
        service.addSimpleTask("Sớm", "", Priority.HIGH, LocalDate.now().plusDays(1), List.of());

        List<Task> sorted = service.sortByDeadline();
        assertEquals("Sớm", sorted.get(0).getTitle());
        assertEquals("Muộn", sorted.get(1).getTitle());
    }

    @Test
    void binarySearchById_returnsCorrectIndex() {
        List<Task> tasks = List.of(
                new SimpleTask("T001", "A", "", Priority.LOW, LocalDate.of(2026, 12, 15), Status.TODO, List.of()),
                new SimpleTask("T005", "B", "", Priority.HIGH, LocalDate.of(2026, 12, 16), Status.TODO, List.of()),
                new SimpleTask("T010", "C", "", Priority.MEDIUM, LocalDate.of(2026, 12, 17), Status.TODO, List.of()));
        assertEquals(1, SearchUtil.binarySearchById(tasks, "T005"));
        assertEquals(-1, SearchUtil.binarySearchById(tasks, "T003"));
    }

}
