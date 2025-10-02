package com.example.clockify.viewmodel;

import com.example.clockify.entity.Project;
import com.example.clockify.service.ProjectService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.zkoss.bind.annotation.*;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zkplus.spring.DelegatingVariableResolver;
import org.zkoss.zul.event.PagingEvent;
import org.zkoss.zk.ui.select.annotation.VariableResolver;
import org.zkoss.zk.ui.select.annotation.WireVariable;

import java.time.LocalDateTime;
import java.util.List;

@VariableResolver(DelegatingVariableResolver.class)
public class ProjectViewModel extends IndexViewModel{

    @WireVariable
    private ProjectService projectService;

    // Data hiển thị
    @Getter
    private List<Project> projects;

    // Paging state
    @Getter @Setter
    private int pageSize = 10;
    @Getter @Setter
    private int activePage = 0;
    @Getter
    private long totalElements;

    // Selected / Editing
    @Getter @Setter
    private Project selectedProject;
    @Getter @Setter
    private Project editingProject;
    @Getter @Setter
    private boolean showProjectForm = false;

    // Search
    @Getter @Setter
    private String searchKeyword;

    @Init
    public void init() {
        loadProjects();
    }

    private void loadProjects() {
        Pageable pageable = PageRequest.of(activePage, pageSize);
        Page<Project> page;

        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            String kw = searchKeyword.trim().toLowerCase();
            page = projectService.searchProjectsByName(kw, pageable);
        } else {
            page = projectService.getAllProjectsPagination(pageable);
        }

        projects = page.getContent();
        totalElements = page.getTotalElements();
    }

    public String dateToString(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.toLocalDate().toString() + " " + dateTime.toLocalTime().toString();
    }

    // Commands
    @Command
    @NotifyChange({"showProjectForm","editingProject"})
    public void openAddProject() {
        editingProject = new Project();
        editingProject.setIsActive(true);
        showProjectForm = true;
    }

    @Command
    @NotifyChange({"showProjectForm","projects","selectedProject","totalElements"})
    public void openEditProject() {
        if (selectedProject == null) {
            Clients.showNotification("Vui lòng chọn project để chỉnh sửa", "info", null, "middle_center", 1500);
            return;
        }
        editingProject = new Project();
        editingProject.setId(selectedProject.getId());
        editingProject.setName(selectedProject.getName());
        editingProject.setDescription(selectedProject.getDescription());
        editingProject.setIsActive(selectedProject.getIsActive());
        showProjectForm = true;
    }

    @Command
    @NotifyChange({"showProjectForm","projects","totalElements"})
    public void saveProject() {
        try {
            if (editingProject.getId() == null) {
                editingProject.setCreatedAt(LocalDateTime.now());
                editingProject.setUpdatedAt(LocalDateTime.now());
                projectService.createProject(editingProject);
                Clients.showNotification("Tạo project thành công", "info", null, "middle_center", 1200);
            } else {
                editingProject.setUpdatedAt(LocalDateTime.now());
                projectService.updateProject(editingProject.getId(), editingProject);
                Clients.showNotification("Cập nhật project thành công", "info", null, "middle_center", 1200);
            }
            showProjectForm = false;
            loadProjects();
        } catch (RuntimeException ex) {
            Clients.showNotification("Lỗi: " + ex.getMessage(), "error", null, "middle_center", 2000);
        }
    }

    @Command
    @NotifyChange({"projects","selectedProject","totalElements"})
    public void deleteProject() {
        if (selectedProject == null) {
            Clients.showNotification("Chưa chọn project để xoá", "info", null, "middle_center", 1200);
            return;
        }
        try {
            projectService.deleteProject(selectedProject.getId());
            Clients.showNotification("Xoá thành công", "info", null, "middle_center", 1200);
            selectedProject = null;
            loadProjects();
        } catch (RuntimeException ex) {
            Clients.showNotification("Lỗi: " + ex.getMessage(), "error", null, "middle_center", 2000);
        }
    }

    @Command
    @NotifyChange({"projects","totalElements","activePage"})
    public void search() {
        activePage = 0; // reset về trang 0
        loadProjects();
    }

    @Command
    @NotifyChange({"projects","totalElements","activePage"})
    public void onPaging(@ContextParam(ContextType.TRIGGER_EVENT) PagingEvent event) {
        this.activePage = event.getActivePage();
        loadProjects();
    }

    @Command
    @NotifyChange("showProjectForm")
    public void cancelForm() {
        showProjectForm = false;
    }
}
