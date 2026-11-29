package org.example.lotterysystem.service.Impl;

import org.example.lotterysystem.common.Util.JacksonUtil;
import org.example.lotterysystem.common.Util.RedisUtil;
import org.example.lotterysystem.common.context.LoginContext;
import org.example.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import org.example.lotterysystem.common.exceotion.ServiceException;
import org.example.lotterysystem.controller.param.CreateActivityParam;
import org.example.lotterysystem.controller.param.CreatePrizeByActivityParam;
import org.example.lotterysystem.controller.param.CreateUserByActivityParam;
import org.example.lotterysystem.controller.param.PageParam;
import org.example.lotterysystem.dao.dataobject.ActivityDO;
import org.example.lotterysystem.dao.dataobject.ActivityEnrollmentDO;
import org.example.lotterysystem.dao.dataobject.ActivityPrizeDO;
import org.example.lotterysystem.dao.dataobject.ActivityUserDO;
import org.example.lotterysystem.dao.dataobject.PrizeDO;
import org.example.lotterysystem.dao.dataobject.UserDO;
import org.example.lotterysystem.dao.mapper.*;
import org.example.lotterysystem.service.ActivityService;
import org.example.lotterysystem.service.dto.ActivityDTO;
import org.example.lotterysystem.service.dto.ActivityDetailDTO;
import org.example.lotterysystem.service.dto.CreateActivityDTO;
import org.example.lotterysystem.service.dto.EnrollmentDTO;
import org.example.lotterysystem.service.dto.PageListDTO;
import org.example.lotterysystem.service.enums.ActivityJoinTypeEnum;
import org.example.lotterysystem.service.enums.ActivityPrizeStatusEnum;
import org.example.lotterysystem.service.enums.ActivityPrizeTiersEnum;
import org.example.lotterysystem.service.enums.ActivityStatusEnum;
import org.example.lotterysystem.service.enums.ActivityUserStatusEnum;
import org.example.lotterysystem.service.enums.EnrollmentStatusEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
@Service
public class ActivityServiceImpl implements ActivityService {
    /**
     * 活动缓存前置，为了区分业务
     */
    private final String ACTIVITY_PREFIX = "ACTIVITY_";
    /**
     * 活动缓存过期时间
     */
    private final Long ACTIVITY_TIMEOUT = 60 * 60 * 24 * 3L;
    private static final Logger logger = LoggerFactory.getLogger(ActivityServiceImpl.class);
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PrizeMapper prizeMapper;
    @Autowired
    private ActivityMapper activityMapper;
    @Autowired
    private ActivityUserMapper activityUserMapper;
    @Autowired
    private ActivityPrizeMapper activityPrizeMapper;
    @Autowired
    private ActivityEnrollmentMapper activityEnrollmentMapper;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    @Transactional(rollbackFor =  Exception.class)
    public CreateActivityDTO createActivity(CreateActivityParam param) {
        //校验活动信息是否正确
        checkActivityINfo(param);

        //保存活动信息
        ActivityDO  activityDO = new ActivityDO();
        activityDO.setActivityName(param.getActivityName());
        activityDO.setDescription(param.getDescription());
        activityDO.setStatus(ActivityStatusEnum.RUNNING.name());
        //参与方式：不传按邀请制处理，兼容旧前端
        activityDO.setJoinType(resolveJoinType(param).name());
        activityMapper.insert(activityDO);
        //保存活动奖品关联信息
        List<CreatePrizeByActivityParam> prizeParams = param.getActivityPrizeList();
        List<ActivityPrizeDO> activityPrizeDOList = prizeParams.stream()
                .map(prizeParam -> {
                    ActivityPrizeDO activityPrizeDO = new ActivityPrizeDO();
                    activityPrizeDO.setActivityId(activityDO.getId());
                    activityPrizeDO.setPrizeId(prizeParam.getPrizeId());
                    activityPrizeDO.setPrizeAmount(prizeParam.getPrizeAmount());
                    activityPrizeDO.setPrizeTiers(prizeParam.getPrizeTiers());
                    activityPrizeDO.setStatus(ActivityPrizeStatusEnum.INIT.name());
                    return activityPrizeDO;
                }).collect(Collectors.toList());
        activityPrizeMapper.batchInsert(activityPrizeDOList);
        //保存活动人员关联信息
        //公开制创建时可能一个人都没勾选，这里必须判空
        List<CreateUserByActivityParam> userParams = param.getActivityUserList() == null
                ? Collections.emptyList() : param.getActivityUserList();
        List<ActivityUserDO> activityUserDOList = userParams.stream()
                .map(userParam -> {
                    ActivityUserDO activityUserDO = new ActivityUserDO();
                    activityUserDO.setActivityId(activityDO.getId());
                    activityUserDO.setUserId(userParam.getUserId());
                    activityUserDO.setUserName(userParam.getUserName());
                    activityUserDO.setStatus(ActivityUserStatusEnum.INIT.name());
                    return activityUserDO;
                }).collect(Collectors.toList());
        //空集合不能走批量插入，否则 SQL 会拼出 values 后面为空的非法语句
        if (!activityUserDOList.isEmpty()) {
            activityUserMapper.batchInsert(activityUserDOList);
        }
        //整合完整活动信息,存放 redis
        // activityId: ActivityDetailDTO:活动+奖品+人员
        // 先获取奖品基本属性列表
        // 获取需要查询的奖品id
        List<Long> prizeIds = param.getActivityPrizeList().stream()
                .map(CreatePrizeByActivityParam::getPrizeId)
                .distinct()
                .collect(Collectors.toList());
        List<PrizeDO> prizeDOList = prizeMapper.batchSelectByIds(prizeIds);

        ActivityDetailDTO detailDTO = convertToActivityDetailDTO(activityDO, activityUserDOList,
                prizeDOList, activityPrizeDOList);
        cacheActivity(detailDTO);

        //构造返回
        CreateActivityDTO createActivityDTO = new CreateActivityDTO();
        createActivityDTO.setActivityId(activityDO.getId());
        return createActivityDTO;
    }

