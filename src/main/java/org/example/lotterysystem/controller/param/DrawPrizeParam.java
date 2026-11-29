package org.example.lotterysystem.controller.param;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class DrawPrizeParam {
@NotNull(message = "活动id不能为空")
    private Long activityId;
    @NotNull(message = "奖品id不能为空")
    private Long prizeId;
    /**
     * 奖品等级：服务端实际用的是数据库里的 prize_tiers，
     * 这里不再强制要求前端传，所以去掉 @NotNull
     */
    private String PrizeTiers;
    @NotNull(message = "中奖时间不能为空")
    private Date winningTime;

    /**
     *
     * 中奖者列表
     */
    @NotEmpty(message = "中奖者列表不能为空")
    @Valid
    private List<Winner> winnerList;
@Data
    public static class   Winner{
    @NotNull(message = "中奖者id不能为空")
        private Long userId;
    @NotNull(message = "中奖者姓名不能为空")
        private String userName;
    }
}
