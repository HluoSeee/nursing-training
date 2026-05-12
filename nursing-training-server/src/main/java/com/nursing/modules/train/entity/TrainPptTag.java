package com.nursing.modules.train.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("train_ppt_tag")
public class TrainPptTag {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long pptId;
    private Long tagId;
}
