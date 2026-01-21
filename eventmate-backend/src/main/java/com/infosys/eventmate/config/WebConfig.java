package com.infosys.eventmate.config;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Get current working directory
        String currentPath = System.getProperty("user.dir");

        // Determine correct upload path
        Path uploadPath;
        if (currentPath.endsWith("eventmate-project")) {
            uploadPath = Paths.get(currentPath, "eventmate-backend", "uploads", "events");
        } else {
            uploadPath = Paths.get(currentPath, "uploads", "events");
        }

        // Convert to absolute path and ensure it ends with separator
        String absolutePath = uploadPath.toAbsolutePath().normalize().toString();

        // Add file:/// prefix for Windows (important!)
        String resourceLocation = "file:///" + absolutePath.replace("\\", "/") + "/";

        System.out.println("===========================================");
        System.out.println("Configuring resource handler for uploads");
        System.out.println("Absolute path: " + absolutePath);
        System.out.println("Resource location: " + resourceLocation);
        System.out.println("===========================================");

        registry.addResourceHandler("/uploads/events/**")
                .addResourceLocations(resourceLocation);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:3000")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}