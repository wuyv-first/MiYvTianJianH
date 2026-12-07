package com.miyvtianjianh.controller;

import com.miyvtianjianh.common.ApiResponse;
import com.miyvtianjianh.common.BusinessException;
import com.miyvtianjianh.common.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/upload")
public class FileController {

    private static final long MAX_SIZE = 10L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp", "bmp");
    private static final Set<String> ALLOWED_DIR = Set.of("comments", "products");
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("yyyyMM");

    @Value("${upload.dir:./uploads}")
    private String uploadDir;

    @Value("${upload.url-prefix:/uploads}")
    private String urlPrefix;

    @PostMapping("/image")
    public ApiResponse<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file,
                                                       @RequestParam(value = "dir", required = false) String dir) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请选择要上传的图片");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "图片大小不能超过 10MB");
        }
        String ext = extensionOf(file.getOriginalFilename());
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "仅支持 jpg/png/gif/webp/bmp 格式的图片");
        }
        String biz = dir == null || dir.isBlank() ? "comments" : dir.trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_DIR.contains(biz)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "不支持的图片分类");
        }

        String sub = biz + "/" + LocalDate.now().format(MONTH);
        Path targetDir = Paths.get(uploadDir, sub).toAbsolutePath().normalize();
        String name = UUID.randomUUID().toString().replace("-", "").toLowerCase(Locale.ROOT) + "." + ext;
        try {
            Files.createDirectories(targetDir);
            file.transferTo(targetDir.resolve(name));
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.SERVER_ERROR, "图片保存失败");
        }

        Map<String, String> data = new LinkedHashMap<>();
        data.put("url", urlPrefix + "/" + sub + "/" + name);
        return ApiResponse.ok(data);
    }

    private String extensionOf(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) return "";
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}