    @Override
    public PageListDTO<ActivityDTO> findActivityList(PageParam param) {
        // 获取总量
        int total = activityMapper.count();

        // 获取当前页列表
        List<ActivityDO> activityDOList = activityMapper.selectActivityList(param.offset(), param.getPageSize());
        List<ActivityDTO> activityDTOList = activityDOList.stream()
                .map(activityDO -> {
                    ActivityDTO activityDTO = new ActivityDTO();
                    activityDTO.setActivityId(activityDO.getId());
                    activityDTO.setActivityName(activityDO.getActivityName());
                    activityDTO.setDescription(activityDO.getDescription());
                    activityDTO.setStatus(ActivityStatusEnum.forName(activityDO.getStatus()));
                    activityDTO.setJoinType(activityDO.getJoinType());
                    return activityDTO;
                }).collect(Collectors.toList());
        return new PageListDTO<>(total, activityDTOList);
    }

    @Override
    public ActivityDetailDTO getActivityDetail(Long activityId) {
        if (null == activityId) {
            logger.warn("查询活动详细信息失败，activityId为空！");
            return null;
        }
        // 查询 redis
        ActivityDetailDTO detailDTO = getActivityFromCache(activityId);
        if (null != detailDTO) {
            logger.info("查询活动详细信息成功！detailDTO={}",
                    JacksonUtil.writeValueAsString(detailDTO));
            return detailDTO;
        }

        // 如果redis不存在，查表
        // 活动表
        ActivityDO aDO = activityMapper.selectById(activityId);

        // 活动奖品表
        List<ActivityPrizeDO> apDOList =  activityPrizeMapper.selectByActivityId(activityId);

        // 活动人员表
        List<ActivityUserDO> auDOList = activityUserMapper.selectByActivityId(activityId);

        // 奖品表: 先获取要查询的奖品id
        List<Long> prizeIds = apDOList.stream()
                .map(ActivityPrizeDO::getPrizeId)
                .collect(Collectors.toList());
        List<PrizeDO> pDOList = prizeMapper.batchSelectByIds(prizeIds);
        // 整合活动详细信息，存放redis
        detailDTO = convertToActivityDetailDTO(aDO, auDOList, pDOList, apDOList);
        cacheActivity(detailDTO);
        // 返回
        return detailDTO;
    }

