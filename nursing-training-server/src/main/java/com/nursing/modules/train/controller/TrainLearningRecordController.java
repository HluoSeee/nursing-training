package com.nursing.modules.train.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.nursing.common.vo.ApiResult;
import com.nursing.common.vo.PageResult;
import com.nursing.modules.train.entity.TrainLearningRecord;
import com.nursing.modules.train.service.TrainLearningRecordService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "学习记录")
@RestController
@RequestMapping("/api/v1/train/learning")
@RequiredArgsConstructor
public class TrainLearningRecordController {

    private final TrainLearningRecordService recordService;

    @SaCheckPermission("train:learning:list")
    @GetMapping("/page")
    public ApiResult<PageResult<Map<String, Object>>> page(@RequestParam(defaultValue = "1") long current,
                                                            @RequestParam(defaultValue = "10") long size,
                                                            @RequestParam(required = false) Long userId,
                                                            @RequestParam(required = false) Integer contentType) {
        if (userId == null) {
            List<String> roles = StpUtil.getRoleList();
            if (!roles.contains("admin")) {
                userId = StpUtil.getLoginIdAsLong();
            }
        }
        return ApiResult.ok(recordService.pageQueryWithTitle(current, size, userId, contentType));
    }

    @SaCheckPermission("train:learning:list")
    @GetMapping("/{id}")
    public ApiResult<TrainLearningRecord> detail(@PathVariable Long id) {
        return ApiResult.ok(recordService.getById(id));
    }

    @GetMapping("/status")
    public ApiResult<TrainLearningRecord> status(@RequestParam Integer contentType, @RequestParam Long contentId) {
        long userId = StpUtil.getLoginIdAsLong();
        return ApiResult.ok(recordService.getStatus(userId, contentType, contentId));
    }

    @PostMapping("/start")
    public ApiResult<TrainLearningRecord> start(@RequestBody Map<String, Object> body) {
        long userId = StpUtil.getLoginIdAsLong();
        Integer contentType = (Integer) body.get("contentType");
        Long contentId = Long.valueOf(body.get("contentId").toString());
        return ApiResult.ok(recordService.startOrUpdate(userId, contentType, contentId));
    }

    @PostMapping("/complete")
    public ApiResult<Void> complete(@RequestBody Map<String, Object> body) {
        long userId = StpUtil.getLoginIdAsLong();
        Integer contentType = (Integer) body.get("contentType");
        Long contentId = Long.valueOf(body.get("contentId").toString());
        recordService.complete(userId, contentType, contentId);
        return ApiResult.ok();
    }

}
