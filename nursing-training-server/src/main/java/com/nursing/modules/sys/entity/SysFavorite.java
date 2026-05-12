package com.nursing.modules.sys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_favorite")
public class SysFavorite {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer contentType;
    private Long contentId;
    private LocalDateTime createTime;
}
