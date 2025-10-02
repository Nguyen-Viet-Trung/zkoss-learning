package com.example.clockify.viewmodel;

import com.example.clockify.entity.User;
import com.example.clockify.service.UserService;
import lombok.Getter;
import lombok.Setter;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.zkoss.bind.annotation.*;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zkplus.spring.DelegatingVariableResolver;
import org.zkoss.zk.ui.select.annotation.VariableResolver;
import org.zkoss.zk.ui.select.annotation.WireVariable;

import java.time.LocalDateTime;
import java.util.List;

@VariableResolver(DelegatingVariableResolver.class)
public class UserViewModel extends IndexViewModel{

    @WireVariable
    private UserService userService;

    @Getter
    private List<User> users;

    @Getter
    @Setter
    private User selectedUser;

    @Getter
    @Setter
    private User editingUser;

    @Getter
    @Setter
    private boolean showUserForm = false;

    @Getter
    @Setter
    private String searchKeyword;

    @Init
    public void init() {
        loadUsers();
    }

    @Getter
    @Setter
    private int pageSize = 10; // mặc định 10 bản ghi

    @Getter
    @Setter
    private int activePage = 0; // trang hiện tại (bắt đầu từ 0)

    @Getter
    private long totalSize; // tổng số user

    private void loadUsers() {
        Page<User> page = userService.getAllUsersPagination(PageRequest.of(activePage, pageSize));
        users = page.getContent();
        totalSize = page.getTotalElements();
    }

    @Command
    @NotifyChange({ "users", "totalSize", "activePage" })
    public void onPaging(@BindingParam("page") int page) {
        this.activePage = page;
        loadUsers();
    }

    @Command
    @NotifyChange({ "showUserForm", "editingUser" })
    public void openAddUser() {
        editingUser = new User();
        // default values
        editingUser.setRole(User.Role.EMPLOYEE);
        showUserForm = true;
    }

    @Command
    @NotifyChange({ "showUserForm", "users", "selectedUser" })
    public void openEditUser() {
        if (selectedUser == null) {
            Clients.showNotification("Vui lòng chọn user để chỉnh sửa", "info", null, "middle_center", 1500);
            return;
        }
        // clone selected to editing (so cancel won't change list immediately)
        editingUser = new User();
        editingUser.setId(selectedUser.getId());
        editingUser.setFullName(selectedUser.getFullName());
        editingUser.setEmail(selectedUser.getEmail());
        editingUser.setPasswordHash(selectedUser.getPasswordHash());
        editingUser.setRole(selectedUser.getRole());
        showUserForm = true;
    }

    @Command
    @NotifyChange({ "showUserForm", "users", "selectedUser" })
    public void saveUser() {
        try {
            if (editingUser.getId() == null) {
                // create
                editingUser.setCreatedAt(LocalDateTime.now());
                editingUser.setUpdatedAt(LocalDateTime.now());
                userService.createUser(editingUser);
                Clients.showNotification("Tạo user thành công", "info", null, "middle_center", 1200);
            } else {
                // update
                editingUser.setUpdatedAt(LocalDateTime.now());
                userService.updateUser(editingUser.getId(), editingUser);
                Clients.showNotification("Cập nhật user thành công", "info", null, "middle_center", 1200);
            }
            showUserForm = false;
            selectedUser = null;
            loadUsers();
        } catch (RuntimeException ex) {
            Clients.showNotification("Lỗi: " + ex.getMessage(), "error", null, "middle_center", 2000);
        }
    }

    @Command
    @NotifyChange({ "users", "selectedUser" })
    public void deleteUser() {
        if (selectedUser == null) {
            Clients.showNotification("Chưa chọn user để xoá", "info", null, "middle_center", 1200);
            return;
        }
        try {
            userService.deleteUser(selectedUser.getId());
            Clients.showNotification("Xoá thành công", "info", null, "middle_center", 1200);
            selectedUser = null;
            loadUsers();
        } catch (RuntimeException ex) {
            Clients.showNotification("Lỗi: " + ex.getMessage(), "error", null, "middle_center", 2000);
        }
    }

    @Command
    @NotifyChange("users")
    public void search() {
        if (searchKeyword == null || searchKeyword.trim().isEmpty()) {
            loadUsers();
            return;
        }
        String kw = searchKeyword.trim().toLowerCase();
        users = userService.getAllUsers().stream()
                .filter(u -> u.getFullName().toLowerCase().contains(kw)
                        || u.getEmail().toLowerCase().contains(kw))
                .toList();
    }

    @Command
    @NotifyChange("showUserForm")
    public void cancelForm() {
        showUserForm = false;
    }
}
