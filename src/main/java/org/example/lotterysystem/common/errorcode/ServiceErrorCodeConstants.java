package org.example.lotterysystem.common.errorcode;

public interface ServiceErrorCodeConstants {
    /*
     * 人员模块错误码
     * */
    ErrorCode REGISTER_INFO_EMPTY=new ErrorCode(100,"注册信息为空");
    ErrorCode MAIL_ERROR=new ErrorCode(101,"邮箱错误");
    ErrorCode PHONE_NUMBER_ERROR=new ErrorCode(102,"手机号错误");
    ErrorCode IDENTITY_ERROR=new ErrorCode(103,"身份错误");
    ErrorCode PASSWORD_IS_EMPTY=new ErrorCode(104,"密码没填");
    ErrorCode PASSWORD_ERROR=new ErrorCode(105,"密码错误");
    ErrorCode MAIL_USED=new ErrorCode(106,"邮箱已被使用");
    ErrorCode PHONE_NUMBER_USED=new ErrorCode(107,"手机号已被使用");
    ErrorCode LOGIN_INFO_NOT_EXIST=new ErrorCode(108,"登录信息不存在");
    ErrorCode LOGIN_NOT_EXIST=new ErrorCode(109,"登录方式不存在");
    ErrorCode USER_NOT_EXIST=new ErrorCode(110,"没用用户信息");
    ErrorCode VERIFICATION_CODE_ERROR=new ErrorCode(111,"验证码错误");



    /*
     * 奖品模块错误码
     * */
    ErrorCode PRIZE_NAME_EMPTY=new ErrorCode(200,"奖品名称不能为空");
    ErrorCode CREATE_PRIZE_ERROR=new ErrorCode(201,"奖品创建失败");

    /*
     * 活动模块错误码
     * */
    ErrorCode CREATE_ACTIVITY_INFO_EMPTY=new ErrorCode(300,"创建活动信息为空");
    ErrorCode ACTIVITY_USER_ERROR=new ErrorCode(301,"活动关联人员ID异常");
    ErrorCode ACTIVITY_PRIZE_ERROR=new ErrorCode(302,"活动关联奖品异常");
    ErrorCode PRIZE_USER_AMOUNT_ERROR=new ErrorCode(303,"奖品和人员数量出现异常");
    ErrorCode ACTIVITY_PRIZE_TIERS_ERROR = new ErrorCode(304, "活动奖品等奖设置错误");
    ErrorCode ACTIVITY_STATUS_CONVERT_ERROR = new ErrorCode(305, "活动相关状态转换失败");
    ErrorCode CACHE_ACTIVITY_ID_IS_EMPTY = new ErrorCode(306, "缓存活动的活动id为空");
    ErrorCode CACHE_ACTIVITY_ID_ERROR = new ErrorCode(307, "缓存活动的活动id有误");
    ErrorCode ACTIVITY_USER_EMPTY = new ErrorCode(308, "邀请制活动必须选择参与人员");
    ErrorCode ACTIVITY_NOT_EXIST = new ErrorCode(309, "活动不存在");
    ErrorCode ACTIVITY_NOT_PUBLIC = new ErrorCode(310, "该活动为邀请制，无法报名");
    ErrorCode ACTIVITY_ENROLL_REPEATED = new ErrorCode(311, "您已报名该活动，请等待审核");
    ErrorCode ACTIVITY_NOT_RUNNING = new ErrorCode(312, "活动已结束，无法报名");
    ErrorCode ENROLLMENT_NOT_EXIST = new ErrorCode(313, "报名记录不存在");
    ErrorCode ENROLLMENT_ALREADY_REVIEWED = new ErrorCode(314, "该报名已审核，无法重复处理");
    ErrorCode PARTICIPANT_NOT_ENOUGH = new ErrorCode(315, "参与人数不足奖品数量，无法抽奖");

    /*
     * 抽奖错误码
     * */
    ErrorCode ACTIVITY_OR_PRIZE_IS_EMPTY=new ErrorCode(400,"抽奖活动或奖品不存在");
    ErrorCode ACTIVITY_COMPLETED=new ErrorCode(401,"抽奖活动已完成，无法抽奖");
    ErrorCode ACTIVITY_PRIZE_COMPLETED=new ErrorCode(402,"奖品已被抽取，无法继续");
    ErrorCode WINNER_PRIZE_AMOUNT_ERROR=new ErrorCode(403,"中奖人数与奖品数量不一致，无法抽奖");


//图片错误
    ErrorCode UPLOAD_PIC_ERROR=new ErrorCode(500,"图片错误");
}
