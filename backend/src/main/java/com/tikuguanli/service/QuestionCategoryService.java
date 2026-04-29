package com.tikuguanli.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tikuguanli.entity.QuestionCategory;

import java.util.List;

public interface QuestionCategoryService extends IService<QuestionCategory> {

    List<QuestionCategory> getCategoryTree();

    List<QuestionCategory> getCategoryList();

    boolean createCategory(QuestionCategory category);

    boolean updateCategory(QuestionCategory category);

    boolean deleteCategory(Long id);

    boolean updateSort(Long id, Integer sort);

    boolean moveCategory(Long id, Long newParentId);

    boolean moveWithPosition(Long sourceId, Long targetId, String position);
}
