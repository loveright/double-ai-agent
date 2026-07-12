package com.by.ai.bi.helper.service.impl;

import com.by.ai.bi.helper.service.DocumentService;
import com.by.ai.bi.helper.spliter.HeadingTextSpliter;
import jakarta.annotation.Resource;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/5/21 21:35
 */
@Service
public class DocumentServiceImpl implements DocumentService {

    @Resource
    private VectorStore vectorStore;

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
        // 1. 读取文档 2. 拆分文档为不同的块
        TikaDocumentReader documentReader = new TikaDocumentReader(file.getResource());
        List<Document> documents = documentReader.get();
        HeadingTextSpliter headingTextSpliter = new HeadingTextSpliter();
        List<Document> split = headingTextSpliter.split(documents);
        // 4. 入库
        vectorStore.add(split);
    }
}
