package com.example.service;

import com.example.repository.BookRecordRepository;
import com.example.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AnalyticsService {

    private final BookRepository bookRepository;
    private final BookRecordRepository bookRecordRepository;

    public AnalyticsService(BookRepository bookRepository, BookRecordRepository bookRecordRepository) {
        this.bookRepository = bookRepository;
        this.bookRecordRepository = bookRecordRepository;
    }

    public record ChartData(List<String> labels, List<Long> data) {}

    public ChartData getGenreStats() {
        List<Object[]> stats = bookRepository.findGenreStats();
        List<String> labels = new ArrayList<>();
        List<Long> data = new ArrayList<>();

        for (Object[] row : stats) {
            labels.add((String) row[0]); // Жанр
            data.add((Long) row[1]);     // Количество
        }
        return new ChartData(labels, data);
    }

    public ChartData getDailyStats() {
        List<Object[]> stats = bookRecordRepository.findDailyStats();
        List<String> labels = new ArrayList<>();
        List<Long> data = new ArrayList<>();

        for (Object[] row : stats) {
            labels.add((String) row[0]); // Дата
            data.add((Long) row[1]);     // Количество
        }
        return new ChartData(labels, data);
    }
}