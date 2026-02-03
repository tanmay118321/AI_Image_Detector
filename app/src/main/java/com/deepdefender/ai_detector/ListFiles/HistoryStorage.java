package com.deepdefender.ai_detector.ListFiles;

import java.util.ArrayList;
import java.util.List;

public class HistoryStorage {

    private static final List<HistoryModel> historyList = new ArrayList<>();

    public static void add(HistoryModel model) {
        historyList.add(0, model);
    }

    public static List<HistoryModel> getAll() {
        return new ArrayList<>(historyList);
    }

    public static void clear() {
        historyList.clear();
    }
}
