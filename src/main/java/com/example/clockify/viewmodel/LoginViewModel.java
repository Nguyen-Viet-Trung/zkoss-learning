package com.example.clockify.viewmodel;

import com.example.clockify.entity.User;
import com.example.clockify.service.UserService;
import lombok.Getter;
import lombok.Setter;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.NotifyChange;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.select.annotation.VariableResolver;
import org.zkoss.zk.ui.select.annotation.WireVariable;
import org.zkoss.zkplus.spring.DelegatingVariableResolver;

@VariableResolver(DelegatingVariableResolver.class)
public class LoginViewModel {

    @Getter @Setter
    private String account;

    @Getter @Setter
    private String password;

    @Getter @Setter
    private String errorMessage;

    @WireVariable
    private UserService userService;

    @Command
    @NotifyChange("errorMessage")
    public void login() {
        boolean isLoginSuccess = userService.doLogin(account, password);

        if (isLoginSuccess) {
            // Đăng nhập thành công → điều hướng sang trang chính
            Executions.sendRedirect("/index.zul");
        } else {
            // Sai tài khoản hoặc mật khẩu
            errorMessage = "Tài khoản hoặc mật khẩu không đúng!";
        }
    }
}
