package com.nursing.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.nursing.common.vo.ApiResult;
import com.nursing.modules.sys.entity.SysFavorite;
import com.nursing.modules.sys.mapper.SysFavoriteMapper;
import com.nursing.modules.train.entity.TrainArticle;
import com.nursing.modules.train.entity.TrainLearningRecord;
import com.nursing.modules.train.entity.TrainPpt;
import com.nursing.modules.train.entity.TrainVideo;
import com.nursing.modules.train.mapper.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Tag(name = "收藏")
@RestController
@RequestMapping("/api/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final SysFavoriteMapper favoriteMapper;
    private final TrainArticleMapper articleMapper;
    private final TrainVideoMapper videoMapper;
    private final TrainPptMapper pptMapper;
    private final TrainLearningRecordMapper recordMapper;

    @PostMapping("/toggle")
    public ApiResult<Map<String, Object>> toggle(@RequestBody Map<String, Object> body) {
        long userId = StpUtil.getLoginIdAsLong();
        Integer contentType = (Integer) body.get("contentType");
        Long contentId = Long.valueOf(body.get("contentId").toString());

        SysFavorite fav = favoriteMapper.selectOne(Wrappers.<SysFavorite>lambdaQuery()
                .eq(SysFavorite::getUserId, userId)
                .eq(SysFavorite::getContentType, contentType)
                .eq(SysFavorite::getContentId, contentId));

        boolean favorited;
        if (fav != null) {
            favoriteMapper.deleteById(fav.getId());
            favorited = false;
        } else {
            fav = new SysFavorite();
            fav.setUserId(userId);
            fav.setContentType(contentType);
            fav.setContentId(contentId);
            favoriteMapper.insert(fav);
            favorited = true;
        }
        Map<String, Object> result = new HashMap<>();
        result.put("favorited", favorited);
        return ApiResult.ok(result);
    }

    @GetMapping("/status")
    public ApiResult<Map<String, Object>> status(@RequestParam Integer contentType, @RequestParam Long contentId) {
        long userId = StpUtil.getLoginIdAsLong();
        SysFavorite fav = favoriteMapper.selectOne(Wrappers.<SysFavorite>lambdaQuery()
                .eq(SysFavorite::getUserId, userId)
                .eq(SysFavorite::getContentType, contentType)
                .eq(SysFavorite::getContentId, contentId));
        Map<String, Object> result = new HashMap<>();
        result.put("favorited", fav != null);
        return ApiResult.ok(result);
    }

    @GetMapping("/list")
    public ApiResult<List<SysFavorite>> list() {
        long userId = StpUtil.getLoginIdAsLong();
        return ApiResult.ok(favoriteMapper.selectList(Wrappers.<SysFavorite>lambdaQuery()
                .eq(SysFavorite::getUserId, userId)
                .orderByDesc(SysFavorite::getCreateTime)));
    }

    @GetMapping("/detail")
    public ApiResult<List<Map<String, Object>>> detail() {
        long userId = StpUtil.getLoginIdAsLong();
        List<SysFavorite> favs = favoriteMapper.selectList(Wrappers.<SysFavorite>lambdaQuery()
                .eq(SysFavorite::getUserId, userId)
                .orderByDesc(SysFavorite::getCreateTime));
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysFavorite f : favs) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", f.getId());
            item.put("contentType", f.getContentType());
            item.put("contentId", f.getContentId());
            item.put("title", getContentTitle(f.getContentType(), f.getContentId()));
            item.put("type", f.getContentType() == 1 ? "article" : f.getContentType() == 2 ? "video" : "ppt");
            TrainLearningRecord rec = recordMapper.selectOne(Wrappers.<TrainLearningRecord>lambdaQuery()
                    .eq(TrainLearningRecord::getUserId, userId)
                    .eq(TrainLearningRecord::getContentType, f.getContentType())
                    .eq(TrainLearningRecord::getContentId, f.getContentId()));
            if (rec != null && rec.getStatus() != null && rec.getStatus() == 2) {
                item.put("status", 2); item.put("progress", 100);
            } else if (rec != null && rec.getStatus() != null && rec.getStatus() == 1) {
                item.put("status", 1); item.put("progress", rec.getProgress() != null ? rec.getProgress() : 0);
            } else {
                item.put("status", 0); item.put("progress", 0);
            }
            result.add(item);
        }
        return ApiResult.ok(result);
    }

    private String getContentTitle(Integer contentType, Long contentId) {
        try {
            if (contentType == 1) { TrainArticle a = articleMapper.selectById(contentId); return a != null ? a.getTitle() : null; }
            if (contentType == 2) { TrainVideo v = videoMapper.selectById(contentId); return v != null ? v.getTitle() : null; }
            if (contentType == 3) { TrainPpt p = pptMapper.selectById(contentId); return p != null ? p.getTitle() : null; }
        } catch (Exception ignored) {}
        return null;
    }
}
