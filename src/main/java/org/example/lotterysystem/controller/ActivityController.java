package org.example.lotterysystem.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.lotterysystem.common.Util.JacksonUtil;
import org.example.lotterysystem.common.annotation.RequireAdmin;
import org.example.lotterysystem.common.errorcode.ControllerErrorCodeConstants;
import org.example.lotterysystem.common.exceotion.ControllerException;
import org.example.lotterysystem.common.pojo.CommonResult;
import org.example.lotterysystem.controller.param.CreateActivityParam;
import org.example.lotterysystem.controller.param.EnrollActivityParam;
import org.example.lotterysystem.controller.param.PageParam;
import org.example.lotterysystem.controller.param.ReviewEnrollmentParam;
import org.example.lotterysystem.controller.result.CreateActivityResult;
import org.example.lotterysystem.controller.result.EnrollmentInfoResult;
import org.example.lotterysystem.controller.result.FindActivityListResult;
import org.example.lotterysystem.controller.result.GetActivityDetailResult;
import org.example.lotterysystem.controller.result.MyEnrollmentResult;
import org.example.lotterysystem.service.ActivityService;
import org.example.lotterysystem.service.dto.ActivityDTO;
import org.example.lotterysystem.service.dto.ActivityDetailDTO;
import org.example.lotterysystem.service.dto.CreateActivityDTO;
import org.example.lotterysystem.service.dto.EnrollmentDTO;
import org.example.lotterysystem.service.dto.PageListDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
public class ActivityController {
    private static final Logger logger = LoggerFactory.getLogger(ActivityController.class);
    @Autowired
    private ActivityService activityService;
    @RequireAdmin("仅管理员可以创建活动")
    @RequestMapping("/activity/create")
    public CommonResult<CreateActivityResult> createActivity(@Validated @RequestBody CreateActivityParam param){
        logger.info("createActivity CreateActivityParam:{}", JacksonUtil.writeValueAsString(param));
        CreateActivityDTO createActivityDTO = activityService.createActivity(param);
        return CommonResult.success(convertToCreateActivityResult(createActivityDTO));


    }

    /**
     * 普通用户报名公开制活动
     * <p>
     * 报名只生成待审核记录，管理员同意后才会进入活动参与名单
     */
    @RequestMapping("/activity/enroll")
    public CommonResult<Boolean> enrollActivity(@Validated @RequestBody EnrollActivityParam param) {
        logger.info("enrollActivity EnrollActivityParam:{}", JacksonUtil.writeValueAsString(param));
        activityService.enrollActivity(param.getActivityId());
        return CommonResult.success(true);
    }

    /**
     * 当前登录用户报过名的活动
     */
    @RequestMapping("/activity/enrollment/my")
    public CommonResult<List<MyEnrollmentResult>> myEnrollmentList() {
        List<EnrollmentDTO> enrollmentDTOList = activityService.findMyEnrollments();
        return CommonResult.success(convertToMyEnrollmentResultList(enrollmentDTOList));
    }

    private List<MyEnrollmentResult> convertToMyEnrollmentResultList(List<EnrollmentDTO> enrollmentDTOList) {
        return enrollmentDTOList.stream().map(enrollmentDTO -> {
            MyEnrollmentResult result = new MyEnrollmentResult();
            result.setActivityId(enrollmentDTO.getActivityId());
            result.setActivityName(enrollmentDTO.getActivityName());
            result.setEnrollTime(enrollmentDTO.getEnrollTime());
            if (enrollmentDTO.getStatus() != null) {
                result.setStatus(enrollmentDTO.getStatus().name());
                result.setStatusName(enrollmentDTO.getStatus().getMessage());
            }
            return result;
        }).collect(Collectors.toList());
    }

    /**
     * 管理员查看某个活动的报名列表
     */
    @RequireAdmin("仅管理员可以查看报名列表")
    @RequestMapping("/activity/enrollment/list")
    public CommonResult<List<EnrollmentInfoResult>> enrollmentList(Long activityId) {
        logger.info("enrollmentList activityId:{}", activityId);
        List<EnrollmentDTO> enrollmentDTOList = activityService.findEnrollmentsByActivity(activityId);
        return CommonResult.success(convertToEnrollmentInfoResultList(enrollmentDTOList));
    }

    /**
     * 管理员审核报名：同意后该用户进入活动参与名单，可以参与抽奖
     */
    @RequireAdmin("仅管理员可以审核报名")
    @RequestMapping("/activity/enrollment/review")
    public CommonResult<Boolean> reviewEnrollment(@Validated @RequestBody ReviewEnrollmentParam param) {
        logger.info("reviewEnrollment ReviewEnrollmentParam:{}", JacksonUtil.writeValueAsString(param));
        activityService.reviewEnrollment(param.getEnrollmentId(), param.getApprove(), param.getRemark());
        return CommonResult.success(true);
    }

