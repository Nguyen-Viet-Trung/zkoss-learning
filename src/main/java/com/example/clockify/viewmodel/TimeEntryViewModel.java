package com.example.clockify.viewmodel;

import com.example.clockify.entity.Project;
import com.example.clockify.entity.TimeEntry;
import com.example.clockify.entity.User;
import com.example.clockify.service.ProjectService;
import com.example.clockify.service.TimeEntryService;
import com.example.clockify.service.UserService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.zkoss.bind.annotation.*;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zkplus.spring.DelegatingVariableResolver;
import org.zkoss.zk.ui.select.annotation.VariableResolver;
import org.zkoss.zk.ui.select.annotation.WireVariable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.*;
import java.util.Date;
import java.util.List;

@VariableResolver(DelegatingVariableResolver.class)
public class TimeEntryViewModel extends IndexViewModel{

    @WireVariable private TimeEntryService timeEntryService;
    @WireVariable private UserService userService;
    @WireVariable private ProjectService projectService;

    // Data lists
    @Getter private List<TimeEntry> timeEntries;
    @Getter private List<Project> projects;

    // Current logged user
    @Getter private User currentUser;

    // Pagination state
    @Getter @Setter private int pageSize = 10;
    @Getter @Setter private int activePage = 0; // ZK page index (0-based)
    @Getter private long totalElements;

    // Selected + editing
    @Getter @Setter private TimeEntry selectedTimeEntry;
    @Getter @Setter private TimeEntry editingTimeEntry;

    // UI binding
    @Getter @Setter private Date uiWorkDate;
    @Getter @Setter private Date uiStartDateTime;
    @Getter @Setter private Date uiEndDateTime;
    @Getter @Setter private boolean showTimeEntryForm = false;

    // Init
    @Init
    @NotifyChange({ "projects", "timeEntries", "totalElements" })
    public void init() {
        // lấy user hiện tại từ Spring Security
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            // không nên xảy ra vì trang này yêu cầu authenticated; nhưng an toàn
            Clients.showNotification("Bạn chưa đăng nhập.", "error", null, "middle_center", 2000);
            return;
        }
        String email = authentication.getName();
        currentUser = userService.getUserByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user hiện tại."));

        projects = projectService.getAllProjects();
        loadPage();
    }

    // Load one page from DB (chỉ của currentUser)
    @Command
    @NotifyChange({ "timeEntries", "totalElements" })
    public void loadPage() {
        Pageable pageable = PageRequest.of(activePage, pageSize);
        Page<TimeEntry> page = timeEntryService.getTimeEntriesByUserPagination(currentUser, pageable);
        timeEntries = page.getContent();
        totalElements = page.getTotalElements();
    }

    // --- Display helpers
    public String displayUser(User u) {
        return (u != null) ? u.getFullName() : "";
    }
    public String displayProject(Project p) {
        return (p != null) ? p.getName() : "";
    }
    public String display(Object o) {
        return (o != null) ? o.toString() : "";
    }

    // --- Commands
    @Command
    @NotifyChange({ "showTimeEntryForm","editingTimeEntry","uiWorkDate","uiStartDateTime","uiEndDateTime" })
    public void openAdd() {
        editingTimeEntry = new TimeEntry();

        // set user hiện tại tự động
        editingTimeEntry.setUser(currentUser);

        LocalDate today = LocalDate.now();
        LocalDateTime s = LocalDateTime.of(today, LocalTime.of(9, 0));
        LocalDateTime e = LocalDateTime.of(today, LocalTime.of(17, 0));
        uiWorkDate = toDate(today);
        uiStartDateTime = toDate(s);
        uiEndDateTime = toDate(e);
        showTimeEntryForm = true;
    }

    @Command
    @NotifyChange({ "showTimeEntryForm","editingTimeEntry","uiWorkDate","uiStartDateTime","uiEndDateTime" })
    public void openEdit() {
        if (selectedTimeEntry == null) {
            Clients.showNotification("Vui lòng chọn time entry trước.", "warning", null, "middle_center", 1500);
            return;
        }
        // chỉ owner hoặc admin mới mở edit (service cũng kiểm tra lại)
        if (!selectedTimeEntry.getUser().getId().equals(currentUser.getId())) {
            // nếu muốn admin được edit, kiểm tra role:
            if (currentUser.getRole() != null && currentUser.getRole().name().equals("ADMIN")) {
                // allow
            } else {
                Clients.showNotification("Bạn không có quyền chỉnh sửa entry này.", "error", null, "middle_center", 2000);
                return;
            }
        }

        editingTimeEntry = selectedTimeEntry;
        uiWorkDate = toDate(editingTimeEntry.getWorkDate());
        uiStartDateTime = toDate(editingTimeEntry.getStartTime());
        uiEndDateTime = toDate(editingTimeEntry.getEndTime());
        showTimeEntryForm = true;
    }

    @Command
    @NotifyChange({ "showTimeEntryForm","timeEntries" })
    public void saveTimeEntry() {
        try {
            editingTimeEntry.setWorkDate(toLocalDate(uiWorkDate));
            editingTimeEntry.setStartTime(toLocalDateTime(uiStartDateTime));
            editingTimeEntry.setEndTime(toLocalDateTime(uiEndDateTime));

            if (editingTimeEntry.getId() == null) {
                // create: ensure user is current
                editingTimeEntry.setUser(currentUser);
                timeEntryService.createTimeEntry(editingTimeEntry, currentUser);
            } else {
                timeEntryService.updateTimeEntry(editingTimeEntry.getId(), editingTimeEntry, currentUser);
            }
            showTimeEntryForm = false;
            loadPage();
            Clients.showNotification("Lưu thành công.", "info", null, "middle_center", 1200);
        } catch (RuntimeException ex) {
            Clients.showNotification("Lỗi: " + ex.getMessage(), "error", null, "middle_center", 3000);
        }
    }

    @Command
    @NotifyChange("timeEntries")
    public void deleteTimeEntry() {
        if (selectedTimeEntry == null) {
            Clients.showNotification("Vui lòng chọn bản ghi để xoá.", "warning", null, "middle_center", 1500);
            return;
        }
        try {
            timeEntryService.deleteTimeEntry(selectedTimeEntry.getId(), currentUser);
            selectedTimeEntry = null;
            loadPage();
            Clients.showNotification("Đã xoá.", "info", null, "middle_center", 1200);
        } catch (RuntimeException ex) {
            Clients.showNotification("Lỗi: " + ex.getMessage(), "error", null, "middle_center", 3000);
        }
    }

    @Command
    @NotifyChange("showTimeEntryForm")
    public void cancelForm() {
        showTimeEntryForm = false;
    }

    // --- Date helpers
    public LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
    public LocalDateTime toLocalDateTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
    private Date toDate(LocalDate ld) {
        return Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
    private Date toDate(LocalDateTime ldt) {
        return Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
    }
}
