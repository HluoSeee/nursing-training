package com.nursing.modules.train.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("train_video")
public class TrainVideo implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long categoryId;
    private String title;
    private String summary;
    private String coverImage;
    private String videoUrl;
    private String videoType;
    private Integer duration;
    private Long fileSize;
    private String source;
    private Integer viewCount;
    private Integer likeCount;
    private Integer learnCount;
    private Integer isTop;
    private Integer isRecommend;
    private Integer status;
    private LocalDateTime publishTime;
    @TableLogic
    private Integer isDeleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
