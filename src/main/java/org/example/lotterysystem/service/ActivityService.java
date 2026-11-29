package org.example.lotterysystem.service;

import org.example.lotterysystem.controller.param.CreateActivityParam;
import org.example.lotterysystem.controller.param.PageParam;
import org.example.lotterysystem.service.dto.ActivityDTO;
import org.example.lotterysystem.service.dto.ActivityDetailDTO;
import org.example.lotterysystem.service.dto.CreateActivityDTO;
import org.example.lotterysystem.service.dto.EnrollmentDTO;
import org.example.lotterysystem.service.dto.PageListDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ActivityService {
    CreateActivityDTO createActivity(CreateActivityParam param);


    PageListDTO<ActivityDTO> findActivityList(PageParam param);

    ActivityDetailDTO getActivityDetail(Long activityId);

    void cacheActivity(Long activityId);

    /**
     * 普通用户报名公开制活动
     * <p>
     * 报名后状态是 PENDING（待审核），管理员审核通过才写入活动参与名单
     *
     * @param activityId 活动id
     */
    void enrollActivity(Long activityId);

    /**
     * 当前登录用户报过名的活动列表
     */
    List<EnrollmentDTO> findMyEnrollments();

    /**
     * 管理员查某个活动的报名列表
     *
     * @param activityId 活动id
     */
    List<EnrollmentDTO> findEnrollmentsByActivity(Long activityId);

    /**
     * 管理员审核报名
     * <p>
     * 同意：报名状态改为 APPROVED，并写入活动参与名单 activity_user
     * 拒绝：报名状态改为 REJECTED，不写参与名单
     *
     * @param enrollmentId 报名记录id
     * @param approve      true 同意 / false 拒绝
     * @param remark       审核备注，可为空
     */
    void reviewEnrollment(Long enrollmentId, Boolean approve, String remark);
}