    @Override
    public void cacheActivity(Long activityId) {
        if (null == activityId) {
            logger.warn("要缓存的活动id为空！");
            throw new ServiceException(ServiceErrorCodeConstants.CACHE_ACTIVITY_ID_IS_EMPTY);
        }

        // 查询表数据：活动表、关联奖品、关联人员、奖品信息表
        ActivityDO aDO = activityMapper.selectById(activityId);
        if (null == aDO) {
            logger.error("要缓存的活动id有误！");
            throw new ServiceException(ServiceErrorCodeConstants.CACHE_ACTIVITY_ID_ERROR);
        }
        // 活动奖品表
        List<ActivityPrizeDO> apDOList =  activityPrizeMapper.selectByActivityId(activityId);
        // 活动人员表
        List<ActivityUserDO> auDOList = activityUserMapper.selectByActivityId(activityId);
        // 奖品表: 先获取要查询的奖品id
        List<Long> prizeIds = apDOList.stream()
                .map(ActivityPrizeDO::getPrizeId)
                .collect(Collectors.toList());
        List<PrizeDO> pDOList = prizeMapper.batchSelectByIds(prizeIds);
        // 整合活动详细信息，存放redis
        cacheActivity(
                convertToActivityDetailDTO(aDO, auDOList,
                        pDOList, apDOList));

    }

    private void cacheActivity(ActivityDetailDTO detailDTO) {
        // key: ACTIVITY_12
        // value: ActivityDetailDTO(json)
        if (null == detailDTO || null == detailDTO.getActivityId()) {
            logger.warn("要缓存的活动信息不存在!");
            return;
        }

        try {
            redisUtil.set(ACTIVITY_PREFIX + detailDTO.getActivityId(),
                    JacksonUtil.writeValueAsString(detailDTO),
                    ACTIVITY_TIMEOUT);
        } catch (Exception e) {
            logger.error("缓存活动异常，ActivityDetailDTO={}",
                    JacksonUtil.writeValueAsString(detailDTO),
                    e);
        }
    }

    private ActivityDetailDTO getActivityFromCache(Long activityId) {
        if (null == activityId) {
            logger.warn("获取缓存活动数据的activityId为空！");
            return null;
        }
        try {
            String str = redisUtil.get(ACTIVITY_PREFIX + activityId);
            if (!StringUtils.hasText(str)) {
                logger.info("获取的缓存活动数据为空！key={}", ACTIVITY_PREFIX + activityId);
                return null;
            }
            return JacksonUtil.readValue(str, ActivityDetailDTO.class);
        } catch (Exception e) {
            logger.error("从缓存中获取活动信息异常，key={}", ACTIVITY_PREFIX + activityId, e);
            return null;
        }

    }

