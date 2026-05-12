package com.nursing.modules.train.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nursing.common.enums.ResultCode;
import com.nursing.common.exception.BusinessException;
import com.nursing.modules.train.entity.TrainCategory;
import com.nursing.modules.train.mapper.TrainCategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrainCategoryService extends ServiceImpl<TrainCategoryMapper, TrainCategory> {

    public List<TrainCategory> getTree() {
        List<TrainCategory> all = list(Wrappers.<TrainCategory>lambdaQuery().orderByAsc(TrainCategory::getSortOrder));
        return buildTree(all, 0L);
    }

    @Transactional
    public void create(TrainCategory category) {
        save(category);
    }

    @Transactional
    public void update(TrainCategory category) {
        updateById(category);
    }

    @Transactional
    public void delete(Long id) {
        if (count(Wrappers.<TrainCategory>lambdaQuery().eq(TrainCategory::getParentId, id)) > 0) {
            throw new BusinessException(ResultCode.CATEGORY_HAS_CHILDREN.getCode(),
                    ResultCode.CATEGORY_HAS_CHILDREN.getMessage());
        }
        removeById(id);
    }

    private List<TrainCategory> buildTree(List<TrainCategory> list, Long parentId) {
        return list.stream().filter(c -> c.getParentId().equals(parentId))
                .peek(c -> c.setChildren(buildTree(list, c.getId())))
                .collect(Collectors.toList());
    }
}
