package com.nursing.modules.train.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nursing.common.enums.ResultCode;
import com.nursing.common.exception.BusinessException;
import com.nursing.common.vo.PageResult;
import com.nursing.modules.train.entity.TrainVideo;
import com.nursing.modules.train.entity.TrainVideoTag;
import com.nursing.modules.train.mapper.TrainVideoMapper;
import com.nursing.modules.train.mapper.TrainVideoTagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrainVideoService extends ServiceImpl<TrainVideoMapper, TrainVideo> {

    private final TrainVideoTagMapper videoTagMapper;

    public List<Long> getTagIds(Long videoId) {
        return videoTagMapper.selectList(
            Wrappers.<TrainVideoTag>lambdaQuery().eq(TrainVideoTag::getVideoId, videoId))
            .stream().map(TrainVideoTag::getTagId).collect(Collectors.toList());
    }

    public void saveTags(Long videoId, List<Long> tagIds) {
        videoTagMapper.delete(Wrappers.<TrainVideoTag>lambdaQuery().eq(TrainVideoTag::getVideoId, videoId));
        if (tagIds != null) {
            for (Long tagId : tagIds) {
                TrainVideoTag vt = new TrainVideoTag();
                vt.setVideoId(videoId); vt.setTagId(tagId);
                videoTagMapper.insert(vt);
            }
        }
    }

    public PageResult<TrainVideo> pageQuery(long current, long size, Long categoryId, String keyword, Integer status) {
        Page<TrainVideo> page = page(new Page<>(current, size),
                Wrappers.<TrainVideo>lambdaQuery()
                        .eq(categoryId != null, TrainVideo::getCategoryId, categoryId)
                        .eq(status != null, TrainVideo::getStatus, status)
                        .and(StrUtil.isNotBlank(keyword), w -> w
                                .like(TrainVideo::getTitle, keyword)
                                .or().like(TrainVideo::getSummary, keyword))
                        .orderByDesc(TrainVideo::getIsTop)
                        .orderByDesc(TrainVideo::getCreateTime));
        return PageResult.of(page.getRecords(), page.getTotal(), page.getSize(), page.getCurrent());
    }

    public void publish(Long id) {
        TrainVideo video = getById(id);
        if (video == null) throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "视频不存在");
        video.setStatus(1);
        video.setPublishTime(LocalDateTime.now());
        updateById(video);
    }
}
