package com.example.clockify.service;

import com.example.clockify.entity.Project;
import com.example.clockify.entity.TimeEntry;
import com.example.clockify.entity.User;
import com.example.clockify.entity.User.Role;
import com.example.clockify.repository.TimeEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TimeEntryService {

    private final TimeEntryRepository timeEntryRepository;

    // === Giữ lại một số API cũ nếu cần (admin)
    public List<TimeEntry> getAllTimeEntries() {
        return timeEntryRepository.findAllWithUserAndProject();
    }

    public Page<TimeEntry> getAllTimeEntriesPagination(Pageable pageable) {
        // Nếu trước đây admin cần xem tất cả, vẫn giữ method này
        return timeEntryRepository.findAllWithUserAndProject(pageable);
    }

    // === NEW: lấy page chỉ của 1 user
    public Page<TimeEntry> getTimeEntriesByUserPagination(User user, Pageable pageable) {
        return timeEntryRepository.findAllByUserOrderByCreatedAtDesc(user, pageable);
    }

    public TimeEntry getTimeEntryById(Long id) {
        return timeEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy time entry id=" + id));
    }

    public List<TimeEntry> getTimeEntriesByUser(User user) {
        return timeEntryRepository.findByUser(user);
    }

    public List<TimeEntry> getTimeEntriesByProject(Project project) {
        return timeEntryRepository.findByProject(project);
    }

    public List<TimeEntry> getTimeEntriesByUserAndDate(User user, LocalDate workDate) {
        return timeEntryRepository.findByUserAndWorkDate(user, workDate);
    }

    public List<TimeEntry> getTimeEntriesBetween(LocalDate startDate, LocalDate endDate) {
        return timeEntryRepository.findByWorkDateBetween(startDate, endDate);
    }

    // === CREATE cho user hiện tại (service sẽ set user + timestamps)
    public TimeEntry createTimeEntry(TimeEntry timeEntry, User currentUser) {
        timeEntry.setUser(currentUser);
        LocalDateTime now = LocalDateTime.now();
        timeEntry.setCreatedAt(now);
        timeEntry.setUpdatedAt(now);
        return timeEntryRepository.save(timeEntry);
    }

    // Keep compatible create if ever used directly
    public TimeEntry createTimeEntry(TimeEntry timeEntry) {
        if (timeEntry.getCreatedAt() == null) {
            timeEntry.setCreatedAt(LocalDateTime.now());
        }
        timeEntry.setUpdatedAt(LocalDateTime.now());
        return timeEntryRepository.save(timeEntry);
    }

    // === UPDATE với kiểm tra quyền: owner hoặc ADMIN
    public TimeEntry updateTimeEntry(Long id, TimeEntry updatedTimeEntry, User currentUser) {
        return timeEntryRepository.findById(id)
                .map(entry -> {
                    boolean isOwner = entry.getUser() != null && entry.getUser().getId().equals(currentUser.getId());
                    boolean isAdmin = currentUser.getRole() == Role.ADMIN;
                    if (!isOwner && !isAdmin) {
                        throw new RuntimeException("Bạn không có quyền chỉnh sửa time entry này.");
                    }
                    entry.setWorkDate(updatedTimeEntry.getWorkDate());
                    entry.setStartTime(updatedTimeEntry.getStartTime());
                    entry.setEndTime(updatedTimeEntry.getEndTime());
                    entry.setDescription(updatedTimeEntry.getDescription());
                    entry.setUpdatedAt(LocalDateTime.now());
                    // NOTE: không đổi user
                    return timeEntryRepository.save(entry);
                })
                .orElseThrow(() -> new RuntimeException("Không tìm thấy time entry id=" + id));
    }

    // Backwards-compatible signature (keeps previous semantics)
    public TimeEntry updateTimeEntry(Long id, TimeEntry updatedTimeEntry) {
        return updateTimeEntry(id, updatedTimeEntry, updatedTimeEntry.getUser());
    }

    // === DELETE với kiểm tra quyền
    public void deleteTimeEntry(Long id, User currentUser) {
        TimeEntry entry = timeEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy time entry id=" + id));
        boolean isOwner = entry.getUser() != null && entry.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new RuntimeException("Bạn không có quyền xóa time entry này.");
        }
        timeEntryRepository.deleteById(id);
    }

    // Backwards-compatible
    public void deleteTimeEntry(Long id) {
        timeEntryRepository.deleteById(id);
    }
}
