package com.nursing.modules.train.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.nursing.common.vo.ApiResult;
import com.nursing.common.vo.PageResult;
import com.nursing.modules.train.entity.TrainPpt;
import com.nursing.modules.train.service.TrainPptService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "培训PPT")
@RestController
@RequestMapping("/api/v1/train/ppt")
@RequiredArgsConstructor
public class TrainPptController {

    private final TrainPptService pptService;

    @SaCheckPermission("train:ppt:list")
    @GetMapping("/page")
    public ApiResult<PageResult<TrainPpt>> page(@RequestParam(defaultValue = "1") long current,
                                                 @RequestParam(defaultValue = "10") long size,
                                                 @RequestParam(required = false) Long categoryId,
                                                 @RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) Integer status) {
        return ApiResult.ok(pptService.pageQuery(current, size, categoryId, keyword, status));
    }

    @SaCheckPermission("train:ppt:list")
    @GetMapping("/{id}")
    public ApiResult<TrainPpt> detail(@PathVariable Long id) {
        return ApiResult.ok(pptService.getById(id));
    }

    @SaCheckPermission("train:ppt:add")
    @PostMapping
    public ApiResult<Void> create(@Valid @RequestBody TrainPpt ppt) {
        pptService.save(ppt);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:ppt:edit")
    @PutMapping("/{id}")
    public ApiResult<Void> update(@PathVariable Long id, @Valid @RequestBody TrainPpt ppt) {
        ppt.setId(id);
        pptService.updateById(ppt);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:ppt:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        pptService.removeById(id);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:ppt:edit")
    @PutMapping("/{id}/publish")
    public ApiResult<Void> publish(@PathVariable Long id) {
        pptService.publish(id);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:ppt:list")
    @GetMapping("/{id}/tags")
    public ApiResult<List<Long>> getTags(@PathVariable Long id) {
        return ApiResult.ok(pptService.getTagIds(id));
    }

    @SaCheckPermission("train:ppt:edit")
    @PutMapping("/{id}/tags")
    public ApiResult<Void> saveTags(@PathVariable Long id, @RequestBody List<Long> tagIds) {
        pptService.saveTags(id, tagIds);
        return ApiResult.ok();
    }
}
