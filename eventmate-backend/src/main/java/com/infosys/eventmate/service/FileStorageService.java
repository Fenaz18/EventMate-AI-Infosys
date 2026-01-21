package com.infosys.eventmate.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    private final Path fileStorageLocation;

    public FileStorageService() {
        // Get the current working directory
        String currentPath = System.getProperty("user.dir");
        System.out.println("Current working directory: " + currentPath);

        // Create uploads folder path
//        this.fileStorageLocation = Paths.get(currentPath, "uploads", "events")
//                .toAbsolutePath()
//                .normalize();
        this.fileStorageLocation = Paths.get("uploads/events")
                .toAbsolutePath().normalize();


        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }


    public String storeFile(MultipartFile file) {
        System.out.println("=== Starting file upload ===");

        // Validate file
        String fileName = file.getOriginalFilename();
        System.out.println("Original filename: " + fileName);

        if (fileName == null || fileName.isEmpty()) {
            throw new RuntimeException("File name is empty");
        }

        // Check if file is empty
        if (file.isEmpty()) {
            throw new RuntimeException("Failed to store empty file " + fileName);
        }

        System.out.println("File size: " + file.getSize() + " bytes");

        // Check file extension
        String extension = "";
        int lastDotIndex = fileName.lastIndexOf(".");
        if (lastDotIndex > 0) {
            extension = fileName.substring(lastDotIndex).toLowerCase();
        }

        System.out.println("File extension: " + extension);

        if (!extension.equals(".jpg") && !extension.equals(".jpeg") && !extension.equals(".png")) {
            throw new RuntimeException("Only JPG, JPEG, and PNG files are allowed");
        }

        // Generate unique filename
        String uniqueFileName = UUID.randomUUID().toString() + extension;
        System.out.println("Generated unique filename: " + uniqueFileName);

        try {
            // Get target location
            Path targetLocation = this.fileStorageLocation.resolve(uniqueFileName);
            System.out.println("Target location: " + targetLocation.toString());

            // Check if parent directory exists and is writable
            File parentDir = targetLocation.getParent().toFile();
            System.out.println("Parent directory exists: " + parentDir.exists());
            System.out.println("Parent directory is writable: " + parentDir.canWrite());

            // Copy file to the target location
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // Verify file was created
            File savedFile = targetLocation.toFile();
            System.out.println("File created successfully: " + savedFile.exists());
            System.out.println("Saved file size: " + savedFile.length() + " bytes");
            System.out.println("=== File upload completed ===");

            return uniqueFileName;

        } catch (IOException ex) {
            System.err.println("ERROR during file upload:");
            System.err.println("Error message: " + ex.getMessage());
            ex.printStackTrace();
            throw new RuntimeException("Could not store file " + fileName + ". Please try again!", ex);
        }
    }

    public void deleteFile(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            boolean deleted = Files.deleteIfExists(filePath);
            System.out.println("File deleted: " + fileName + " (success: " + deleted + ")");
        } catch (IOException ex) {
            System.err.println("Could not delete file " + fileName);
            ex.printStackTrace();
            throw new RuntimeException("Could not delete file " + fileName, ex);
        }
    }

    public Path getFileStorageLocation() {
        return this.fileStorageLocation;
    }
}