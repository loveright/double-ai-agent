package com.by.ai.bi.helper.nodes;

import cn.hutool.json.JSONUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/7/14 21:03
 */
@Slf4j
public class ExecSqlAndCreateExcelNode implements NodeAction {

    private final JdbcTemplate jdbcTemplate;

    public ExecSqlAndCreateExcelNode(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 业务逻辑
     * 1. 获取LLM生成的SQL文本
     * 2. 通过jdbcTemplate进行执行SQL
     * 3. 动态生成Excel导出模板文件
     *
     * @param state
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        // 1. 获取LLM生成的sql文本
        String genSQL = state.value("genSQL", "");
        // 2. 通过jdbcTemplete执行sql
        List<Map<String, Object>> maps = jdbcTemplate.queryForList(genSQL);
        log.info("maps=[{}]", JSONUtil.toJsonStr(maps));
        File file = generateExcelFile(maps);
        return Map.of("excelFile", file);
    }

    private File generateExcelFile(List<Map<String, Object>> rows) throws IOException {

        if (rows.size() == 0 || rows.isEmpty()) {
            throw new RuntimeException("SQL查询结果为空，无法生成Excel");
        }

        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("AI生成内容");

        //1.表头
        Map<String, Object> firstRow = rows.get(0);
        List<String> columns = new ArrayList<>(firstRow.keySet());

        //表头行，第一行
        Row header = sheet.createRow(0);
        for (int i = 0; i < columns.size(); i++) {
            header.createCell(i).setCellValue(columns.get(i));
        }

        //2. 数据填充
        for (int r = 0; r < rows.size(); r++) {
            XSSFRow row = sheet.createRow(r + 1);
            Map<String, Object> data = rows.get(r);
            for (int c = 0; c < columns.size(); c++) {
                Object value = data.get(columns.get(c));
                row.createCell(c).setCellValue(value == null ? "" : value.toString());
            }
        }

        // 3. 生成临时文件
        File file = File.createTempFile("report_", ".xlsx");
        // 新特性，已经关闭流了，无需再次关闭
        try (FileOutputStream out = new FileOutputStream(file)) {
            workbook.write(out);
        }

        return file;
    }
}
