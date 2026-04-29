package com.tikuguanli.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tikuguanli.entity.Question;

import java.util.List;

public interface QuestionService extends IService<Question> {

    Page<Question> getQuestionPage(Page<Question> page, Long categoryId, String keyword, Integer difficulty, Integer status);

    Question getQuestionWithCategory(Long id);

    boolean createQuestion(Question question);

    boolean updateQuestion(Question question);

    boolean deleteQuestion(Long id);

    boolean batchDeleteQuestions(List<Long> ids);

    boolean updateStatus(Long id, Integer status);

    List<Question> getQuestionsByCategoryId(Long categoryId);
}