    private ActivityDetailDTO convertToActivityDetailDTO(ActivityDO activityDO, List<ActivityUserDO> activityUserDOList,
                                                         List<PrizeDO> prizeDOList, List<ActivityPrizeDO> activityPrizeDOList) {
        ActivityDetailDTO detailDTO = new ActivityDetailDTO();
        detailDTO.setActivityId(activityDO.getId());
        detailDTO.setActivityName(activityDO.getActivityName());
        detailDTO.setDesc(activityDO.getDescription());
        detailDTO.setStatus(ActivityStatusEnum.forName(activityDO.getStatus()));

        // apDO: {prizeId，amount, status}, {prizeId，amount, status}
        // pDO: {prizeid, name....},{prizeid, name....},{prizeid, name....}
        /**
         * 获取奖品信息
         */
        List<ActivityDetailDTO.PrizeDTO> prizeDTOList = activityPrizeDOList
                .stream()
                .map(apDO -> {
                    ActivityDetailDTO.PrizeDTO prizeDTO = new ActivityDetailDTO.PrizeDTO();
                    prizeDTO.setPrizeId(apDO.getPrizeId());
                    Optional<PrizeDO> optionalPrizeDO = prizeDOList.stream()
                            .filter(prizeDO -> prizeDO.getId().equals(apDO.getPrizeId()))
                            .findFirst();
                    // 如果PrizeDO为空，不执行当前方法，不为空才执行
                    optionalPrizeDO.ifPresent(prizeDO -> {
                        prizeDTO.setName(prizeDO.getName());
                        prizeDTO.setImageUrl(prizeDO.getImageUrl());
                        prizeDTO.setPrice(prizeDO.getPrice());
                        prizeDTO.setDescription(prizeDO.getDescription());
                    });
                    prizeDTO.setTiers(ActivityPrizeTiersEnum.forName(apDO.getPrizeTiers()));
                    prizeDTO.setPrizeAmount(apDO.getPrizeAmount());
                    prizeDTO.setStatus(ActivityPrizeStatusEnum.forName(apDO.getStatus()));
                    return prizeDTO;
                }).collect(Collectors.toList());
        detailDTO.setPrizeDTOList(prizeDTOList);
/**
 * 获取人员信息
 */
        List<ActivityDetailDTO.UserDTO> userDTOList = activityUserDOList.stream()
                .map(auDO -> {
                    ActivityDetailDTO.UserDTO userDTO = new ActivityDetailDTO.UserDTO();
                    userDTO.setUserId(auDO.getUserId());
                    userDTO.setUserName(auDO.getUserName());
                    userDTO.setStatus(ActivityUserStatusEnum.forName(auDO.getStatus()));
                    return userDTO;
                }).collect(Collectors.toList());
        detailDTO.setUserDTOList(userDTOList);
        return detailDTO;
    }

