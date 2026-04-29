package com.tikuguanli.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tikuguanli.entity.Question;
import com.tikuguanli.entity.QuestionCategory;
import com.tikuguanli.mapper.QuestionMapper;
import com.tikuguanli.service.QuestionCategoryService;
import com.tikuguanli.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {

    private final QuestionCategoryService questionCategoryService;

    @Override
    public Page<Question> getQuestionPage(Page<Question> page, Long categoryId, String keyword, Integer difficulty, Integer status) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Question::getDeleted, 0);

        if (categoryId != null && categoryId > 0) {
            wrapper.eq(Question::getCategoryId, categoryId);
        }

        if (StringUtils.hasText(keyword)) {
            wrapper.like(Question::getTitle, keyword);
        }

        if (difficulty != null) {
            wrapper.eq(Question::getDifficulty, difficulty);
        }

        if (status != null) {
            wrapper.eq(Question::getStatus, status);
        }

        wrapper.orderByAsc(Question::getSort)
                .orderByDesc(Question::getCreateTime);

        Page<Question> result = this.page(page, wrapper);

        for (Question question : result.getRecords()) {
            fillCategoryInfo(question);
        }

        return result;
    }

    @Override
    public Question getQuestionWithCategory(Long id) {
        Question question = this.getById(id);
        if (question == null || question.getDeleted() == 1) {
            return null;
        }
        fillCategoryInfo(question);
        return question;
    }

    private void fillCategoryInfo(Question question) {
        if (question.getCategoryId() != null && question.getCategoryId() > 0) {
            QuestionCategory category = questionCategoryService.getById(question.getCategoryId());
            if (category != null && category.getDeleted() == 0) {
                question.setCategoryName(category.getName());
                question.setCategory(category);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createQuestion(Question question) {
        if (question.getCategoryId() == null || question.getCategoryId() <= 0) {
            throw new RuntimeException("请选择题目分类信息");
        }

        QuestionCategory category = questionCategoryService.getById(question.getCategoryId());
        if (category == null || category.getDeleted() == 1) {
            throw new RuntimeException("题目分类不存在");
        }

        if (!StringUtils.hasText(question.getTitle())) {
            throw new RuntimeException("请输入题目标题");
        }

        question.setType(question.getType() == null ? "SINGLE" : question.getType());
        question.setDifficulty(question.getDifficulty() == null ? 3 : question.getDifficulty());
        question.setScore(question.getScore() == null ? BigDecimal.ONE : question.getScore());
        question.setSort(question.getSort() == null ? getNextSort() : question.getSort());
        question.setStatus(question.getStatus() == null ? 1 : question.getStatus());
        question.setCreateTime(LocalDateTime.now());
        question.setUpdateTime(LocalDateTime.now());
        question.setDeleted(0);

        return this.save(question);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateQuestion(Question question) {
        Question existing = this.getById(question.getId());
        if (existing == null || existing.getDeleted() == 1) {
            throw new RuntimeException("该题目不存在");
        }

        if (question.getCategoryId() != null && question.getCategoryId() > 0) {
            QuestionCategory category = questionCategoryService.getById(question.getCategoryId());
            if (category == null || category.getDeleted() == 1) {
                throw new RuntimeException("题目分类不存在");
            }
        }

        question.setUpdateTime(LocalDateTime.now());
        return this.updateById(question);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteQuestion(Long id) {
        Question question = this.getById(id);
        if (question == null || question.getDeleted() == 1) {
            throw new RuntimeException("题目不存在");
        }

        question.setDeleted(1);
        question.setUpdateTime(LocalDateTime.now());
        return this.updateById(question);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteQuestions(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new RuntimeException("请选择要删除的题目");
        }

        for (Long id : ids) {
            deleteQuestion(id);
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(Long id, Integer status) {
        Question question = this.getById(id);
        if (question == null || question.getDeleted() == 1) {
            throw new RuntimeException("题目不存在");
        }

        question.setStatus(status);
        question.setUpdateTime(LocalDateTime.now());
        return this.updateById(question);
    }

    @Override
    public List<Question> getQuestionsByCategoryId(Long categoryId) {
        return this.list(new LambdaQueryWrapper<Question>()
                .eq(Question::getCategoryId, categoryId)
                .eq(Question::getDeleted, 0)
                .orderByAsc(Question::getSort)
                .orderByDesc(Question::getCreateTime));
    }

    private Integer getNextSort() {
        Question maxSort = this.getOne(new LambdaQueryWrapper<Question>()
                .eq(Question::getDeleted, 0)
                .orderByDesc(Question::getSort)
                .last("LIMIT 1"));

        return maxSort != null && maxSort.getSort() != null ? maxSort.getSort() + 1 : 0;
    }
}
