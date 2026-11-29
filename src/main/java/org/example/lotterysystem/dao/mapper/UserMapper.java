package org.example.lotterysystem.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.lotterysystem.dao.dataobject.UserDO;

import java.util.List;

/**
 * user 表的基础 CRUD 由 BaseMapper 提供，
 * 邮箱/手机号唯一性校验直接用 selectCount + LambdaQueryWrapper 即可，不用另写 SQL
 */
@Mapper
public interface UserMapper extends BaseMapper<UserDO> {
    @Select("<script>" +
            " select id from user " +
            " where id in " +
            " <foreach item='item' collection='items' open='(' separator=',' close=')'>" +
            " #{item}" +
            " </foreach>" +
            " </script>")
    List<Long> selectExistByIds(@Param("items") List<Long> ids);

    @Select("<script>" +
            " select * from user" +
            " where id in" +
            " <foreach item='item' collection='items' open='(' separator=',' close=')'>" +
            " #{item}" +
            " </foreach>" +
            " </script>")
    List<UserDO> batchSelectByIds(@Param("items") List<Long> ids);
}
