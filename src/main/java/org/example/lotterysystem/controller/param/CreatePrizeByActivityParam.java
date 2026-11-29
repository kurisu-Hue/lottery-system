package org.example.lotterysystem.controller.param;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
public class CreatePrizeByActivityParam implements Serializable {
    /**
     * 奖品ID
     */
    @NotNull(message = "奖品id不能为空")
    Long prizeId;
    /**
     * 奖品数量
     */
    @NotNull
    Long prizeAmount;
    /**
     * 奖品是几等奖
     */
    @NotNull
    String prizeTiers;
}
