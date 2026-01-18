package com.lidigu.clone.file;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static java.io.File.separator;
import static java.lang.System.currentTimeMillis;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileService {
        @Value("${spring.application.file.upload.media-output-dir}")
        private String fileUploadPath;

    public String saveFile(
          @NonNull MultipartFile sourceFile,
           @NonNull String userId) {
        final String fileUploadSubPath = fileUploadPath + separator + userId;
        return uploadFile(sourceFile, fileUploadSubPath);
    }
    private String uploadFile(

          @NonNull  MultipartFile sourceFile,
          @NonNull  String fileUploadSubPath) {
        final String finalUploadPath = fileUploadPath + separator + fileUploadSubPath;
        File targetFolder = new File(finalUploadPath);
        if (!targetFolder.exists()) {
            boolean folderCreated = targetFolder.mkdirs();
            if (!folderCreated) {
                log.warn("Could not create the folder {}.", finalUploadPath);
                return null;
            }
        }
        final String fileExtension = getFileExtension(sourceFile.getOriginalFilename());
        String targetFilePath = fileUploadPath + separator + currentTimeMillis() + fileExtension;
        Path targetPath = Paths.get( targetFilePath);
        try {
            Files.write(targetPath,sourceFile.getBytes());
            log.info("File {} has been uploaded.", targetFilePath);
            return targetFilePath;
        }catch (IOException e){
            log.error("Could not save file {}",targetFilePath,e);
        }
        return null;
    }

    private String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
          return "";
        }
        return filename.substring(lastDotIndex + 1).toLowerCase();
    }

}
