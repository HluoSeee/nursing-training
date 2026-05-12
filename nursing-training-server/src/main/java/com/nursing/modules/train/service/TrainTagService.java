package com.nursing.modules.train.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nursing.common.vo.PageResult;
import com.nursing.modules.train.entity.TrainTag;
import com.nursing.modules.train.mapper.TrainTagMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TrainTagService extends ServiceImpl<TrainTagMapper, TrainTag> {

    public PageResult<TrainTag> pageQuery(long current, long size, String keyword) {
        Page<TrainTag> page = page(new Page<>(current, size),
                Wrappers.<TrainTag>lambdaQuery()
                        .like(keyword != null, TrainTag::getTagName, keyword)
                        .orderByDesc(TrainTag::getCreateTime));
        return PageResult.of(page.getRecords(), page.getTotal(), page.getSize(), page.getCurrent());
    }

    public List<TrainTag> listAll() {
        return list(Wrappers.<TrainTag>lambdaQuery().orderByDesc(TrainTag::getCreateTime));
    }
}
