package com.nursing.modules.train.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nursing.common.enums.ResultCode;
import com.nursing.common.exception.BusinessException;
import com.nursing.common.vo.PageResult;
import com.nursing.modules.train.entity.TrainPpt;
import com.nursing.modules.train.entity.TrainPptTag;
import com.nursing.modules.train.mapper.TrainPptMapper;
import com.nursing.modules.train.mapper.TrainPptTagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrainPptService extends ServiceImpl<TrainPptMapper, TrainPpt> {

    private final TrainPptTagMapper pptTagMapper;

    public List<Long> getTagIds(Long pptId) {
        return pptTagMapper.selectList(
            Wrappers.<TrainPptTag>lambdaQuery().eq(TrainPptTag::getPptId, pptId))
            .stream().map(TrainPptTag::getTagId).collect(Collectors.toList());
    }

    public void saveTags(Long pptId, List<Long> tagIds) {
        pptTagMapper.delete(Wrappers.<TrainPptTag>lambdaQuery().eq(TrainPptTag::getPptId, pptId));
        if (tagIds != null) {
            for (Long tagId : tagIds) {
                TrainPptTag pt = new TrainPptTag();
                pt.setPptId(pptId); pt.setTagId(tagId);
                pptTagMapper.insert(pt);
            }
        }
    }

    public PageResult<TrainPpt> pageQuery(long current, long size, Long categoryId, String keyword, Integer status) {
        Page<TrainPpt> page = page(new Page<>(current, size),
                Wrappers.<TrainPpt>lambdaQuery()
                        .eq(categoryId != null, TrainPpt::getCategoryId, categoryId)
                        .eq(status != null, TrainPpt::getStatus, status)
                        .and(StrUtil.isNotBlank(keyword), w -> w
                                .like(TrainPpt::getTitle, keyword)
                                .or().like(TrainPpt::getSummary, keyword))
                        .orderByDesc(TrainPpt::getIsTop)
                        .orderByDesc(TrainPpt::getCreateTime));
        return PageResult.of(page.getRecords(), page.getTotal(), page.getSize(), page.getCurrent());
    }

    public void publish(Long id) {
        TrainPpt ppt = getById(id);
        if (ppt == null) throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "PPT不存在");
        ppt.setStatus(1);
        ppt.setPublishTime(LocalDateTime.now());
        updateById(ppt);
    }
}
