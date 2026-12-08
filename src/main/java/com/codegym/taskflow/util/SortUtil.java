package com.codegym.taskflow.util;

import java.util.Comparator;
import java.util.List;

public class SortUtil<T> {
    /**
     * Bubble Sort (Sắp xếp nổi bọt)
     * Độ phức tạp thời gian: Best O(n), Average O(n^2), Worst O(n^2)
     * Độ phức tạp bộ nhớ: O(1)
     */
    public void bubbleSort(List<T> list, Comparator<T> comparator) {
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (comparator.compare(list.get(j), list.get(j + 1)) > 0) {
                    T temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    /**
     * Insertion Sort (Sắp xếp chèn)
     * Độ phức tạp thời gian: Best O(n), Average O(n^2), Worst O(n^2)
     * Độ phức tạp bộ nhớ: O(1)
     */
    public void insertionSort(List<T> list, Comparator<T> comparator) {
        for (int i = 1; i < list.size(); i++) {
            T key = list.get(i);
            int j = i - 1;
            while (j >= 0 && comparator.compare(list.get(j), key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }
}
