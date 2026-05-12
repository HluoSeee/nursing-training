package com.nursing.modules.train.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("train_learning_record")
public class TrainLearningRecord implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer contentType;
    private Long contentId;
    private Integer status;
    private Integer progress;
    private Integer watchedSeconds;
    private LocalDateTime startTime;
    private LocalDateTime completeTime;
    @TableLogic
    private Integer isDeleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
