package com.codegym.taskflow.util;

import com.codegym.taskflow.model.Task;

import java.util.ArrayList;
import java.util.List;

public final class SearchUtil {
    private SearchUtil() {
    }

    /**
     * Binary Search theo mã (yêu cầu danh sách đã sắp xếp tăng dần theo ID).
     * Độ phức tạp thời gian: Best O(1), Average/Worst O(log n)
     * Độ phức tạp bộ nhớ: O(1)
     */
    public static int binarySearchById(List<Task> sortedTasks, String id) {
        int left = 0;
        int right = sortedTasks.size() - 1;
        while (left <= right) {
            int mid = left + (right - left) / 2;
            int cmp = sortedTasks.get(mid).getId().compareToIgnoreCase(id);
            if (cmp == 0) {
                return mid;
            }
            if (cmp < 0) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        return -1;
    }

    /**
     * Linear Search theo từ khóa trong tiêu đề (không phân biệt hoa thường).
     * Độ phức tạp thời gian: O(n)
     * Độ phức tạp bộ nhớ: O(k) với k là số kết quả tìm thấy
     */
    public static List<Task> linearSearchByTitle(List<Task> tasks, String keyword) {
        List<Task> results = new ArrayList<>();
        String target = keyword == null ? "" : keyword.trim().toLowerCase();
        for (Task task : tasks) {
            if (task.getTitle().toLowerCase().contains(target)) {
                results.add(task);
            }
        }
        return results;
    }
}
