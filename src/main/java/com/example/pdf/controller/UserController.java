package com.example.pdf.controller;

import com.example.pdf.model.User;
import com.example.pdf.service.UserService;
import com.example.pdf.util.PdfUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * 用户控制器：JSON 查询 + PDF 导出
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final PdfUtil pdfUtil;

    public UserController(UserService userService, PdfUtil pdfUtil) {
        this.userService = userService;
        this.pdfUtil = pdfUtil;
    }

    /**
     * 用户列表（JSON）
     */
    @GetMapping
    public List<User> list(@RequestParam(value = "keyword", required = false) String keyword) {
        return userService.searchByName(keyword);
    }

    /**
     * 用户详细信息（JSON）
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> detail(@PathVariable("id") Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(user);
    }

    /**
     * 用户列表导出 PDF
     */
    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportListPdf(@RequestParam(value = "keyword", required = false) String keyword)
            throws IOException {
        List<User> users = userService.searchByName(keyword);
        byte[] pdfBytes;
        try {
            pdfBytes = pdfUtil.generateUserListPdf(users);
        } catch (Exception e) {
            throw new IOException("生成用户列表 PDF 失败", e);
        }
        String fileName = URLEncoder.encode("用户列表.pdf", "UTF-8");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + fileName)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    /**
     * 用户详细信息导出 PDF
     */
    @GetMapping("/{id}/export/pdf")
    public ResponseEntity<byte[]> exportDetailPdf(@PathVariable("id") Long id) throws IOException {
        User user = userService.getById(id);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        byte[] pdfBytes;
        try {
            pdfBytes = pdfUtil.generateUserDetailPdf(user);
        } catch (Exception e) {
            throw new IOException("生成用户详情 PDF 失败", e);
        }
        String fileName = URLEncoder.encode("用户详细信息-" + user.getName() + ".pdf", "UTF-8");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + fileName)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