    /**
     *
     * @param param
     */
    private void checkActivityINfo(CreateActivityParam param) {
        if(param == null) {
            throw new ServiceException(ServiceErrorCodeConstants.CREATE_ACTIVITY_INFO_EMPTY);
        }

        //参与方式：不传按邀请制处理，兼容旧前端
        ActivityJoinTypeEnum joinType = resolveJoinType(param);
        List<CreateUserByActivityParam> userParams = param.getActivityUserList() == null
                ? Collections.emptyList() : param.getActivityUserList();

        /**
         * 确认人员ID是否在表中存在
         * 邀请制：管理员必须勾选人员
         * 公开制：创建时可以为空，由普通用户自己报名
         */
        if (!joinType.isPublic()) {
            if (userParams.isEmpty()) {
                throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_USER_EMPTY);
            }
            List<Long> userIds = userParams.stream().
                    map(CreateUserByActivityParam :: getUserId).
                    distinct()//去重
                    .collect(Collectors.toList());
            List<Long> existUserIds = userMapper.selectExistByIds(userIds);
            userIds.forEach(userId->{
                if(!existUserIds.contains(userId)) {
                    throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_USER_ERROR);
                }
            });
        }
        /**
         * 确认确认奖品ID是否在表中存在
         */
        List<Long> prizeIds=param.getActivityPrizeList().stream().
                map(CreatePrizeByActivityParam:: getPrizeId).
                distinct()//去重
                .collect(Collectors.toList());
        List<Long> existPrizeIds=prizeMapper.selectExistByIds(prizeIds);
        prizeIds.forEach(prizeId->{
            if(!existPrizeIds.contains(prizeId)) {
                throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_PRIZE_ERROR);
            }
        });

        /**                                              ← 新增
         * 确认奖品等奖是否正确                             ← 新增
         */
        param.getActivityPrizeList().forEach(prizeParam -> {
            if (ActivityPrizeTiersEnum.forName(prizeParam.getPrizeTiers()) == null) {
                throw new ServiceException(
                        ServiceErrorCodeConstants.ACTIVITY_PRIZE_TIERS_ERROR);
            }
        });
        /**
         * 确保人员数量大于等于奖品数量
         * 公开制创建时还没人报名，这项校验推迟到抽奖前再做
         */
        if (!joinType.isPublic()) {
            int userAmount = userParams.size();
            long prizeAmount = param.getActivityPrizeList().stream().
                    mapToLong(CreatePrizeByActivityParam :: getPrizeAmount).sum();
            if(prizeAmount > userAmount) {
                throw new ServiceException(ServiceErrorCodeConstants.PRIZE_USER_AMOUNT_ERROR);
            }
        }
    }

    /**
     * 解析活动的参与方式
     * <p>
     * 老前端不传 joinType，按邀请制处理，保证历史行为不变
     */
    private ActivityJoinTypeEnum resolveJoinType(CreateActivityParam param) {
        ActivityJoinTypeEnum joinType = ActivityJoinTypeEnum.fromName(param.getJoinType());
        return joinType == null ? ActivityJoinTypeEnum.INVITE : joinType;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enrollActivity(Long activityId) {
        Long userId = LoginContext.getUserId();
        if (userId == null) {
            throw new ServiceException(ServiceErrorCodeConstants.USER_NOT_EXIST);
        }

        //活动必须存在
        ActivityDO activityDO = activityMapper.selectById(activityId);
        if (activityDO == null) {
            throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_NOT_EXIST);
        }
        //只有公开制活动可以报名
        ActivityJoinTypeEnum joinType = ActivityJoinTypeEnum.fromName(activityDO.getJoinType());
        if (joinType != ActivityJoinTypeEnum.PUBLIC) {
            throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_NOT_PUBLIC);
        }
        //活动已结束不能报名
        if (!ActivityStatusEnum.RUNNING.name().equalsIgnoreCase(activityDO.getStatus())) {
            throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_NOT_RUNNING);
        }
        //同一活动不能重复报名
        ActivityEnrollmentDO exist = activityEnrollmentMapper
                .selectByActivityIdAndUserId(activityId, userId);
        if (exist != null) {
            throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_ENROLL_REPEATED);
        }

        UserDO userDO = userMapper.selectById(userId);
        if (userDO == null) {
            throw new ServiceException(ServiceErrorCodeConstants.USER_NOT_EXIST);
        }

        ActivityEnrollmentDO record = new ActivityEnrollmentDO();
        record.setActivityId(activityId);
        record.setUserId(userId);
        record.setUserName(userDO.getUserName());
        record.setStatus(EnrollmentStatusEnum.PENDING.name());
        try {
            activityEnrollmentMapper.insert(record);
        } catch (DuplicateKeyException e) {
            //并发重复点击时数据库唯一索引兜底
            logger.warn("重复报名，activityId={}, userId={}", activityId, userId);
            throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_ENROLL_REPEATED);
        }
        logger.info("报名成功，activityId={}, userId={}, userName={}",
                activityId, userId, userDO.getUserName());
    }

    @Override
    public List<EnrollmentDTO> findMyEnrollments() {
        Long userId = LoginContext.getUserId();
        if (userId == null) {
            throw new ServiceException(ServiceErrorCodeConstants.USER_NOT_EXIST);
        }
        List<ActivityEnrollmentDO> enrollments = activityEnrollmentMapper.selectByUserId(userId);
        if (enrollments.isEmpty()) {
            return Collections.emptyList();
        }
        //一次性把活动名查出来，避免循环查库
        List<Long> activityIds = enrollments.stream()
                .map(ActivityEnrollmentDO::getActivityId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> activityNameMap = activityMapper.selectByIds(activityIds).stream()
                .collect(Collectors.toMap(ActivityDO::getId, ActivityDO::getActivityName));

        return enrollments.stream().map(enrollmentDO -> {
            EnrollmentDTO dto = new EnrollmentDTO();
            dto.setEnrollmentId(enrollmentDO.getId());
            dto.setActivityId(enrollmentDO.getActivityId());
            dto.setActivityName(activityNameMap.getOrDefault(enrollmentDO.getActivityId(), ""));
            dto.setUserId(enrollmentDO.getUserId());
            dto.setUserName(enrollmentDO.getUserName());
            dto.setStatus(EnrollmentStatusEnum.fromName(enrollmentDO.getStatus()));
            dto.setRemark(enrollmentDO.getRemark());
            dto.setEnrollTime(enrollmentDO.getGmtCreate());
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<EnrollmentDTO> findEnrollmentsByActivity(Long activityId) {
        if (activityId == null) {
            throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_NOT_EXIST);
        }
        ActivityDO activityDO = activityMapper.selectById(activityId);
        if (activityDO == null) {
            throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_NOT_EXIST);
        }
        List<ActivityEnrollmentDO> enrollments = activityEnrollmentMapper.selectByActivityId(activityId);
        return enrollments.stream().map(enrollmentDO -> {
            EnrollmentDTO dto = new EnrollmentDTO();
            dto.setEnrollmentId(enrollmentDO.getId());
            dto.setActivityId(enrollmentDO.getActivityId());
            dto.setActivityName(activityDO.getActivityName());
            dto.setUserId(enrollmentDO.getUserId());
            dto.setUserName(enrollmentDO.getUserName());
            dto.setStatus(EnrollmentStatusEnum.fromName(enrollmentDO.getStatus()));
            dto.setRemark(enrollmentDO.getRemark());
            dto.setEnrollTime(enrollmentDO.getGmtCreate());
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewEnrollment(Long enrollmentId, Boolean approve, String remark) {
        if (enrollmentId == null || approve == null) {
            throw new ServiceException(ServiceErrorCodeConstants.ENROLLMENT_NOT_EXIST);
        }
        ActivityEnrollmentDO enrollmentDO = activityEnrollmentMapper.selectById(enrollmentId);
        if (enrollmentDO == null) {
            throw new ServiceException(ServiceErrorCodeConstants.ENROLLMENT_NOT_EXIST);
        }
        //只能审核待审核的记录，已处理过的不允许再审
        if (!EnrollmentStatusEnum.PENDING.name().equalsIgnoreCase(enrollmentDO.getStatus())) {
            throw new ServiceException(ServiceErrorCodeConstants.ENROLLMENT_ALREADY_REVIEWED);
        }

        if (!approve) {
            activityEnrollmentMapper.updateStatus(enrollmentId,
                    EnrollmentStatusEnum.REJECTED.name(), remark);
            logger.info("报名被拒绝，enrollmentId={}, userId={}", enrollmentId, enrollmentDO.getUserId());
            return;
        }

        //同意：先看这个人是否已经在活动参与名单里（比如管理员创建时就勾选了他）
        List<ActivityUserDO> existList = activityUserMapper.batchSelectByAUIds(
                enrollmentDO.getActivityId(), Collections.singletonList(enrollmentDO.getUserId()));
        if (existList.isEmpty()) {
            ActivityUserDO activityUserDO = new ActivityUserDO();
            activityUserDO.setActivityId(enrollmentDO.getActivityId());
            activityUserDO.setUserId(enrollmentDO.getUserId());
            activityUserDO.setUserName(enrollmentDO.getUserName());
            activityUserDO.setStatus(ActivityUserStatusEnum.INIT.name());
            try {
                activityUserMapper.batchInsert(Collections.singletonList(activityUserDO));
            } catch (DuplicateKeyException e) {
                //activity_user 上有 (activity_id,user_id) 唯一索引，并发审核时兜底
                logger.warn("该用户已在活动参与名单中，activityId={}, userId={}",
                        enrollmentDO.getActivityId(), enrollmentDO.getUserId());
            }
        }
        activityEnrollmentMapper.updateStatus(enrollmentId,
                EnrollmentStatusEnum.APPROVED.name(), remark);

        //名单变了，刷新活动详情缓存，否则抽奖页读到的还是旧名单
        try {
            cacheActivity(enrollmentDO.getActivityId());
        } catch (Exception e) {
            logger.warn("审核通过后刷新活动缓存失败，activityId={}", enrollmentDO.getActivityId(), e);
        }
        logger.info("报名审核通过，enrollmentId={}, activityId={}, userId={}",
                enrollmentId, enrollmentDO.getActivityId(), enrollmentDO.getUserId());
    }

}

