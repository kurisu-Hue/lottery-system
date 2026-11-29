package org.example.lotterysystem.dao.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.example.lotterysystem.dao.dataobject.ActivityEnrollmentDO;

import java.util.List;

/**
 * 活动报名表的数据访问
 * <p>
 * 注意：所有 @Param 的名字必须和 SQL 里的 #{xxx} 完全一致，否则会抛 BindingException
 */
@Mapper
public interface ActivityEnrollmentMapper {

    /**
     * 新增报名记录
     */
    @Insert("insert into activity_enrollment (activity_id, user_id, user_name, status) " +
            "values (#{activityId}, #{userId}, #{userName}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(ActivityEnrollmentDO record);

    /**
     * 按主键查报名记录（审核时用）
     */
    @Select("select * from activity_enrollment where id = #{id}")
    ActivityEnrollmentDO selectById(@Param("id") Long id);

    /**
     * 查某个活动的全部报名记录（管理员审核列表用）
     */
    @Select("select * from activity_enrollment where activity_id = #{activityId} order by id desc")
    List<ActivityEnrollmentDO> selectByActivityId(@Param("activityId") Long activityId);

    /**
     * 查某个活动下指定状态的报名记录（抽奖时取已通过的名单）
     */
    @Select("select * from activity_enrollment where activity_id = #{activityId} and status = #{status} order by id")
    List<ActivityEnrollmentDO> selectByActivityIdAndStatus(@Param("activityId") Long activityId,
                                                           @Param("status") String status);

    /**
     * 查某个人对某个活动的报名记录（判断是否已报名）
     */
    @Select("select * from activity_enrollment where activity_id = #{activityId} and user_id = #{userId}")
    ActivityEnrollmentDO selectByActivityIdAndUserId(@Param("activityId") Long activityId,
                                                     @Param("userId") Long userId);

    /**
     * 查某个人报过名的全部活动（用户端"我的报名"用）
     */
    @Select("select * from activity_enrollment where user_id = #{userId} order by id desc")
    List<ActivityEnrollmentDO> selectByUserId(@Param("userId") Long userId);

    /**
     * 审核：更新报名状态与备注
     */
    @Update("update activity_enrollment set status = #{status}, remark = #{remark} where id = #{id}")
    int updateStatus(@Param("id") Long id,
                     @Param("status") String status,
                     @Param("remark") String remark);
}
