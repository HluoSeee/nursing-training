package com.nursing.modules.train.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.nursing.common.vo.ApiResult;
import com.nursing.modules.train.entity.*;
import com.nursing.modules.train.mapper.*;
import com.nursing.modules.train.service.TrainCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Tag(name = "培训分类")
@RestController
@RequestMapping("/api/v1/train/category")
@RequiredArgsConstructor
public class TrainCategoryController {

    private final TrainCategoryService categoryService;
    private final TrainArticleMapper articleMapper;
    private final TrainVideoMapper videoMapper;
    private final TrainPptMapper pptMapper;
    private final TrainLearningRecordMapper recordMapper;

    @SaCheckPermission("train:category:list")
    @Operation(summary = "分类树")
    @GetMapping("/tree")
    public ApiResult<List<TrainCategory>> tree() {
        return ApiResult.ok(categoryService.getTree());
    }

    @SaCheckPermission("train:category:add")
    @PostMapping
    public ApiResult<Void> create(@Valid @RequestBody TrainCategory category) {
        categoryService.create(category);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:category:edit")
    @PutMapping("/{id}")
    public ApiResult<Void> update(@PathVariable Long id, @Valid @RequestBody TrainCategory category) {
        category.setId(id);
        categoryService.update(category);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:category:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:category:list")
    @GetMapping("/stats")
    public ApiResult<List<Map<String, Object>>> stats() {
        long userId = StpUtil.getLoginIdAsLong();
        List<TrainCategory> categories = categoryService.getTree();
        List<Map<String, Object>> result = new ArrayList<>();
        for (TrainCategory cat : flatten(categories)) {
            long articleCount = articleMapper.selectCount(Wrappers.<TrainArticle>lambdaQuery().eq(TrainArticle::getCategoryId, cat.getId()));
            long videoCount = videoMapper.selectCount(Wrappers.<TrainVideo>lambdaQuery().eq(TrainVideo::getCategoryId, cat.getId()));
            long pptCount = pptMapper.selectCount(Wrappers.<TrainPpt>lambdaQuery().eq(TrainPpt::getCategoryId, cat.getId()));
            long total = articleCount + videoCount + pptCount;
            long completed = 0;
            if (total > 0) {
                Set<Long> contentIds = new HashSet<>();
                articleMapper.selectList(Wrappers.<TrainArticle>lambdaQuery().eq(TrainArticle::getCategoryId, cat.getId())).forEach(a -> contentIds.add(a.getId()));
                videoMapper.selectList(Wrappers.<TrainVideo>lambdaQuery().eq(TrainVideo::getCategoryId, cat.getId())).forEach(v -> contentIds.add(v.getId()));
                pptMapper.selectList(Wrappers.<TrainPpt>lambdaQuery().eq(TrainPpt::getCategoryId, cat.getId())).forEach(p -> contentIds.add(p.getId()));
                for (TrainLearningRecord r : recordMapper.selectList(Wrappers.<TrainLearningRecord>lambdaQuery()
                        .eq(TrainLearningRecord::getUserId, userId)
                        .eq(TrainLearningRecord::getStatus, 2))) {
                    if (contentIds.contains(r.getContentId())) completed++;
                }
            }
            Map<String, Object> m = new HashMap<>();
            m.put("id", cat.getId());
            m.put("name", cat.getName());
            m.put("parentId", cat.getParentId());
            m.put("total", total);
            m.put("completed", completed);
            result.add(m);
        }
        return ApiResult.ok(result);
    }

    private List<TrainCategory> flatten(List<TrainCategory> tree) {
        List<TrainCategory> result = new ArrayList<>();
        for (TrainCategory c : tree) {
            result.add(c);
            if (c.getChildren() != null) result.addAll(flatten(c.getChildren()));
        }
        return result;
    }
}
