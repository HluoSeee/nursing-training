package com.nursing.modules.train.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nursing.common.vo.PageResult;
import com.nursing.modules.train.entity.TrainArticle;
import com.nursing.modules.train.entity.TrainLearningRecord;
import com.nursing.modules.train.entity.TrainPpt;
import com.nursing.modules.train.entity.TrainVideo;
import com.nursing.modules.train.mapper.TrainArticleMapper;
import com.nursing.modules.train.mapper.TrainLearningRecordMapper;
import com.nursing.modules.train.mapper.TrainPptMapper;
import com.nursing.modules.train.mapper.TrainVideoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TrainLearningRecordService extends ServiceImpl<TrainLearningRecordMapper, TrainLearningRecord> {

    private final TrainArticleMapper articleMapper;
    private final TrainVideoMapper videoMapper;
    private final TrainPptMapper pptMapper;

    public TrainLearningRecord getStatus(Long userId, Integer contentType, Long contentId) {
        TrainLearningRecord record = getOne(Wrappers.<TrainLearningRecord>lambdaQuery()
                .eq(TrainLearningRecord::getUserId, userId)
                .eq(TrainLearningRecord::getContentType, contentType)
                .eq(TrainLearningRecord::getContentId, contentId));
        if (record != null && record.getStatus() != null && record.getStatus() == 1 && record.getStartTime() != null) {
            long elapsed = Duration.between(record.getStartTime(), LocalDateTime.now()).getSeconds();
            record.setWatchedSeconds((int) elapsed);
            int total = getContentDuration(contentType, contentId);
            if (total > 0 && elapsed >= total) {
                record.setProgress(100);
                record.setStatus(2);
                record.setCompleteTime(LocalDateTime.now());
                updateById(record);
            } else if (total > 0) {
                record.setProgress((int) (elapsed * 100 / total));
            }
        }
        return record;
    }

    public TrainLearningRecord startOrUpdate(Long userId, Integer contentType, Long contentId) {
        TrainLearningRecord record = getOne(Wrappers.<TrainLearningRecord>lambdaQuery()
                .eq(TrainLearningRecord::getUserId, userId)
                .eq(TrainLearningRecord::getContentType, contentType)
                .eq(TrainLearningRecord::getContentId, contentId));
        if (record == null) {
            record = new TrainLearningRecord();
            record.setUserId(userId);
            record.setContentType(contentType);
            record.setContentId(contentId);
            record.setStatus(1);
            record.setProgress(0);
            record.setWatchedSeconds(0);
            record.setStartTime(LocalDateTime.now());
            save(record);
        } else if (record.getProgress() < 100) {
            record.setStartTime(LocalDateTime.now());
            record.setProgress(0);
            record.setWatchedSeconds(0);
            record.setStatus(1);
            updateById(record);
        }
        incrementViewCount(contentType, contentId);
        return record;
    }

    public void complete(Long userId, Integer contentType, Long contentId) {
        TrainLearningRecord record = getOne(Wrappers.<TrainLearningRecord>lambdaQuery()
                .eq(TrainLearningRecord::getUserId, userId)
                .eq(TrainLearningRecord::getContentType, contentType)
                .eq(TrainLearningRecord::getContentId, contentId));
        if (record != null) {
            record.setStatus(2);
            record.setProgress(100);
            record.setCompleteTime(LocalDateTime.now());
            if (record.getStartTime() != null) {
                long elapsed = Duration.between(record.getStartTime(), LocalDateTime.now()).getSeconds();
                record.setWatchedSeconds((int) elapsed);
            }
            updateById(record);
        }
    }

    private int getContentDuration(Integer contentType, Long contentId) {
        try {
            if (contentType == 2) {
                TrainVideo v = videoMapper.selectById(contentId);
                return v != null && v.getDuration() != null ? v.getDuration() : 600;
            }
        } catch (Exception ignored) {}
        return 600;
    }

    private void incrementViewCount(Integer contentType, Long contentId) {
        try {
            if (contentType == 1) {
                TrainArticle a = articleMapper.selectById(contentId);
                if (a != null) { a.setViewCount((a.getViewCount() == null ? 0 : a.getViewCount()) + 1); articleMapper.updateById(a); }
            } else if (contentType == 2) {
                TrainVideo v = videoMapper.selectById(contentId);
                if (v != null) { v.setViewCount((v.getViewCount() == null ? 0 : v.getViewCount()) + 1); videoMapper.updateById(v); }
            } else if (contentType == 3) {
                TrainPpt p = pptMapper.selectById(contentId);
                if (p != null) { p.setViewCount((p.getViewCount() == null ? 0 : p.getViewCount()) + 1); pptMapper.updateById(p); }
            }
        } catch (Exception ignored) {}
    }

    public PageResult<Map<String, Object>> pageQueryWithTitle(long current, long size, Long userId, Integer contentType) {
        Page<TrainLearningRecord> page = page(new Page<>(current, size),
                Wrappers.<TrainLearningRecord>lambdaQuery()
                        .eq(userId != null, TrainLearningRecord::getUserId, userId)
                        .eq(contentType != null, TrainLearningRecord::getContentType, contentType)
                        .orderByDesc(TrainLearningRecord::getUpdateTime));

        List<Map<String, Object>> records = new ArrayList<>();
        for (TrainLearningRecord r : page.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("userId", r.getUserId());
            map.put("contentType", r.getContentType());
            map.put("contentId", r.getContentId());
            map.put("status", r.getStatus());
            map.put("startTime", r.getStartTime());
            map.put("completeTime", r.getCompleteTime());
            map.put("createTime", r.getCreateTime());
            if (r.getStatus() != null && r.getStatus() == 1 && r.getStartTime() != null) {
                long elapsed = Duration.between(r.getStartTime(), LocalDateTime.now()).getSeconds();
                map.put("watchedSeconds", (int) elapsed);
                int total = getContentDuration(r.getContentType(), r.getContentId());
                if (total > 0 && elapsed >= total) {
                    map.put("progress", 100);
                    map.put("status", 2);
                } else {
                    map.put("progress", total > 0 ? (int) (elapsed * 100 / total) : r.getProgress());
                }
            } else {
                map.put("progress", r.getProgress());
                map.put("watchedSeconds", r.getWatchedSeconds());
            }
            String title = getContentTitle(r.getContentType(), r.getContentId());
            map.put("contentTitle", title != null ? title : "内容" + r.getContentId());
            records.add(map);
        }
        return PageResult.of(records, page.getTotal(), page.getSize(), page.getCurrent());
    }

    private String getContentTitle(Integer contentType, Long contentId) {
        try {
            if (contentType == 1) {
                TrainArticle a = articleMapper.selectById(contentId);
                return a != null ? a.getTitle() : null;
            } else if (contentType == 2) {
                TrainVideo v = videoMapper.selectById(contentId);
                return v != null ? v.getTitle() : null;
            } else if (contentType == 3) {
                TrainPpt p = pptMapper.selectById(contentId);
                return p != null ? p.getTitle() : null;
            }
        } catch (Exception ignored) {}
        return null;
    }
}
