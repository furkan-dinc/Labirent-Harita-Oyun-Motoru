package algorithms;

import model.ScoreRecord;
import java.util.ArrayList;
import java.util.List;

public class SortAndSearch {

    // 1. QuickSort (Skor puanına göre azalan sıralama: En yüksek skor en üstte)
    public static void quickSortByScore(List<ScoreRecord> list, int low, int high) {
        if (low < high) {
            int pi = partition(list, low, high);
            quickSortByScore(list, low, pi - 1);
            quickSortByScore(list, pi + 1, high);
        }
    }

    private static int partition(List<ScoreRecord> list, int low, int high) {
        int pivot = list.get(high).calculateScore();
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (list.get(j).calculateScore() >= pivot) {
                i++;
                ScoreRecord temp = list.get(i);
                list.set(i, list.get(j));
                list.set(j, temp);
            }
        }
        ScoreRecord temp = list.get(i + 1);
        list.set(i + 1, list.get(high));
        list.set(high, temp);
        return i + 1;
    }

    // 2. MergeSort (Çalışma süresine göre artan sıralama: En hızlı algoritma en üstte)
    public static List<ScoreRecord> mergeSortByTime(List<ScoreRecord> list) {
        if (list.size() <= 1) return list;
        int mid = list.size() / 2;
        List<ScoreRecord> left = mergeSortByTime(new ArrayList<>(list.subList(0, mid)));
        List<ScoreRecord> right = mergeSortByTime(new ArrayList<>(list.subList(mid, list.size())));
        return merge(left, right);
    }

    private static List<ScoreRecord> merge(List<ScoreRecord> left, List<ScoreRecord> right) {
        List<ScoreRecord> merged = new ArrayList<>();
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (left.get(i).timeMicros <= right.get(j).timeMicros) {
                merged.add(left.get(i++));
            } else {
                merged.add(right.get(j++));
            }
        }
        while (i < left.size()) merged.add(left.get(i++));
        while (j < right.size()) merged.add(right.get(j++));
        return merged;
    }

    // 3. Binary Search (scoreId'ye göre sıralı listede kayıt arama)
    public static ScoreRecord binarySearchById(List<ScoreRecord> sortedByIdList, int targetId) {
        int left = 0, right = sortedByIdList.size() - 1;
        while (left <= right) {
            int mid = left + (right - left) / 2;
            int midId = sortedByIdList.get(mid).scoreId;
            if (midId == targetId) return sortedByIdList.get(mid);
            if (midId < targetId) left = mid + 1;
            else right = mid - 1;
        }
        return null;
    }
}
