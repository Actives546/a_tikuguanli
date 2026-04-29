package com.tikuguanli.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tikuguanli.common.Result;
import com.tikuguanli.entity.Question;
import com.tikuguanli.service.QuestionExcelService;
import com.tikuguanli.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

@RestController
@RequestMapping("/api/question")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;
    private final QuestionExcelService questionExcelService;

    @GetMapping("/page")
    public Result<Page<Question>> getQuestionPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(required = false) Integer status) {
        Page<Question> page = new Page<>(current, size);
        Page<Question> result = questionService.getQuestionPage(page, categoryId, keyword, difficulty, status);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Question> getQuestion(@PathVariable Long id) {
        Question question = questionService.getQuestionWithCategory(id);
        if (question == null) {
            return Result.error("题目不存在");
        }
        return Result.success(question);
    }

    @PostMapping
    public Result<String> createQuestion(@RequestBody Question question) {
        questionService.createQuestion(question);
        return Result.success("创建成功");
    }

    @PutMapping
    public Result<String> updateQuestion(@RequestBody Question question) {
        questionService.updateQuestion(question);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return Result.success("删除成功");
    }

    @DeleteMapping("/batch")
    public Result<String> batchDeleteQuestions(@RequestBody List<Long> ids) {
        questionService.batchDeleteQuestions(ids);
        return Result.success("批量删除成功");
    }

    @PutMapping("/status")
    public Result<String> updateStatus(@RequestParam Long id, @RequestParam Integer status) {
        questionService.updateStatus(id, status);
        return Result.success("状态更新成功");
    }

    @GetMapping("/category/{categoryId}")
    public Result<List<Question>> getQuestionsByCategoryId(@PathVariable Long categoryId) {
        List<Question> questions = questionService.getQuestionsByCategoryId(categoryId);
        return Result.success(questions);
    }

    @GetMapping("/export")
    public void exportQuestions(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) List<Long> ids,
            HttpServletResponse response) {
        List<Question> questions;
        if (ids != null && !ids.isEmpty()) {
            questions = questionService.listByIds(ids);
            for (Question question : questions) {
                if (question.getCategoryId() != null && question.getCategoryId() > 0) {
                    question.setCategoryName(questionService.getQuestionWithCategory(question.getId()).getCategoryName());
                }
            }
        } else {
            Page<Question> page = new Page<>(1, 10000);
            Page<Question> result = questionService.getQuestionPage(page, categoryId, keyword, difficulty, status);
            questions = result.getRecords();
        }
        questionExcelService.exportQuestions(response, questions);
    }

    @PostMapping("/import")
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> importQuestions(@RequestParam("file") MultipartFile file) {
        List<Question> questions = questionExcelService.importQuestions(file);
        int count = 0;
        for (Question question : questions) {
            questionService.createQuestion(question);
            count++;
        }
        return Result.success("成功导入 " + count + " 道题目", count);
    }

    @GetMapping("/template")
    public void downloadTemplate(HttpServletResponse response) {
        questionExcelService.downloadTemplate(response);
    }
}
