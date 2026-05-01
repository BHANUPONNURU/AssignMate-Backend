package com.assignmate.backend.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {
  @Value("${app.upload-dir}")
  private String uploadDir;

  public String save(MultipartFile file, String folder) {
    try {
      Path targetFolder = Paths.get(uploadDir, folder);
      Files.createDirectories(targetFolder);
      String storedName = UUID.randomUUID() + "-" + file.getOriginalFilename().replace(" ", "_");
      Path targetPath = targetFolder.resolve(storedName);
      Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
      return folder + "/" + storedName;
    } catch (IOException ex) {
      throw new RuntimeException("Unable to store file.");
    }
  }
}
