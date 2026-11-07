package com.backtoyou.service.matching;

import com.backtoyou.model.domain.Report;
import org.springframework.stereotype.Component;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class MatchScoreCalculator {
    static final int CATEGORY_POINTS = 30;
    static final int LOCATION_POINTS = 25;
    static final int DATE_POINTS = 20;
    static final int TITLE_POINTS = 15;
    static final int DESCRIPTION_POINTS = 10;

    private static final int SAME_CITY_POINTS = 10;
    private static final int LOCATION_TEXT_POINTS = LOCATION_POINTS - SAME_CITY_POINTS;

    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "the", "of", "at", "in", "on", "near",
            "with", "and", "or", "to", "by", "for"
    );

    public MatchScore calculate(Report first, Report second) {
        int category = categoryScore(first, second);
        int location = locationScore(first, second);
        int date = dateScore(first, second);
        int title = (int) Math.round(similarity(first.getTitle(), second.getTitle()) * TITLE_POINTS);
        int description = (int) Math.round(similarity(first.getDescription(), second.getDescription()) * DESCRIPTION_POINTS);

        int total = category + location + date + title + description;
        return new MatchScore(total, category, location, date, title, description);
    }

    private int categoryScore(Report a, Report b) {
        return a.getCategory().getId().equals(b.getCategory().getId()) ? CATEGORY_POINTS : 0;
    }

    private int locationScore(Report a, Report b) {
        if (!a.getCity().trim().equalsIgnoreCase(b.getCity().trim())) {
            return 0;
        }
        double textSimilarity = similarity(a.getLocation(), b.getLocation());
        return SAME_CITY_POINTS + (int) Math.round(textSimilarity * LOCATION_TEXT_POINTS);
    }

    private int dateScore(Report a, Report b) {
        long days = Math.abs(ChronoUnit.DAYS.between(a.getEventDate(), b.getEventDate()));
        if (days == 0) return DATE_POINTS;
        if (days == 1) return 16;
        if (days == 2) return 12;
        if (days == 3) return 8;
        if (days <= 7) return 4;
        return 0;
    }

    private double similarity(String first, String second) {
        Set<String> a = tokenize(first);
        Set<String> b = tokenize(second);

        if (a.isEmpty() || b.isEmpty()) {
            return 0.0;
        }

        Set<String> intersection = new HashSet<>(a);
        intersection.retainAll(b);

        Set<String> union = new HashSet<>(a);
        union.addAll(b);

        return (double) intersection.size() / union.size();
    }

    private Set<String> tokenize(String text) {
        if (text == null) {
            return Set.of();
        }
        return Arrays.stream(text.toLowerCase().split("[^\\p{L}\\p{N}]+"))
                .filter(token -> token.length() > 1)
                .filter(token -> !STOP_WORDS.contains(token))
                .collect(Collectors.toSet());
    }
}