package com.nursing.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.nursing.common.vo.ApiResult;
import com.nursing.modules.sys.entity.SysUser;
import com.nursing.modules.sys.mapper.SysUserMapper;
import com.nursing.modules.train.entity.*;
import com.nursing.modules.train.mapper.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Tag(name = "工作台")
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final SysUserMapper userMapper;
    private final TrainArticleMapper articleMapper;
    private final TrainVideoMapper videoMapper;
    private final TrainPptMapper pptMapper;
    private final TrainLearningRecordMapper recordMapper;
    private final TrainArticleTagMapper articleTagMapper;
    private final TrainVideoTagMapper videoTagMapper;
    private final TrainPptTagMapper pptTagMapper;
    private final TrainTagMapper tagMapper;

    @Operation(summary = "统计数据")
    @GetMapping("/stats")
    public ApiResult<Map<String, Object>> stats() {
        Map<String, Object> data = new HashMap<>();
        data.put("userCount", userMapper.selectCount(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getIsDeleted, 0)));
        data.put("articleCount", articleMapper.selectCount(null));
        data.put("videoCount", videoMapper.selectCount(null));
        data.put("pptCount", pptMapper.selectCount(null));
        data.put("recordCount", recordMapper.selectCount(null));
        return ApiResult.ok(data);
    }

    @Operation(summary = "学习趋势（近7天）")
    @GetMapping("/trend")
    public ApiResult<List<Map<String, Object>>> trend() {
        long userId = StpUtil.getLoginIdAsLong();
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDateTime start = LocalDateTime.now().minusDays(i).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime end = start.plusDays(1);
            long count = recordMapper.selectCount(Wrappers.<TrainLearningRecord>lambdaQuery()
                    .eq(TrainLearningRecord::getUserId, userId)
                    .ge(TrainLearningRecord::getCreateTime, start)
                    .lt(TrainLearningRecord::getCreateTime, end));
            Map<String, Object> m = new HashMap<>();
            m.put("date", start.toLocalDate().toString());
            m.put("count", count);
            result.add(m);
        }
        return ApiResult.ok(result);
    }

    @Operation(summary = "我的学习仪表盘")
    @GetMapping("/learning")
    public ApiResult<Map<String, Object>> learning(@RequestParam(required = false) Long userId) {
        List<String> roles = StpUtil.getRoleList();
        boolean aggregate = userId == null && roles.contains("admin");
        if (userId == null || !roles.contains("admin")) {
            userId = StpUtil.getLoginIdAsLong();
        }
        Map<String, Object> data = new HashMap<>();

        List<TrainTag> allTags = tagMapper.selectList(null);
        Long requiredTag1 = findTagId(allTags, "年度必修");
        Long requiredTag2 = findTagId(allTags, "新护士必学");
        Long requiredTag3 = findTagId(allTags, "技能考核");
        Long n0Tag = findTagId(allTags, "N0级");
        Long n1Tag = findTagId(allTags, "N1级");
        Long n2Tag = findTagId(allTags, "N2级");

        Map<Long, Set<Long>> tagContentMap = new HashMap<>();
        buildTagContentMap(tagContentMap);

        Set<Long> requiredContentIds = new HashSet<>();
        if (requiredTag1 != null) requiredContentIds.addAll(tagContentMap.getOrDefault(requiredTag1, new HashSet<>()));
        if (requiredTag2 != null) requiredContentIds.addAll(tagContentMap.getOrDefault(requiredTag2, new HashSet<>()));
        if (requiredTag3 != null) requiredContentIds.addAll(tagContentMap.getOrDefault(requiredTag3, new HashSet<>()));

        Map<Long, Map<String, Object>> contentInfoMap = new HashMap<>();
        buildContentInfoMap(contentInfoMap);

        if (aggregate) {
            // System-wide aggregate: count users per content
            Map<Long, Set<Long>> contentLearners = new HashMap<>(); // contentId → userId set
            Map<Long, Set<Long>> contentCompleters = new HashMap<>();
            for (TrainLearningRecord r : recordMapper.selectList(null)) {
                contentLearners.computeIfAbsent(r.getContentId(), k -> new HashSet<>()).add(r.getUserId());
                if (r.getStatus() != null && r.getStatus() == 2) {
                    contentCompleters.computeIfAbsent(r.getContentId(), k -> new HashSet<>()).add(r.getUserId());
                }
            }
            Set<Long> allLearners = new HashSet<>();
            contentLearners.values().forEach(allLearners::addAll);
            long totalSec = 0;
            for (TrainLearningRecord r : recordMapper.selectList(null)) {
                if (r.getWatchedSeconds() != null) totalSec += r.getWatchedSeconds();
            }
            data.put("summary", Map.of("total", contentInfoMap.size(), "completed", contentCompleters.size(), "totalSeconds", totalSec, "userCount", allLearners.size()));
            data.put("required", buildAggregateList(requiredContentIds, contentInfoMap, contentLearners, contentCompleters));
            if (n0Tag != null) data.put("n0", buildAggregateList(tagContentMap.getOrDefault(n0Tag, new HashSet<>()), contentInfoMap, contentLearners, contentCompleters));
            if (n1Tag != null) data.put("n1", buildAggregateList(tagContentMap.getOrDefault(n1Tag, new HashSet<>()), contentInfoMap, contentLearners, contentCompleters));
            if (n2Tag != null) data.put("n2", buildAggregateList(tagContentMap.getOrDefault(n2Tag, new HashSet<>()), contentInfoMap, contentLearners, contentCompleters));
        } else {
            Map<Long, TrainLearningRecord> userRecords = getUserRecords(userId);
            data.put("required", buildContentList(requiredContentIds, contentInfoMap, userRecords));
            if (n0Tag != null) data.put("n0", buildContentList(tagContentMap.getOrDefault(n0Tag, new HashSet<>()), contentInfoMap, userRecords));
            if (n1Tag != null) data.put("n1", buildContentList(tagContentMap.getOrDefault(n1Tag, new HashSet<>()), contentInfoMap, userRecords));
            if (n2Tag != null) data.put("n2", buildContentList(tagContentMap.getOrDefault(n2Tag, new HashSet<>()), contentInfoMap, userRecords));
            int completed = 0; long totalSec = 0;
            for (TrainLearningRecord r : userRecords.values()) {
                if (r.getStatus() != null && r.getStatus() == 2) { completed++; if (r.getWatchedSeconds() != null) totalSec += r.getWatchedSeconds(); }
            }
            data.put("summary", Map.of("total", contentInfoMap.size(), "completed", completed, "totalSeconds", totalSec));
        }
        return ApiResult.ok(data);
    }

    private List<Map<String, Object>> buildAggregateList(Set<Long> contentIds, Map<Long, Map<String, Object>> infoMap,
            Map<Long, Set<Long>> learners, Map<Long, Set<Long>> completers) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Long cid : contentIds) {
            Map<String, Object> info = infoMap.get(cid);
            if (info == null) continue;
            Map<String, Object> item = new HashMap<>(info);
            item.put("learnerCount", learners.getOrDefault(cid, new HashSet<>()).size());
            item.put("completedCount", completers.getOrDefault(cid, new HashSet<>()).size());
            item.put("progress", 0); // aggregate doesn't use personal progress
            item.put("status", 0);
            list.add(item);
        }
        return list;
    }

    private Long findTagId(List<TrainTag> tags, String name) {
        return tags.stream().filter(t -> t.getTagName().equals(name)).findFirst().map(TrainTag::getId).orElse(null);
    }

    private void buildTagContentMap(Map<Long, Set<Long>> map) {
        for (TrainArticleTag t : articleTagMapper.selectList(null)) {
            map.computeIfAbsent(t.getTagId(), k -> new HashSet<>()).add(t.getArticleId());
        }
        for (TrainVideoTag t : videoTagMapper.selectList(null)) {
            map.computeIfAbsent(t.getTagId(), k -> new HashSet<>()).add(t.getVideoId());
        }
        for (TrainPptTag t : pptTagMapper.selectList(null)) {
            map.computeIfAbsent(t.getTagId(), k -> new HashSet<>()).add(t.getPptId());
        }
    }

    private void buildContentInfoMap(Map<Long, Map<String, Object>> map) {
        for (TrainArticle a : articleMapper.selectList(Wrappers.<TrainArticle>lambdaQuery().eq(TrainArticle::getStatus, 1))) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", a.getId()); m.put("title", a.getTitle()); m.put("type", "article"); m.put("contentType", 1);
            m.put("categoryId", a.getCategoryId()); m.put("duration", 600);
            map.put(a.getId(), m);
        }
        for (TrainVideo v : videoMapper.selectList(Wrappers.<TrainVideo>lambdaQuery().eq(TrainVideo::getStatus, 1))) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", v.getId()); m.put("title", v.getTitle()); m.put("type", "video"); m.put("contentType", 2);
            m.put("categoryId", v.getCategoryId()); m.put("duration", v.getDuration() != null ? v.getDuration() : 600);
            map.put(v.getId(), m);
        }
        for (TrainPpt p : pptMapper.selectList(Wrappers.<TrainPpt>lambdaQuery().eq(TrainPpt::getStatus, 1))) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", p.getId()); m.put("title", p.getTitle()); m.put("type", "ppt"); m.put("contentType", 3);
            m.put("categoryId", p.getCategoryId()); m.put("duration", 600);
            map.put(p.getId(), m);
        }
    }

    private Map<Long, TrainLearningRecord> getUserRecords(Long userId) {
        Map<Long, TrainLearningRecord> map = new HashMap<>();
        for (TrainLearningRecord r : recordMapper.selectList(Wrappers.<TrainLearningRecord>lambdaQuery()
                .eq(TrainLearningRecord::getUserId, userId))) {
            TrainLearningRecord existing = map.get(r.getContentId());
            if (existing == null || r.getUpdateTime().isAfter(existing.getUpdateTime())) {
                map.put(r.getContentId(), r);
            }
        }
        return map;
    }

    private List<Map<String, Object>> buildContentList(Set<Long> contentIds, Map<Long, Map<String, Object>> infoMap, Map<Long, TrainLearningRecord> userRecords) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Long cid : contentIds) {
            Map<String, Object> info = infoMap.get(cid);
            if (info == null) continue;
            Map<String, Object> item = new HashMap<>(info);
            TrainLearningRecord rec = userRecords.get(cid);
            if (rec != null && rec.getStatus() != null && rec.getStatus() == 2) {
                item.put("status", 2);
                item.put("progress", 100);
                item.put("watchedSeconds", rec.getWatchedSeconds());
            } else if (rec != null && rec.getStatus() != null && rec.getStatus() == 1 && rec.getStartTime() != null) {
                long elapsed = Duration.between(rec.getStartTime(), LocalDateTime.now()).getSeconds();
                item.put("status", 1);
                int dur = info.get("duration") instanceof Integer ? (Integer) info.get("duration") : 600;
                item.put("progress", dur > 0 ? (int) Math.min(elapsed * 100 / dur, 99) : 0);
                item.put("watchedSeconds", (int) elapsed);
            } else {
                item.put("status", 0);
                item.put("progress", 0);
                item.put("watchedSeconds", 0);
            }
            list.add(item);
        }
        return list;
    }
}
