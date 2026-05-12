package com.nursing.modules.train.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.nursing.common.vo.ApiResult;
import com.nursing.common.vo.PageResult;
import com.nursing.modules.train.entity.*;
import com.nursing.modules.train.mapper.*;
import com.nursing.modules.train.service.TrainTagService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Tag(name = "培训标签")
@RestController
@RequestMapping("/api/v1/train/tag")
@RequiredArgsConstructor
public class TrainTagController {

    private final TrainTagService tagService;
    private final TrainArticleTagMapper articleTagMapper;
    private final TrainVideoTagMapper videoTagMapper;
    private final TrainPptTagMapper pptTagMapper;
    private final TrainLearningRecordMapper recordMapper;

    @SaCheckPermission("train:tag:list")
    @GetMapping("/page")
    public ApiResult<PageResult<TrainTag>> page(@RequestParam(defaultValue = "1") long current,
                                                 @RequestParam(defaultValue = "10") long size,
                                                 @RequestParam(required = false) String keyword) {
        return ApiResult.ok(tagService.pageQuery(current, size, keyword));
    }

    @SaCheckPermission("train:tag:list")
    @GetMapping("/all")
    public ApiResult<List<TrainTag>> all() {
        return ApiResult.ok(tagService.listAll());
    }

    @SaCheckPermission("train:tag:add")
    @PostMapping
    public ApiResult<Void> create(@Valid @RequestBody TrainTag tag) {
        tagService.save(tag);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:tag:edit")
    @PutMapping("/{id}")
    public ApiResult<Void> update(@PathVariable Long id, @Valid @RequestBody TrainTag tag) {
        tag.setId(id);
        tagService.updateById(tag);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:tag:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        tagService.removeById(id);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:tag:list")
    @GetMapping("/stats")
    public ApiResult<List<Map<String, Object>>> stats() {
        long userId = StpUtil.getLoginIdAsLong();
        List<TrainTag> tags = tagService.listAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (TrainTag tag : tags) {
            Set<Long> contentIds = new HashSet<>();
            articleTagMapper.selectList(Wrappers.<TrainArticleTag>lambdaQuery().eq(TrainArticleTag::getTagId, tag.getId()))
                    .forEach(t -> contentIds.add(t.getArticleId()));
            videoTagMapper.selectList(Wrappers.<TrainVideoTag>lambdaQuery().eq(TrainVideoTag::getTagId, tag.getId()))
                    .forEach(t -> contentIds.add(t.getVideoId()));
            pptTagMapper.selectList(Wrappers.<TrainPptTag>lambdaQuery().eq(TrainPptTag::getTagId, tag.getId()))
                    .forEach(t -> contentIds.add(t.getPptId()));
            int total = contentIds.size();
            int completed = 0;
            if (total > 0) {
                for (Long cid : contentIds) {
                    if (recordMapper.selectCount(Wrappers.<TrainLearningRecord>lambdaQuery()
                            .eq(TrainLearningRecord::getUserId, userId)
                            .eq(TrainLearningRecord::getContentId, cid)
                            .eq(TrainLearningRecord::getStatus, 2)) > 0) {
                        completed++;
                    }
                }
            }
            Map<String, Object> m = new HashMap<>();
            m.put("id", tag.getId());
            m.put("tagName", tag.getTagName());
            m.put("color", tag.getColor());
            m.put("total", total);
            m.put("completed", completed);
            result.add(m);
        }
        return ApiResult.ok(result);
    }
}
