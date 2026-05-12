package com.nursing.modules.train.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.http.HtmlUtil;
import com.nursing.common.vo.ApiResult;
import com.nursing.common.vo.PageResult;
import com.nursing.modules.train.entity.TrainArticle;
import com.nursing.modules.train.service.TrainArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "培训文章")
@RestController
@RequestMapping("/api/v1/train/article")
@RequiredArgsConstructor
public class TrainArticleController {

    private final TrainArticleService articleService;

    @SaCheckPermission("train:article:list")
    @GetMapping("/page")
    public ApiResult<PageResult<TrainArticle>> page(@RequestParam(defaultValue = "1") long current,
                                                     @RequestParam(defaultValue = "10") long size,
                                                     @RequestParam(required = false) Long categoryId,
                                                     @RequestParam(required = false) String keyword,
                                                     @RequestParam(required = false) Integer status) {
        return ApiResult.ok(articleService.pageQuery(current, size, categoryId, keyword, status));
    }

    @SaCheckPermission("train:article:list")
    @GetMapping("/{id}")
    public ApiResult<TrainArticle> detail(@PathVariable Long id) {
        return ApiResult.ok(articleService.getById(id));
    }

    @SaCheckPermission("train:article:add")
    @PostMapping
    public ApiResult<Void> create(@Valid @RequestBody TrainArticle article) {
        sanitizeContent(article);
        articleService.save(article);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:article:edit")
    @PutMapping("/{id}")
    public ApiResult<Void> update(@PathVariable Long id, @Valid @RequestBody TrainArticle article) {
        sanitizeContent(article);
        article.setId(id);
        articleService.updateById(article);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:article:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        articleService.removeById(id);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:article:edit")
    @PutMapping("/{id}/publish")
    public ApiResult<Void> publish(@PathVariable Long id) {
        articleService.publish(id);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:article:edit")
    @PutMapping("/{id}/status")
    public ApiResult<Void> status(@PathVariable Long id, @RequestParam String field, @RequestParam Integer value) {
        articleService.updateStatus(id, field, value);
        return ApiResult.ok();
    }

    @SaCheckPermission("train:article:list")
    @GetMapping("/{id}/tags")
    public ApiResult<List<Long>> getTags(@PathVariable Long id) {
        return ApiResult.ok(articleService.getTagIds(id));
    }

    @SaCheckPermission("train:article:edit")
    @PutMapping("/{id}/tags")
    public ApiResult<Void> saveTags(@PathVariable Long id, @RequestBody List<Long> tagIds) {
        articleService.saveTags(id, tagIds);
        return ApiResult.ok();
    }

    private void sanitizeContent(TrainArticle article) {
        if (article.getContent() != null) {
            article.setContent(HtmlUtil.filter(article.getContent()));
        }
    }
}
