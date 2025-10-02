package com.example.clockify;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.zkoss.zk.ui.http.DHtmlLayoutServlet;
import org.zkoss.zk.au.http.DHtmlUpdateServlet;

@Configuration
public class ZKConfig {

    @Bean
    public ServletRegistrationBean<DHtmlLayoutServlet> zkLoader() {
        ServletRegistrationBean<DHtmlLayoutServlet> bean =
                new ServletRegistrationBean<>(new DHtmlLayoutServlet(), "*.zul");
        bean.addInitParameter("update-uri", "/zkau");
        bean.setLoadOnStartup(1);
        return bean;
    }

    @Bean
    public ServletRegistrationBean<DHtmlUpdateServlet> auEngine() {
        return new ServletRegistrationBean<>(new DHtmlUpdateServlet(), "/zkau/*");
    }
}
