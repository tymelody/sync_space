package com.syncspace.controller;

import com.syncspace.dto.Result;
import com.syncspace.service.FileService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        return Result.ok(fileService.upload(file));
    }

    @PostMapping("/upload/batch")
    public Result<List<String>> batchUpload(@RequestParam("files") MultipartFile[] files) throws IOException {
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            urls.add(fileService.upload(file));
        }
        return Result.ok(urls);
    }
}
