package com.tikuguanli.controller;

import com.tikuguanli.common.Result;
import com.tikuguanli.entity.QuestionCategory;
import com.tikuguanli.service.QuestionCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/question/category")
@RequiredArgsConstructor
public class QuestionCategoryController {

    private final QuestionCategoryService questionCategoryService;

    @GetMapping("/tree")
    public Result<List<QuestionCategory>> getCategoryTree() {
        List<QuestionCategory> categoryTree = questionCategoryService.getCategoryTree();
        return Result.success(categoryTree);
    }

    @GetMapping("/list")
    public Result<List<QuestionCategory>> getCategoryList() {
        List<QuestionCategory> categoryList = questionCategoryService.getCategoryList();
        return Result.success(categoryList);
    }

    @GetMapping("/{id}")
    public Result<QuestionCategory> getCategory(@PathVariable Long id) {
        QuestionCategory category = questionCategoryService.getById(id);
        if (category == null || category.getDeleted() == 1) {
            return Result.error("分类不存在");
        }
        return Result.success(category);
    }

    @PostMapping
    public Result<String> createCategory(@RequestBody QuestionCategory category) {
        questionCategoryService.createCategory(category);
        return Result.success("创建成功");
    }

    @PutMapping
    public Result<String> updateCategory(@RequestBody QuestionCategory category) {
        questionCategoryService.updateCategory(category);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteCategory(@PathVariable Long id,
            @RequestParam(required = false, defaultValue = "false") Boolean cascade) {
        if (cascade != null && cascade) {
            questionCategoryService.deleteCategoryWithCascade(id);
        } else {
            questionCategoryService.deleteCategory(id);
        }
        return Result.success("删除成功");
    }

    @GetMapping("/{id}/children")
    public Result<List<QuestionCategory>> getChildren(@PathVariable Long id) {
        List<QuestionCategory> children = questionCategoryService.getAllChildren(id);
        return Result.success(children);
    }

    @GetMapping("/{id}/has-questions")
    public Result<Boolean> hasQuestions(@PathVariable Long id) {
        boolean hasQuestions = questionCategoryService.hasQuestions(id);
        return Result.success(hasQuestions);
    }

    @PutMapping("/sort")
    public Result<String> updateSort(@RequestParam Long id, @RequestParam Integer sort) {
        questionCategoryService.updateSort(id, sort);
        return Result.success("排序更新成功");
    }

    @PutMapping("/move")
    public Result<String> moveCategory(@RequestParam Long id, @RequestParam Long newParentId) {
        questionCategoryService.moveCategory(id, newParentId);
        return Result.success("移动成功");
    }

    @PutMapping("/move-position")
    public Result<String> moveWithPosition(
            @RequestParam Long sourceId,
            @RequestParam Long targetId,
            @RequestParam String position) {
        questionCategoryService.moveWithPosition(sourceId, targetId, position);
        return Result.success("移动成功");
    }
}
