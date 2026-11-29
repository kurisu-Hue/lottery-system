package org.example.lotterysystem.service.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 奖品信息，给 Controller 层组装返回值用
 */
@Data
public class PrizeDTO {
    private Long prizeId;

    /**
     * 奖品名字
     */
    private String name;
    /**
     * 图片索引
     */

    private String imageUrl;
    /**
     * 价格
     */
    private BigDecimal price;
    /**
     * 描述
     */
    private String description;
}
