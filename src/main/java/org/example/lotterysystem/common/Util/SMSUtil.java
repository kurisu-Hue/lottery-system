package org.example.lotterysystem.common.Util;

import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponseBody;
import com.aliyun.teaopenapi.models.Config;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 阿里云短信认证工具类（号码认证服务-短信认证，包名 com.aliyun.dypnsapi20170525 2.x）
 * <p>
 * 为什么用这个 SDK 而不是短信服务(dysmsapi)的 SendSms：
 * 短信认证控制台里的「赠送签名」「赠送模板」属于号码认证服务这个产品，
 * 用短信服务的 SendSms 发送会返回 isv.SMS_SIGNATURE_ILLEGAL（该账号下找不到对应签名）。
 * 短信认证对应的接口是 SendSmsVerifyCode，域名 dypnsapi.aliyuncs.com。
 * <p>
 * 该 SDK 是旧版 tea 风格，和原来的 darabonba V2 不同：
 * 1. 用 new Client(Config) 构建，Config.endpoint 指定域名
 * 2. 请求对象用 setXxx 链式赋值
 * 3. 方法是同步的，直接返回 Response，不是 CompletableFuture
 */
@Component
public class SMSUtil {

    private static final Logger logger = LoggerFactory.getLogger(SMSUtil.class);

    /** 短信认证服务的接口域名 */
    private static final String ENDPOINT = "dypnsapi.aliyuncs.com";

    /** 阿里云短信发送成功的 code，不是 message */
    private static final String SUCCESS_CODE = "OK";

    @Value("${sms.sign-name}")
    private String signName;
    @Value("${sms.access-key-id}")
    private String accessKeyId;
    @Value("${sms.access-key-secret}")
    private String accessKeySecret;

    /**
     * Client 内部维护连接，线程安全，全应用复用一个实例即可
     */
    private Client client;

    @PostConstruct
    public void init() {
        try {
            Config config = new Config()
                    .setAccessKeyId(accessKeyId)
                    .setAccessKeySecret(accessKeySecret);
            config.endpoint = ENDPOINT;
            this.client = new Client(config);
            logger.info("阿里云短信认证客户端初始化完成，endpoint={}，signName={}", ENDPOINT, signName);
        } catch (Exception e) {
            // 初始化失败不能影响应用启动，发送时再报错即可
            logger.error("阿里云短信认证客户端初始化失败，endpoint={}", ENDPOINT, e);
        }
    }

    /**
     * 发送短信（验证码 / 通知）
     *
     * @param templateCode  短信模板编号，如 SMS_339545046
     * @param phoneNumbers  手机号，短信认证接口只支持单个号码
     * @param templateParam 模板参数 JSON 字符串，如 {"code":"1234"}
     */
    public void sendMessage(String templateCode, String phoneNumbers, String templateParam) {
        if (client == null) {
            logger.error("短信认证客户端未初始化，无法发送，templateCode={}，phone={}", templateCode, phoneNumbers);
            return;
        }

        SendSmsVerifyCodeRequest request = new SendSmsVerifyCodeRequest()
                .setSignName(signName)
                .setTemplateCode(templateCode)
                .setPhoneNumber(phoneNumbers)
                .setTemplateParam(templateParam);

        try {
            SendSmsVerifyCodeResponse response = client.sendSmsVerifyCode(request);
            SendSmsVerifyCodeResponseBody body = response == null ? null : response.getBody();

            if (body != null && SUCCESS_CODE.equals(body.getCode())) {
                logger.info("向{}发送信息成功，templateCode={}，requestId={}",
                        phoneNumbers, templateCode, body.getRequestId());
                return;
            }
            // 失败时 body 可能为 null，这里必须先判空再取值，否则 NPE 会盖掉真实错误
            logger.error("向{}发送信息失败，templateCode={}，code={}，message={}",
                    phoneNumbers, templateCode,
                    body == null ? null : body.getCode(),
                    body == null ? "响应体为空" : body.getMessage());
        } catch (Exception e) {
            logger.error("向{}发送信息失败，templateCode={}", phoneNumbers, templateCode, e);
        }
    }
}
