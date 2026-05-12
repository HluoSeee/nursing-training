package com.nursing.modules.train.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.nursing.common.vo.ApiResult;
import com.nursing.common.vo.PageResult;
import com.nursing.modules.train.entity.TrainVideo;
import com.nursing.modules.train.service.TrainVideoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "培训视频")
@RestController
@RequestMapping("/api/v1/train/video")
@RequiredArgsConstructor
public class TrainVideoController {

    private final TrainVideoService videoService;

    @SaCheckPermission("train:video:list")
    @GetMapping("/page")
    public ApiResult<PageResult<TrainVideo>> page(@RequestParam(defaultValue = "1") long current,
                                                   @RequestParam(defaultValue = "10") long size,
                                                   @RequestParam(required = false) Long categoryId,
                                                   @RequestParam(required = false) String keyword,
                                                   @RequestParam(required = false) Integer status) {
        return ApiResult.ok(videoService.pageQuery(current, size, categoryId, keyword, status));
    }

    @SaCheckPermission("train:video:list")
    @GetMapping("/{id}")
    public ApiResult<TrainVideo> detail(@PathVariable Long id) {
        return ApiResult.ok(videoService.getById(id));
    }

    @SaCheckPermission("train:video:add")
    @PostMapping
    public ApiResult<Void> create(@Valid @RequestBody TrainVideo video) {
        videoService.save(video);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:video:edit")
    @PutMapping("/{id}")
    public ApiResult<Void> update(@PathVariable Long id, @Valid @RequestBody TrainVideo video) {
        video.setId(id);
        videoService.updateById(video);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:video:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        videoService.removeById(id);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:video:edit")
    @PutMapping("/{id}/publish")
    public ApiResult<Void> publish(@PathVariable Long id) {
        videoService.publish(id);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:video:list")
    @GetMapping("/{id}/tags")
    public ApiResult<List<Long>> getTags(@PathVariable Long id) {
        return ApiResult.ok(videoService.getTagIds(id));
    }

    @SaCheckPermission("train:video:edit")
    @PutMapping("/{id}/tags")
    public ApiResult<Void> saveTags(@PathVariable Long id, @RequestBody List<Long> tagIds) {
        videoService.saveTags(id, tagIds);
        return ApiResult.ok();
    }
}
