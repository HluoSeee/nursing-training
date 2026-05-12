package com.nursing.modules.train.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nursing.common.enums.ResultCode;
import com.nursing.common.exception.BusinessException;
import com.nursing.common.vo.PageResult;
import com.nursing.modules.train.entity.TrainArticle;
import com.nursing.modules.train.entity.TrainArticleTag;
import com.nursing.modules.train.mapper.TrainArticleMapper;
import com.nursing.modules.train.mapper.TrainArticleTagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrainArticleService extends ServiceImpl<TrainArticleMapper, TrainArticle> {

    private final TrainArticleTagMapper articleTagMapper;

    public List<Long> getTagIds(Long articleId) {
        return articleTagMapper.selectList(
            Wrappers.<TrainArticleTag>lambdaQuery().eq(TrainArticleTag::getArticleId, articleId))
            .stream().map(TrainArticleTag::getTagId).collect(Collectors.toList());
    }

    public void saveTags(Long articleId, List<Long> tagIds) {
        articleTagMapper.delete(Wrappers.<TrainArticleTag>lambdaQuery().eq(TrainArticleTag::getArticleId, articleId));
        if (tagIds != null) {
            for (Long tagId : tagIds) {
                TrainArticleTag at = new TrainArticleTag();
                at.setArticleId(articleId); at.setTagId(tagId);
                articleTagMapper.insert(at);
            }
        }
    }

    public PageResult<TrainArticle> pageQuery(long current, long size, Long categoryId, String keyword, Integer status) {
        Page<TrainArticle> page = page(new Page<>(current, size),
                Wrappers.<TrainArticle>lambdaQuery()
                        .eq(categoryId != null, TrainArticle::getCategoryId, categoryId)
                        .eq(status != null, TrainArticle::getStatus, status)
                        .and(StrUtil.isNotBlank(keyword), w -> w
                                .like(TrainArticle::getTitle, keyword)
                                .or().like(TrainArticle::getSummary, keyword))
                        .orderByDesc(TrainArticle::getIsTop)
                        .orderByDesc(TrainArticle::getCreateTime));
        return PageResult.of(page.getRecords(), page.getTotal(), page.getSize(), page.getCurrent());
    }

    public void publish(Long id) {
        TrainArticle article = getById(id);
        if (article == null) throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "文章不存在");
        article.setStatus(1);
        article.setPublishTime(LocalDateTime.now());
        updateById(article);
    }

    public void updateStatus(Long id, String field, Integer value) {
        TrainArticle article = getById(id);
        if (article == null) throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "文章不存在");
        if ("isTop".equals(field)) article.setIsTop(value);
        if ("isRecommend".equals(field)) article.setIsRecommend(value);
        updateById(article);
    }
}
