package com.example.clockify.viewmodel;

import com.example.clockify.entity.TimeEntry;
import com.example.clockify.entity.User;
import com.example.clockify.service.TimeEntryService;
import com.example.clockify.service.UserService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.zkoss.bind.annotation.*;
import org.zkoss.zkplus.spring.DelegatingVariableResolver;
import org.zkoss.zk.ui.select.annotation.VariableResolver;
import org.zkoss.zk.ui.select.annotation.WireVariable;

import java.util.List;

@VariableResolver(DelegatingVariableResolver.class)
public class AdminTimeEntryViewModel extends IndexViewModel{

    @WireVariable private TimeEntryService timeEntryService;
    @WireVariable private UserService userService;

    // Data
    @Getter private List<TimeEntry> timeEntries;
    @Getter private List<User> users;

    // Filter
    @Getter @Setter private User selectedUser;

    // Pagination
    @Getter @Setter private int pageSize = 10;
    @Getter @Setter private int activePage = 0;
    @Getter private long totalElements;

    // Init
    @Init
    @NotifyChange({ "users", "timeEntries", "totalElements" })
    public void init() {
        users = userService.getAllUsers();
        loadPage();
    }

    // Load list
    @Command
    @NotifyChange({ "timeEntries", "totalElements" })
    public void loadPage() {
        Pageable pageable = PageRequest.of(activePage, pageSize);
        Page<TimeEntry> page;

        if (selectedUser != null) {
            page = timeEntryService.getTimeEntriesByUserPagination(selectedUser, pageable);
        } else {
            page = timeEntryService.getAllTimeEntriesPagination(pageable);
        }

        timeEntries = page.getContent();
        totalElements = page.getTotalElements();
    }

    // Display helpers
    public String displayUser(User u) {
        return (u != null) ? u.getFullName() : "";
    }
    public String display(Object o) {
        return (o != null) ? o.toString() : "";
    }
}

