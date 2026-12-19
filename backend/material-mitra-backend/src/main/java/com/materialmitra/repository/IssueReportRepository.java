package com.materialmitra.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.materialmitra.entity.IssueReport;

public interface IssueReportRepository extends JpaRepository<IssueReport, Long> {

    List<IssueReport> findByReporterEmailOrderByCreatedAtDesc(String email);

    List<IssueReport> findByReportedUserEmailOrderByCreatedAtDesc(String email);

    List<IssueReport> findByStatusOrderByCreatedAtDesc(String status);

    List<IssueReport> findAllByOrderByCreatedAtDesc();

    boolean existsByExchangeIdAndReporterIdAndStatusIn(
            Long exchangeId, Long reporterId, Collection<String> statuses);

    long countByStatusIn(Collection<String> statuses);

    long countByReporterEmailAndStatusIn(String email, Collection<String> statuses);

    long countByReportedUserEmailAndStatusIn(String email, Collection<String> statuses);
}
