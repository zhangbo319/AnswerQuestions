package com.zhangbo.exam.domain.question.service;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;

final class QuestionBankImportTestFileFactory {

    private QuestionBankImportTestFileFactory() {
    }

    static MockMultipartFile buildQuestionBankExcelFile(String fileName, String[] header, String[][] rows) throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("questions");
            int rowIndex = 0;
            if (header != null) {
                var headerRow = sheet.createRow(rowIndex++);
                for (int i = 0; i < header.length; i++) {
                    headerRow.createCell(i).setCellValue(header[i]);
                }
            }
            for (String[] rowData : rows) {
                var row = sheet.createRow(rowIndex++);
                for (int i = 0; i < rowData.length; i++) {
                    row.createCell(i).setCellValue(rowData[i]);
                }
            }
            workbook.write(outputStream);
            return new MockMultipartFile(
                    "file",
                    fileName,
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    outputStream.toByteArray()
            );
        }
    }
}
