package com.example.clockify.repository;

import com.example.clockify.entity.Project;
import com.example.clockify.entity.TimeEntry;
import com.example.clockify.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TimeEntryRepository extends JpaRepository<TimeEntry, Long> {

        // Dùng join fetch nếu cần load user + project kèm theo (cẩn thận với paging)
        @Query("select t from TimeEntry t join fetch t.user u join fetch t.project p")
        List<TimeEntry> findAllWithUserAndProject();

        @Query(value = "select t from TimeEntry t join fetch t.user u join fetch t.project p", countQuery = "select count(t) from TimeEntry t")
        Page<TimeEntry> findAllWithUserAndProject(Pageable pageable);

        // Trang hóa chỉ lấy bản ghi của 1 user
        @Query(value = "select t from TimeEntry t " +
                        "join fetch t.user u " +
                        "join fetch t.project p " +
                        "where u = :user " +
                        "order by t.createdAt desc", countQuery = "select count(t) from TimeEntry t where t.user = :user")
        Page<TimeEntry> findAllByUserOrderByCreatedAtDesc(@Param("user") User user, Pageable pageable);

        List<TimeEntry> findByUser(User user);

        List<TimeEntry> findByUserAndWorkDate(User user, LocalDate workDate);

        List<TimeEntry> findByProject(Project project);

        List<TimeEntry> findByWorkDateBetween(LocalDate startDate, LocalDate endDate);
}
