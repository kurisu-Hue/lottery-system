package org.example.lotterysystem.dao.mapper;


import org.apache.ibatis.annotations.*;
import org.example.lotterysystem.dao.dataobject.ActivityDO;

import java.util.List;

@Mapper
public interface ActivityMapper  {
@Insert("insert into activity (activity_name, description, status, join_type)"+
        "values (#{activityName},#{description},#{status},#{joinType})")
@Options(useGeneratedKeys = true,keyProperty = "id",keyColumn = "id")
    int insert(ActivityDO record);
    @Select("select count(1) from activity")
    int count();
    @Select("select * from activity order by id desc limit #{offset}, #{pageSize}")
    List<ActivityDO> selectActivityList(@Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    @Select("select * from activity where id = #{id}")
    ActivityDO selectById(@Param("id") Long id);

    /**
     * 批量按id查活动（用户端"我的报名"拼接活动名用，避免 N+1 查询）
     */
    @Select("<script>" +
            " select * from activity where id in " +
            " <foreach item='item' collection='items' open='(' separator=',' close=')'>" +
            " #{item}" +
            " </foreach>" +
            " </script>")
    List<ActivityDO> selectByIds(@Param("items") List<Long> ids);

    @Update("update activity set status = #{status} where id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") String status);
}
