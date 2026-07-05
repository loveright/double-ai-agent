package com.by.ai.bi.helper.service.impl;

import com.by.ai.bi.helper.service.DocumentService;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/5/21 21:35
 */
public class DocumentServiceImpl implements DocumentService {

    /**
     * 业务逻辑
     * 1. 读取文档
     * 2. 进行文档的拆分，拆成不同的块
     * 3. 借助向量大模型将文本块转成量
     * 4. 入库
     * @param file
     */
    @Override
    public void handleDocument(MultipartFile file) {
        // 1. 读取文档
        TikaDocumentReader documentReader = new TikaDocumentReader(file.getResource());
        List<Document> documents = documentReader.get();
    }
}
