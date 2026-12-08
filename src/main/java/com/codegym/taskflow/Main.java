package com.codegym.taskflow;

import com.codegym.taskflow.repository.CsvTaskRepository;
import com.codegym.taskflow.repository.TaskRepository;
import com.codegym.taskflow.service.TaskService;
import com.codegym.taskflow.view.ConsoleMenu;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class Main {
    public static final String DATA_PATH = "data/tasks.csv";
    public static final String ERROR_LOG_PATH = "data/error.log";

    public static void main(String[] args) {
        configureUtf8Console();
        TaskRepository repository = new CsvTaskRepository(DATA_PATH, ERROR_LOG_PATH);
        TaskService service = new TaskService(repository);
        ConsoleMenu menu = new ConsoleMenu(service);
        menu.start();
    }

    private static void configureUtf8Console() {
        if (System.getProperty("os.name", "").toLowerCase().startsWith("windows")) {
            try {
                new ProcessBuilder("cmd", "/c", "chcp 65001 > nul").inheritIO().start().waitFor();
            } catch (IOException e) {
                // Không đổi được bảng mã thì vẫn chạy tiếp, chỉ có thể bị lỗi hiển thị dấu.
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true, StandardCharsets.UTF_8));
    }
}
