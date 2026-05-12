package com.nursing.modules.train.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("train_video_tag")
public class TrainVideoTag {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long videoId;
    private Long tagId;
}
