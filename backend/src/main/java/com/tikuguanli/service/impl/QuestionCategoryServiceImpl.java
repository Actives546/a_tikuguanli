package com.tikuguanli.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tikuguanli.entity.Question;
import com.tikuguanli.entity.QuestionCategory;
import com.tikuguanli.mapper.QuestionCategoryMapper;
import com.tikuguanli.mapper.QuestionMapper;
import com.tikuguanli.service.QuestionCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuestionCategoryServiceImpl extends ServiceImpl<QuestionCategoryMapper, QuestionCategory> implements QuestionCategoryService {

    private final QuestionMapper questionMapper;

    @Override
    public List<QuestionCategory> getCategoryTree() {
        List<QuestionCategory> allCategories = this.list(new LambdaQueryWrapper<QuestionCategory>()
                .eq(QuestionCategory::getDeleted, 0)
                .orderByAsc(QuestionCategory::getSort)
                .orderByAsc(QuestionCategory::getId));

        return buildCategoryTree(allCategories, 0L);
    }

    @Override
    public List<QuestionCategory> getCategoryList() {
        return this.list(new LambdaQueryWrapper<QuestionCategory>()
                .eq(QuestionCategory::getDeleted, 0)
                .orderByAsc(QuestionCategory::getSort)
                .orderByAsc(QuestionCategory::getId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createCategory(QuestionCategory category) {
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }

        if (category.getParentId() > 0) {
            QuestionCategory parent = this.getById(category.getParentId());
            if (parent == null || parent.getDeleted() == 1) {
                throw new RuntimeException("父分类不存在");
            }
        }

        Long count = this.count(new LambdaQueryWrapper<QuestionCategory>()
                .eq(QuestionCategory::getName, category.getName())
                .eq(QuestionCategory::getParentId, category.getParentId())
                .eq(QuestionCategory::getDeleted, 0));
        if (count > 0) {
            throw new RuntimeException("同级分类下已存在相同名称的分类");
        }

        category.setStatus(category.getStatus() == null ? 1 : category.getStatus());
        category.setSort(category.getSort() == null ? getNextSort(category.getParentId()) : category.getSort());
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        category.setDeleted(0);

        return this.save(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCategory(QuestionCategory category) {
        QuestionCategory existing = this.getById(category.getId());
        if (existing == null || existing.getDeleted() == 1) {
            throw new RuntimeException("分类不存在");
        }

        if (category.getParentId() != null) {
            if (category.getParentId().equals(category.getId())) {
                throw new RuntimeException("不能将自己设为父分类");
            }

            if (isDescendant(category.getParentId(), category.getId())) {
                throw new RuntimeException("不能将分类移动到其子分类下");
            }

            if (category.getParentId() > 0) {
                QuestionCategory newParent = this.getById(category.getParentId());
                if (newParent == null || newParent.getDeleted() == 1) {
                    throw new RuntimeException("新的父分类不存在");
                }
            }
        }

        if (category.getName() != null) {
            Long parentId = category.getParentId() != null ? category.getParentId() : existing.getParentId();
            Long count = this.count(new LambdaQueryWrapper<QuestionCategory>()
                    .eq(QuestionCategory::getName, category.getName())
                    .eq(QuestionCategory::getParentId, parentId)
                    .eq(QuestionCategory::getDeleted, 0)
                    .ne(QuestionCategory::getId, category.getId()));
            if (count > 0) {
                throw new RuntimeException("同级分类下已存在相同名称的分类");
            }
        }

        category.setUpdateTime(LocalDateTime.now());
        return this.updateById(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCategory(Long id) {
        QuestionCategory category = this.getById(id);
        if (category == null || category.getDeleted() == 1) {
            throw new RuntimeException("分类不存在");
        }

        if (hasQuestions(id)) {
            throw new RuntimeException("该分类下存在题目，不能删除");
        }

        List<QuestionCategory> children = this.list(new LambdaQueryWrapper<QuestionCategory>()
                .eq(QuestionCategory::getParentId, id)
                .eq(QuestionCategory::getDeleted, 0));
        if (!children.isEmpty()) {
            throw new RuntimeException("存在子分类，不能删除");
        }

        category.setDeleted(1);
        category.setUpdateTime(LocalDateTime.now());
        return this.updateById(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCategoryWithCascade(Long id) {
        QuestionCategory category = this.getById(id);
        if (category == null || category.getDeleted() == 1) {
            throw new RuntimeException("分类不存在");
        }

        if (hasQuestions(id)) {
            throw new RuntimeException("该分类下存在题目，不能删除");
        }

        List<QuestionCategory> allChildren = getAllChildren(id);
        for (QuestionCategory child : allChildren) {
            if (hasQuestions(child.getId())) {
                throw new RuntimeException("分类 \"" + child.getName() + "\" 下存在题目，不能删除");
            }
        }

        for (QuestionCategory child : allChildren) {
            child.setDeleted(1);
            child.setUpdateTime(LocalDateTime.now());
            this.updateById(child);
        }

        category.setDeleted(1);
        category.setUpdateTime(LocalDateTime.now());
        return this.updateById(category);
    }

    @Override
    public boolean hasQuestions(Long categoryId) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Question::getCategoryId, categoryId)
                .eq(Question::getDeleted, 0);
        Long count = questionMapper.selectCount(wrapper);
        return count != null && count > 0;
    }

    @Override
    public List<QuestionCategory> getAllChildren(Long parentId) {
        List<QuestionCategory> result = new ArrayList<>();
        collectChildren(parentId, result);
        return result;
    }

    private void collectChildren(Long parentId, List<QuestionCategory> result) {
        List<QuestionCategory> directChildren = this.list(new LambdaQueryWrapper<QuestionCategory>()
                .eq(QuestionCategory::getParentId, parentId)
                .eq(QuestionCategory::getDeleted, 0));

        for (QuestionCategory child : directChildren) {
            result.add(child);
            collectChildren(child.getId(), result);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSort(Long id, Integer sort) {
        QuestionCategory category = this.getById(id);
        if (category == null || category.getDeleted() == 1) {
            throw new RuntimeException("分类不存在");
        }

        category.setSort(sort);
        category.setUpdateTime(LocalDateTime.now());
        return this.updateById(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean moveCategory(Long id, Long newParentId) {
        QuestionCategory category = this.getById(id);
        if (category == null || category.getDeleted() == 1) {
            throw new RuntimeException("分类不存在");
        }

        if (newParentId.equals(id)) {
            throw new RuntimeException("不能将自己设为父分类");
        }

        if (isDescendant(newParentId, id)) {
            throw new RuntimeException("不能将分类移动到其子分类下");
        }

        if (newParentId > 0) {
            QuestionCategory newParent = this.getById(newParentId);
            if (newParent == null || newParent.getDeleted() == 1) {
                throw new RuntimeException("新的父分类不存在");
            }
        }

        category.setParentId(newParentId);
        category.setSort(getNextSort(newParentId));
        category.setUpdateTime(LocalDateTime.now());
        return this.updateById(category);
    }

    private List<QuestionCategory> buildCategoryTree(List<QuestionCategory> categories, Long parentId) {
        if (CollectionUtils.isEmpty(categories)) {
            return new ArrayList<>();
        }

        Map<Long, List<QuestionCategory>> categoryMap = categories.stream()
                .collect(Collectors.groupingBy(c -> c.getParentId() == null ? 0L : c.getParentId()));

        List<QuestionCategory> result = categoryMap.getOrDefault(parentId, new ArrayList<>());
        result.forEach(category -> {
            List<QuestionCategory> children = buildCategoryTree(categories, category.getId());
            if (!children.isEmpty()) {
                category.setChildren(children);
            }
        });

        return result.stream()
                .sorted((c1, c2) -> {
                    int sort1 = c1.getSort() == null ? 0 : c1.getSort();
                    int sort2 = c2.getSort() == null ? 0 : c2.getSort();
                    return sort1 - sort2;
                })
                .collect(Collectors.toList());
    }

    private boolean isDescendant(Long targetId, Long ancestorId) {
        if (targetId == 0) {
            return false;
        }

        List<QuestionCategory> path = getAncestorPath(targetId);
        return path.stream().anyMatch(c -> c.getId().equals(ancestorId));
    }

    private List<QuestionCategory> getAncestorPath(Long id) {
        List<QuestionCategory> path = new ArrayList<>();
        QuestionCategory current = this.getById(id);

        while (current != null && current.getParentId() != null && current.getParentId() > 0) {
            current = this.getById(current.getParentId());
            if (current != null) {
                path.add(current);
            }
        }

        return path;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean moveWithPosition(Long sourceId, Long targetId, String position) {
        QuestionCategory source = this.getById(sourceId);
        if (source == null || source.getDeleted() == 1) {
            throw new RuntimeException("源分类不存在");
        }

        if (targetId.equals(sourceId)) {
            throw new RuntimeException("不能移动到自身");
        }

        QuestionCategory target = this.getById(targetId);
        if (target == null || target.getDeleted() == 1) {
            throw new RuntimeException("目标分类不存在");
        }

        if ("inner".equals(position)) {
            if (isDescendant(targetId, sourceId)) {
                throw new RuntimeException("不能将分类移动到其子分类下");
            }
            return moveCategory(sourceId, targetId);
        }

        Long targetParentId = target.getParentId() == null ? 0L : target.getParentId();

        if (isDescendant(targetParentId, sourceId)) {
            throw new RuntimeException("不能将分类移动到其子分类下");
        }

        Long oldParentId = source.getParentId() == null ? 0L : source.getParentId();

        List<QuestionCategory> siblings = this.list(new LambdaQueryWrapper<QuestionCategory>()
                .eq(QuestionCategory::getParentId, targetParentId)
                .eq(QuestionCategory::getDeleted, 0)
                .orderByAsc(QuestionCategory::getSort)
                .orderByAsc(QuestionCategory::getId));

        int targetIndex = -1;
        for (int i = 0; i < siblings.size(); i++) {
            if (siblings.get(i).getId().equals(targetId)) {
                targetIndex = i;
                break;
            }
        }

        if (targetIndex == -1) {
            throw new RuntimeException("目标分类位置无效");
        }

        int insertIndex;
        if ("before".equals(position)) {
            insertIndex = targetIndex;
        } else if ("after".equals(position)) {
            insertIndex = targetIndex + 1;
        } else {
            throw new RuntimeException("未知的移动位置类型");
        }

        boolean parentChanged = !oldParentId.equals(targetParentId);
        boolean positionChanged = false;

        if (!parentChanged) {
            int sourceIndex = -1;
            for (int i = 0; i < siblings.size(); i++) {
                if (siblings.get(i).getId().equals(sourceId)) {
                    sourceIndex = i;
                    break;
                }
            }

            if (sourceIndex != -1) {
                if (sourceIndex < insertIndex) {
                    insertIndex--;
                }
                positionChanged = sourceIndex != insertIndex;
            }
        }

        if (parentChanged || positionChanged) {
            source.setParentId(targetParentId);
            source.setUpdateTime(LocalDateTime.now());
            this.updateById(source);

            List<QuestionCategory> newSiblings = this.list(new LambdaQueryWrapper<QuestionCategory>()
                    .eq(QuestionCategory::getParentId, targetParentId)
                    .eq(QuestionCategory::getDeleted, 0)
                    .orderByAsc(QuestionCategory::getSort)
                    .orderByAsc(QuestionCategory::getId));

            int newSourceIndex = -1;
            for (int i = 0; i < newSiblings.size(); i++) {
                if (newSiblings.get(i).getId().equals(sourceId)) {
                    newSourceIndex = i;
                    break;
                }
            }

            if (newSourceIndex != -1 && newSourceIndex != insertIndex) {
                QuestionCategory moved = newSiblings.remove(newSourceIndex);
                newSiblings.add(insertIndex, moved);

                for (int i = 0; i < newSiblings.size(); i++) {
                    QuestionCategory item = newSiblings.get(i);
                    if (item.getSort() == null || item.getSort() != i) {
                        item.setSort(i);
                        item.setUpdateTime(LocalDateTime.now());
                        this.updateById(item);
                    }
                }
            }
        }

        return true;
    }

    private Integer getNextSort(Long parentId) {
        QuestionCategory maxSort = this.getOne(new LambdaQueryWrapper<QuestionCategory>()
                .eq(QuestionCategory::getParentId, parentId)
                .eq(QuestionCategory::getDeleted, 0)
                .orderByDesc(QuestionCategory::getSort)
                .last("LIMIT 1"));

        return maxSort != null && maxSort.getSort() != null ? maxSort.getSort() + 1 : 0;
    }
}
