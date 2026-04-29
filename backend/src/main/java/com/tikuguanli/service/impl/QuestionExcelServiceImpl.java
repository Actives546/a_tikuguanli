package com.tikuguanli.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.tikuguanli.entity.Question;
import com.tikuguanli.entity.QuestionCategory;
import com.tikuguanli.service.QuestionCategoryService;
import com.tikuguanli.service.QuestionExcelService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class QuestionExcelServiceImpl implements QuestionExcelService {

    private final QuestionCategoryService questionCategoryService;

    private static final String[] EXPORT_HEADERS = {
            "题目分类", "题目标题", "题目类型", "选项", "答案", "解析", "难度", "分值", "状态"
    };

    private static final String[] TEMPLATE_HEADERS = {
            "题目分类*", "题目标题*", "题目类型*", "选项", "答案*", "解析", "难度", "分值", "状态"
    };

    private static final Map<String, String> TYPE_MAP = new HashMap<>();
    static {
        TYPE_MAP.put("单选题", "SINGLE");
        TYPE_MAP.put("多选题", "MULTIPLE");
        TYPE_MAP.put("判断题", "JUDGE");
        TYPE_MAP.put("填空题", "FILL");
        TYPE_MAP.put("简答题", "ESSAY");
        TYPE_MAP.put("SINGLE", "单选题");
        TYPE_MAP.put("MULTIPLE", "多选题");
        TYPE_MAP.put("JUDGE", "判断题");
        TYPE_MAP.put("FILL", "填空题");
        TYPE_MAP.put("ESSAY", "简答题");
    }

    private static final Map<String, Integer> DIFFICULTY_MAP = new HashMap<>();
    static {
        DIFFICULTY_MAP.put("简单", 1);
        DIFFICULTY_MAP.put("较易", 2);
        DIFFICULTY_MAP.put("中等", 3);
        DIFFICULTY_MAP.put("较难", 4);
        DIFFICULTY_MAP.put("困难", 5);
    }

    private static final Map<String, Integer> STATUS_MAP = new HashMap<>();
    static {
        STATUS_MAP.put("启用", 1);
        STATUS_MAP.put("禁用", 0);
    }

    @Override
    public void exportQuestions(HttpServletResponse response, List<Question> questions) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        try (Workbook workbook = new XSSFWorkbook()) {
            String fileName = URLEncoder.encode("题目数据_" + System.currentTimeMillis(), StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");

            Sheet sheet = workbook.createSheet("题目列表");

            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle contentStyle = createContentStyle(workbook);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < EXPORT_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(EXPORT_HEADERS[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 25 * 256);
            }

            for (int i = 0; i < questions.size(); i++) {
                Question question = questions.get(i);
                Row row = sheet.createRow(i + 1);

                int cellIndex = 0;

                createCell(row, cellIndex++, question.getCategoryName(), contentStyle);
                createCell(row, cellIndex++, question.getTitle(), contentStyle);
                createCell(row, cellIndex++, TYPE_MAP.getOrDefault(question.getType(), question.getType()), contentStyle);
                createCell(row, cellIndex++, formatOptions(question.getOptions()), contentStyle);
                createCell(row, cellIndex++, question.getAnswer(), contentStyle);
                createCell(row, cellIndex++, question.getAnalysis(), contentStyle);
                createCell(row, cellIndex++, getDifficultyText(question.getDifficulty()), contentStyle);
                createCell(row, cellIndex++, question.getScore() != null ? question.getScore().toString() : "", contentStyle);
                createCell(row, cellIndex++, question.getStatus() != null && question.getStatus() == 1 ? "启用" : "禁用", contentStyle);
            }

            try (OutputStream outputStream = response.getOutputStream()) {
                workbook.write(outputStream);
            }
        } catch (IOException e) {
            throw new RuntimeException("导出Excel失败: " + e.getMessage());
        }
    }

    @Override
    public List<Question> importQuestions(MultipartFile file) {
        List<Question> questions = new ArrayList<>();
        Map<String, Long> categoryMap = buildCategoryMap();

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isRowEmpty(row)) {
                    continue;
                }

                Question question = parseQuestionRow(row, categoryMap);
                if (question != null) {
                    questions.add(question);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("导入Excel失败: " + e.getMessage());
        }

        return questions;
    }

    @Override
    public void downloadTemplate(HttpServletResponse response) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        try (Workbook workbook = new XSSFWorkbook()) {
            String fileName = URLEncoder.encode("题目导入模板", StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");

            Sheet sheet = workbook.createSheet("题目列表");

            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle requiredStyle = createRequiredStyle(workbook);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < TEMPLATE_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(TEMPLATE_HEADERS[i]);
                if (TEMPLATE_HEADERS[i].contains("*")) {
                    cell.setCellStyle(requiredStyle);
                } else {
                    cell.setCellStyle(headerStyle);
                }
                sheet.setColumnWidth(i, 25 * 256);
            }

            Row exampleRow = sheet.createRow(1);
            List<QuestionCategory> categories = questionCategoryService.getCategoryList();
            String exampleCategory = categories != null && !categories.isEmpty() ? categories.get(0).getName() : "单选题";

            exampleRow.createCell(0).setCellValue(exampleCategory);
            exampleRow.createCell(1).setCellValue("这是一个示例题目？");
            exampleRow.createCell(2).setCellValue("单选题");
            exampleRow.createCell(3).setCellValue("A.选项1\nB.选项2\nC.选项3\nD.选项4");
            exampleRow.createCell(4).setCellValue("A");
            exampleRow.createCell(5).setCellValue("这是题目的解析内容");
            exampleRow.createCell(6).setCellValue("中等");
            exampleRow.createCell(7).setCellValue("1.0");
            exampleRow.createCell(8).setCellValue("启用");

            Row hintRow = sheet.createRow(2);
            hintRow.setHeight((short) 500);
            Cell hintCell = hintRow.createCell(0);
            hintCell.setCellValue("说明：\n1. 带*号为必填项\n2. 题目类型可选：单选题、多选题、判断题、填空题、简答题\n3. 难度可选：简单、较易、中等、较难、困难\n4. 状态可选：启用、禁用\n5. 选项格式：每行一个选项，如A.选项1\\nB.选项2");
            CellStyle hintStyle = workbook.createCellStyle();
            hintStyle.setWrapText(true);
            Font hintFont = workbook.createFont();
            hintFont.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
            hintFont.setFontHeightInPoints((short) 10);
            hintStyle.setFont(hintFont);
            hintCell.setCellStyle(hintStyle);

            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(2, 2, 0, TEMPLATE_HEADERS.length - 1));

            try (OutputStream outputStream = response.getOutputStream()) {
                workbook.write(outputStream);
            }
        } catch (IOException e) {
            throw new RuntimeException("下载模板失败: " + e.getMessage());
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);

        return style;
    }

    private CellStyle createRequiredStyle(Workbook workbook) {
        CellStyle style = createHeaderStyle(workbook);
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.RED.getIndex());
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        return style;
    }

    private CellStyle createContentStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setWrapText(true);
        return style;
    }

    private void createCell(Row row, int index, String value, CellStyle style) {
        Cell cell = row.createCell(index);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }

    private String formatOptions(String options) {
        if (!StringUtils.hasText(options)) {
            return "";
        }
        try {
            JSONArray jsonArray = JSON.parseArray(options);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                sb.append(obj.getString("label")).append(".").append(obj.getString("content"));
                if (i < jsonArray.size() - 1) {
                    sb.append("\n");
                }
            }
            return sb.toString();
        } catch (Exception e) {
            return options;
        }
    }

    private String getDifficultyText(Integer difficulty) {
        if (difficulty == null) return "中等";
        switch (difficulty) {
            case 1: return "简单";
            case 2: return "较易";
            case 3: return "中等";
            case 4: return "较难";
            case 5: return "困难";
            default: return "中等";
        }
    }

    private Map<String, Long> buildCategoryMap() {
        Map<String, Long> map = new HashMap<>();
        List<QuestionCategory> categories = questionCategoryService.getCategoryList();
        if (categories != null) {
            for (QuestionCategory category : categories) {
                if (category.getDeleted() == 0) {
                    map.put(category.getName(), category.getId());
                }
            }
        }
        return map;
    }

    private boolean isRowEmpty(Row row) {
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }

    private Question parseQuestionRow(Row row, Map<String, Long> categoryMap) {
        Question question = new Question();

        String categoryName = getCellValue(row.getCell(0));
        if (!StringUtils.hasText(categoryName)) {
            throw new RuntimeException("第" + (row.getRowNum() + 1) + "行：题目分类不能为空");
        }
        Long categoryId = categoryMap.get(categoryName);
        if (categoryId == null) {
            throw new RuntimeException("第" + (row.getRowNum() + 1) + "行：题目分类 \"" + categoryName + "\" 不存在");
        }
        question.setCategoryId(categoryId);

        String title = getCellValue(row.getCell(1));
        if (!StringUtils.hasText(title)) {
            throw new RuntimeException("第" + (row.getRowNum() + 1) + "行：题目标题不能为空");
        }
        question.setTitle(title);

        String typeText = getCellValue(row.getCell(2));
        if (!StringUtils.hasText(typeText)) {
            throw new RuntimeException("第" + (row.getRowNum() + 1) + "行：题目类型不能为空");
        }
        String type = TYPE_MAP.get(typeText);
        if (type == null) {
            throw new RuntimeException("第" + (row.getRowNum() + 1) + "行：题目类型 \"" + typeText + "\" 不支持");
        }
        question.setType(type);

        String optionsText = getCellValue(row.getCell(3));
        if (StringUtils.hasText(optionsText)) {
            question.setOptions(parseOptionsText(optionsText));
        }

        String answer = getCellValue(row.getCell(4));
        if (!StringUtils.hasText(answer)) {
            throw new RuntimeException("第" + (row.getRowNum() + 1) + "行：答案不能为空");
        }
        question.setAnswer(answer);

        String analysis = getCellValue(row.getCell(5));
        if (StringUtils.hasText(analysis)) {
            question.setAnalysis(analysis);
        }

        String difficultyText = getCellValue(row.getCell(6));
        if (StringUtils.hasText(difficultyText)) {
            Integer difficulty = DIFFICULTY_MAP.get(difficultyText);
            if (difficulty != null) {
                question.setDifficulty(difficulty);
            }
        }
        if (question.getDifficulty() == null) {
            question.setDifficulty(3);
        }

        String scoreText = getCellValue(row.getCell(7));
        if (StringUtils.hasText(scoreText)) {
            try {
                question.setScore(new BigDecimal(scoreText.trim()));
            } catch (NumberFormatException e) {
                question.setScore(BigDecimal.ONE);
            }
        } else {
            question.setScore(BigDecimal.ONE);
        }

        String statusText = getCellValue(row.getCell(8));
        if (StringUtils.hasText(statusText)) {
            Integer status = STATUS_MAP.get(statusText);
            if (status != null) {
                question.setStatus(status);
            }
        }
        if (question.getStatus() == null) {
            question.setStatus(1);
        }

        question.setSort(0);
        question.setCreateTime(LocalDateTime.now());
        question.setUpdateTime(LocalDateTime.now());
        question.setDeleted(0);

        return question;
    }

    private String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toString();
                }
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return String.valueOf((long) cell.getNumericCellValue());
                } catch (Exception e) {
                    return cell.getStringCellValue();
                }
            default:
                return "";
        }
    }

    private String parseOptionsText(String optionsText) {
        if (!StringUtils.hasText(optionsText)) {
            return null;
        }
        String[] lines = optionsText.split("\\n");
        JSONArray jsonArray = new JSONArray();
        String[] labels = {"A", "B", "C", "D", "E", "F", "G", "H"};
        int index = 0;
        for (String line : lines) {
            line = line.trim();
            if (!StringUtils.hasText(line)) {
                continue;
            }
            String label;
            String content;
            int dotIndex = line.indexOf('.');
            if (dotIndex > 0 && dotIndex <= 3) {
                label = line.substring(0, dotIndex).trim().toUpperCase();
                content = line.substring(dotIndex + 1).trim();
            } else {
                label = labels[index % labels.length];
                content = line;
            }
            JSONObject option = new JSONObject();
            option.put("label", label);
            option.put("content", content);
            jsonArray.add(option);
            index++;
        }
        return jsonArray.toJSONString();
    }
}
