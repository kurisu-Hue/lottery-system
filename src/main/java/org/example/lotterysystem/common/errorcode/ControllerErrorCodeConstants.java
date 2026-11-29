package org.example.lotterysystem.common.errorcode;

public interface ControllerErrorCodeConstants {
    /*
    * 人员模块错误码
    * */
   public static ErrorCode REGISTER_ERROR = new ErrorCode(100,"人员出现错误");

    public static ErrorCode LOGIN_ERROR = new ErrorCode(101,"登录失败异常");

    public static ErrorCode ADMIN_REGISTER_FORBIDDEN = new ErrorCode(102,"只有管理员可以创建管理员账号");


    /*
    * 活动模块错误码
    * */
    public static ErrorCode ACTIVITY_CREATE_ERROR = new ErrorCode(200,"创建活动失败");
    public static ErrorCode FIND_ACTIVITY_LIST_ERROR=new ErrorCode(201,"活动信息获取失败");
    public static ErrorCode GET_ACTIVITY_DETAIL_ERROR=new ErrorCode(202,"获取活动详细失败");
    /*
    * 奖品模块错误码
    * */
    public static ErrorCode FIND_PRIZE_LIST_ERROR = new ErrorCode(300,"奖品信息错误");

    /*
    * 抽奖错误码
    * */
}
