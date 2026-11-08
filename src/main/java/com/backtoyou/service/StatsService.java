package com.backtoyou.service;

import com.backtoyou.model.domain.ClaimStatus;
import com.backtoyou.model.domain.ComplaintStatus;
import com.backtoyou.model.domain.ReportStatus;
import com.backtoyou.model.domain.ReportType;
import com.backtoyou.model.domain.Role;
import com.backtoyou.model.dto.StatsResponse;
import com.backtoyou.repository.ClaimRepository;
import com.backtoyou.repository.ComplaintRepository;
import com.backtoyou.repository.ReportRepository;
import com.backtoyou.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsService {
    private final UserRepository userRepository;
    private final ReportRepository reportRepository;
    private final ClaimRepository claimRepository;
    private final ComplaintRepository complaintRepository;

    @Transactional(readOnly = true)
    public StatsResponse getStats() {
        Map<String, Long> usersByRole = toMap(Role.class, userRepository.countByRole());
        Map<String, Long> reportsByType = toMap(ReportType.class, reportRepository.countByType());
        Map<String, Long> reportsByStatus = toMap(ReportStatus.class, reportRepository.countByStatus());
        Map<String, Long> claimsByStatus = toMap(ClaimStatus.class, claimRepository.countByStatus());

        long totalUsers = sum(usersByRole);
        long totalReports = sum(reportsByType);
        long totalClaims = sum(claimsByStatus);
        long resolved = reportsByStatus.getOrDefault(ReportStatus.RESOLVED.name(), 0L);

        double rate = totalReports == 0 ? 0.0 : Math.round(resolved * 1000.0 / totalReports) / 10.0;

        long openComplaints = complaintRepository.countByStatus(ComplaintStatus.OPEN);
        long totalComplaints = complaintRepository.count();

        return new StatsResponse(
                totalUsers, usersByRole,
                totalReports, reportsByType, reportsByStatus,
                resolved, rate,
                totalClaims, claimsByStatus,
                openComplaints, totalComplaints
        );
    }

    private <E extends Enum<E>> Map<String, Long> toMap(Class<E> enumType, List<Object[]> rows) {
        Map<E, Long> counts = new EnumMap<>(enumType);
        for (Object[] row : rows) {
            counts.put(enumType.cast(row[0]), (Long) row[1]);
        }

        Map<String, Long> result = new LinkedHashMap<>();
        Arrays.stream(enumType.getEnumConstants())
                .forEach(value -> result.put(value.name(), counts.getOrDefault(value, 0L)));

        return result;
    }

    private long sum(Map<String, Long> map) {
        return map.values().stream().mapToLong(Long::longValue).sum();
    }
}