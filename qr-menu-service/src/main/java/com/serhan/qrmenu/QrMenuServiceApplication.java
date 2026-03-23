package com.serhan.qrmenu;

import jakarta.annotation.PostConstruct; // Bunu eklemeyi unutma
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import java.util.TimeZone; // Bunu eklemeyi unutma

@SpringBootApplication(exclude = { SecurityAutoConfiguration.class })
public class QrMenuServiceApplication {

    @PostConstruct
    public void init() {
        // Uygulama başladığında Java'nın varsayılan saat dilimini İstanbul yapar
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Istanbul"));
        System.out.println("Uygulama saat dilimi ayarlandı: " + TimeZone.getDefault().getID());
    }

    public static void main(String[] args) {
        SpringApplication.run(QrMenuServiceApplication.class, args);
    }
}