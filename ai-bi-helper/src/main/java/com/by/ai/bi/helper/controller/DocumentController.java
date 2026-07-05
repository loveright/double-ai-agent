package com.by.ai.bi.helper.controller;

import com.by.ai.bi.helper.service.DocumentService;
import com.by.ai.common.domain.vo.R;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/5/21 21:22
 */
@RestController
@RequestMapping("/document")
public class DocumentController {

    @Resource
    private DocumentService documentService;

    @GetMapping("/upload")
    public R upload(MultipartFile file) {
        documentService.handleDocument(file);
        return R.success();
    }
}