    private List<EnrollmentInfoResult> convertToEnrollmentInfoResultList(List<EnrollmentDTO> enrollmentDTOList) {
        return enrollmentDTOList.stream().map(enrollmentDTO -> {
            EnrollmentInfoResult result = new EnrollmentInfoResult();
            result.setEnrollmentId(enrollmentDTO.getEnrollmentId());
            result.setActivityId(enrollmentDTO.getActivityId());
            result.setActivityName(enrollmentDTO.getActivityName());
            result.setUserId(enrollmentDTO.getUserId());
            result.setUserName(enrollmentDTO.getUserName());
            result.setRemark(enrollmentDTO.getRemark());
            result.setEnrollTime(enrollmentDTO.getEnrollTime());
            if (enrollmentDTO.getStatus() != null) {
                result.setStatus(enrollmentDTO.getStatus().name());
                result.setStatusName(enrollmentDTO.getStatus().getMessage());
            }
            return result;
        }).collect(Collectors.toList());
    }
    @RequestMapping("/activity/find-list")
    public CommonResult<FindActivityListResult> findActivityList(PageParam param){
        logger.info("findActivityList FindActivityListParam:{}", JacksonUtil.writeValueAsString(param));
        return CommonResult.success(
                convertToFindActivityListResult(
                        activityService.findActivityList(param)));
    }
    @RequestMapping("/activity-detail/find")
    public CommonResult<GetActivityDetailResult> getActivityDetail(Long activityId) {
        logger.info("getActivityDetail activityId:{}", activityId);
        ActivityDetailDTO detailDTO = activityService.getActivityDetail(activityId);
        return CommonResult.success(convertToGetActivityDetailResult(detailDTO));
    }

    private GetActivityDetailResult convertToGetActivityDetailResult(ActivityDetailDTO detailDTO) {
        if (null == detailDTO) {
            throw new ControllerException(ControllerErrorCodeConstants.GET_ACTIVITY_DETAIL_ERROR);
        }

        GetActivityDetailResult result = new GetActivityDetailResult();
        result.setActivityId(detailDTO.getActivityId());
        result.setActivityName(detailDTO.getActivityName());
        result.setDescription(detailDTO.getDesc());
        result.setValid(detailDTO.valid());
        // 抽奖顺序：一等奖、二、三
        result.setPrizes(
                detailDTO.getPrizeDTOList().stream()
                        .sorted(Comparator.comparingInt(prizeDTO -> prizeDTO.getTiers().getCode()))
                        .map(prizeDTO -> {
                            GetActivityDetailResult.Prize prize = new GetActivityDetailResult.Prize();
                            prize.setPrizeId(prizeDTO.getPrizeId());
                            prize.setName(prizeDTO.getName());
                            prize.setImageUrl(prizeDTO.getImageUrl());
                            prize.setPrice(prizeDTO.getPrice());
                            prize.setDescription(prizeDTO.getDescription());
                            prize.setPrizeTierName(prizeDTO.getTiers().getMessage());
                            prize.setPrizeAmount(prizeDTO.getPrizeAmount());
                            prize.setValid(prizeDTO.valid());
                            return prize;
                        }).collect(Collectors.toList())
        );
        result.setUsers(
                detailDTO.getUserDTOList().stream()
                        .map(userDTO -> {
                            GetActivityDetailResult.User user = new GetActivityDetailResult.User();
                            user.setUserId(userDTO.getUserId());
                            user.setUserName(userDTO.getUserName());
                            user.setValid(userDTO.valid());
                            return user;
                        }).collect(Collectors.toList())
        );
        return result;
    }

    private FindActivityListResult convertToFindActivityListResult(PageListDTO<ActivityDTO> activityList) {
        if (null == activityList) {
            throw new ControllerException(ControllerErrorCodeConstants.FIND_ACTIVITY_LIST_ERROR);
        }
        FindActivityListResult result = new FindActivityListResult();
        result.setTotal(activityList.getTotal());
        result.setRecords(
                activityList.getRecords()
                        .stream()
                        .map(activityDTO -> {
                            FindActivityListResult.ActivityInfo activityInfo = new FindActivityListResult.ActivityInfo();
                            activityInfo.setActivityId(activityDTO.getActivityId());
                            activityInfo.setActivityName(activityDTO.getActivityName());
                            activityInfo.setDescription(activityDTO.getDescription());
                            activityInfo.setValid(activityDTO.valid());
                            activityInfo.setJoinType(activityDTO.getJoinType());
                            return activityInfo;
                        }).collect(Collectors.toList())
        );
        return result;
    }


    private CreateActivityResult convertToCreateActivityResult(CreateActivityDTO createActivityDTO) {
        if (createActivityDTO == null) {
            throw new ControllerException(ControllerErrorCodeConstants.ACTIVITY_CREATE_ERROR);
        }
        CreateActivityResult result = new CreateActivityResult();
        result.setActivityId(createActivityDTO.getActivityId());
        return  result;
    }



}
