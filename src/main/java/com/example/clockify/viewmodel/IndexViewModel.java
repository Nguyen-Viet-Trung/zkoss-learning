package com.example.clockify.viewmodel;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.core.GrantedAuthority;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.Init;
import org.zkoss.bind.annotation.NotifyChange;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.select.annotation.VariableResolver;
import org.zkoss.zkplus.spring.DelegatingVariableResolver;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import lombok.Getter;
import lombok.Setter;

@VariableResolver(DelegatingVariableResolver.class)
public class IndexViewModel {

    @Getter
    private String nowUser;

    @Getter
    @Setter
    private boolean admin;


    @Init
    @NotifyChange({"nowUser", "admin"})
    public void init() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            nowUser = authentication.getName(); // email/username

            // Kiểm tra role ADMIN
            admin = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch(role -> role.equals("ROLE_ADMIN"));
        } else {
            nowUser = "Khách";
            admin = false;
        }
    }

    @Command
    @NotifyChange({"nowUser", "admin"})
    public void logout() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            HttpServletRequest request = (HttpServletRequest) Executions.getCurrent().getNativeRequest();
            HttpServletResponse response = (HttpServletResponse) Executions.getCurrent().getNativeResponse();
            new SecurityContextLogoutHandler().logout(request, response, auth);
        }

        // clear ZK session
        HttpServletRequest request = (HttpServletRequest) Executions.getCurrent().getNativeRequest();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();

        // redirect về login
        Executions.sendRedirect("/login.zul");
    }
}
