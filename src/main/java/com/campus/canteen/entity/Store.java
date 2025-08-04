package com.campus.canteen.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 店铺表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("store")
public class Store implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 店铺名称
     */
    @TableField("name")
    private String name;

    /**
     * 店铺位置
     */
    @TableField("location")
    private String location;

    /**
     * 店铺logo
     */
    @TableField("logo")
    private String logo;

    /**
     * 店铺描述
     */
    @TableField("description")
    private String description;

    /**
     * 店铺标签（JSON格式）
     */
    @TableField("tags")
    private String tags;

    /**
     * 店铺评分
     */
    @TableField("score")
    private BigDecimal score;

    /**
     * 评分人数
     */
    @TableField("score_count")
    private Integer scoreCount;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标志：0=未删除，1=已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
