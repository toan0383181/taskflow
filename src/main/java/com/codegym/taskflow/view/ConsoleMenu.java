package com.codegym.taskflow.view;

import com.codegym.taskflow.model.*;
import com.codegym.taskflow.service.TaskService;
import com.codegym.taskflow.util.DateUtil;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

public class ConsoleMenu {
    private final TaskService service;
    private final Scanner scanner;

    public ConsoleMenu(TaskService service) {
        this.service = service;
        this.scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Chọn chức năng: ");
            running = handleChoice(choice);
        }
        System.out.println("Đã thoát TaskFlow. Hẹn gặp lại!");
    }

    private void printMenu() {
        System.out.println("\n===== TASKFLOW =====");
        System.out.println("1. Xem bảng Kanban");
        System.out.println("2. Thêm công việc");
        System.out.println("3. Cập nhật công việc");
        System.out.println("4. Chuyển trạng thái");
        System.out.println("5. Xóa công việc");
        System.out.println("6. Tìm kiếm");
        System.out.println("7. Sắp xếp");
        System.out.println("8. Thống kê & Lọc theo nhãn");
        System.out.println("0. Thoát");
    }

    private boolean handleChoice(int choice) {
        try {
            switch (choice) {
                case 1:
                    showKanbanBoard();
                    break;
                case 2:
                    handleAddTask();
                    break;
                case 3:
                    handleUpdateTask();
                    break;
                case 4:
                    handleMoveStatus();
                    break;
                case 5:
                    handleDeleteTask();
                    break;
                case 6:
                    handleSearch();
                    break;
                case 7:
                    handleSort();
                    break;
                case 8:
                    handleStatsAndTags();
                    break;
                case 0:
                    return false;
                default:
                    System.out.println("Lựa chọn không hợp lệ (0-8).");
            }
        } catch (RuntimeException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
        return true;
    }

    private void showKanbanBoard() {
        for (Status status : Status.values()) {
            System.out.println("\n--- " + status + " ---");
            List<Task> list = service.getTasksByStatus(status);
            if (list.isEmpty()) {
                System.out.println("  (Trống)");
            } else {
                list.forEach(t -> System.out.println("  " + t));
            }
        }
    }

    private void handleAddTask() {
        int type = readInt("Loại (1. Thường | 2. Checklist): ");
        String title = readLine("Tiêu đề: ");
        String desc = readLine("Mô tả: ");
        Priority priority = Priority.valueOf(readLine("Ưu tiên (LOW/MEDIUM/HIGH): ").toUpperCase());
        LocalDate deadline = DateUtil.parse(readLine("Hạn chót (dd/MM/yyyy): "));
        List<String> tags = parseList(readLine("Nhãn (cách nhau bằng dấu ;): "));

        Task created = (type == 2)
                ? service.addChecklistTask(title, desc, priority, deadline, tags, readSteps())
                : service.addSimpleTask(title, desc, priority, deadline, tags);
        System.out.println("Đã thêm thành công: " + created);
    }

    private List<ChecklistTask.Step> readSteps() {
        List<ChecklistTask.Step> steps = new ArrayList<>();
        String raw = readLine("Các bước con (cách nhau bằng dấu ;): ");
        for (String item : parseList(raw)) {
            steps.add(new ChecklistTask.Step(item, false));
        }
        return steps;
    }

    private void handleUpdateTask() {
        String id = readLine("Nhập mã công việc cần sửa: ").toUpperCase();
        Task existing = service.findById(id);
        System.out.println("Hiện tại: " + existing + " (Nhấn Enter để giữ nguyên)");

        String titleInput = readLine("Tiêu đề mới: ");
        String descInput = readLine("Mô tả mới: ");
        String prioInput = readLine("Ưu tiên mới (LOW/MEDIUM/HIGH): ");
        String dateInput = readLine("Hạn chót mới (dd/MM/yyyy): ");

        Priority priority = prioInput.isEmpty() ? null : Priority.valueOf(prioInput.toUpperCase());
        LocalDate deadline = dateInput.isEmpty() ? null : DateUtil.parse(dateInput);
        service.updateTask(id, titleInput.isEmpty() ? null : titleInput,
                descInput.isEmpty() ? null : descInput, priority, deadline);
        System.out.println("Đã cập nhật công việc " + id);
    }

    private void handleMoveStatus() {
        String id = readLine("Nhập mã công việc cần chuyển trạng thái: ").toUpperCase();
        service.moveToNextStatus(id);
        System.out.println("Đã chuyển trạng thái thành công!");
    }

    private void handleDeleteTask() {
        String id = readLine("Nhập mã công việc cần xóa: ").toUpperCase();
        Task task = service.findById(id);
        String confirm = readLine("Xác nhận xóa " + task + " (Y/N): ");
        if ("Y".equalsIgnoreCase(confirm)) {
            service.deleteTask(id);
            System.out.println("Đã xóa công việc " + id);
        } else {
            System.out.println("Đã hủy thao tác xóa.");
        }
    }

    private void handleSearch() {
        int mode = readInt("1. Tìm theo mã (nhị phân) | 2. Tìm theo tiêu đề (tuyến tính): ");
        if (mode == 1) {
            String id = readLine("Nhập mã: ").toUpperCase();
            System.out.println("Kết quả: " + service.findById(id));
        } else {
            String kw = readLine("Nhập từ khóa: ");
            List<Task> found = service.searchByTitle(kw);
            if (found.isEmpty()) {
                System.out.println("Không tìm thấy công việc nào.");
            } else {
                found.forEach(System.out::println);
            }
        }
    }

    private void handleSort() {
        int mode = readInt("1. Theo hạn chót (Bubble Sort) | 2. Theo ưu tiên (Insertion Sort): ");
        List<Task> sorted = (mode == 1) ? service.sortByDeadline() : service.sortByPriority();
        sorted.forEach(System.out::println);
    }

    private void handleStatsAndTags() {
        System.out.println("Theo trạng thái: " + service.countByStatus());
        System.out.println("Theo ưu tiên: " + service.countByPriority());
        System.out.println("Quá hạn: " + service.getOverdueTasks());
        System.out.println("Nhóm theo nhãn:");
        service.groupByTag()
                .forEach((tag, list) -> System.out.println("  #" + tag + " (" + list.size() + "): " + list));
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập một số nguyên hợp lệ.");
            }
        }
    }

    private List<String> parseList(String raw) {
        List<String> list = new ArrayList<>();
        for (String token : raw.split(";")) {
            if (!token.trim().isEmpty()) {
                list.add(token.trim());
            }
        }
        return list;
    }
}
