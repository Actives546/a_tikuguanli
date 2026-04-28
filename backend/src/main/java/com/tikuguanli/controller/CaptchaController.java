package com.tikuguanli.controller;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.tikuguanli.common.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/captcha")
@RequiredArgsConstructor
public class CaptchaController {

    private final DefaultKaptcha defaultKaptcha;
    private final StringRedisTemplate stringRedisTemplate;

    private static final String CAPTCHA_PREFIX = "captcha:";
    private static final String SMS_CODE_PREFIX = "sms:";
    private static final String SMS_SEND_LIMIT_PREFIX = "sms:limit:";
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    @GetMapping("/image")
    public Result<Map<String, String>> getCaptcha() {
        String captchaText = defaultKaptcha.createText();
        BufferedImage image = defaultKaptcha.createImage(captchaText);

        String captchaKey = UUID.randomUUID().toString().replace("-", "");
        String redisKey = CAPTCHA_PREFIX + captchaKey;
        stringRedisTemplate.opsForValue().set(redisKey, captchaText, 5, TimeUnit.MINUTES);

        String base64Image;
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", outputStream);
            base64Image = Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("生成验证码失败");
        }

        Map<String, String> result = new HashMap<>();
        result.put("captchaKey", captchaKey);
        result.put("captchaImage", "data:image/png;base64," + base64Image);

        return Result.success(result);
    }

    @PostMapping("/sms")
    public Result<String> sendSmsCode(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String type = params.get("type");

        if (!StringUtils.hasText(phone)) {
            return Result.error("手机号不能为空");
        }

        if (!PHONE_PATTERN.matcher(phone).matches()) {
            return Result.error("手机号格式不正确");
        }

        String limitKey = SMS_SEND_LIMIT_PREFIX + phone;
        String hasSent = stringRedisTemplate.opsForValue().get(limitKey);
        if (StringUtils.hasText(hasSent)) {
            return Result.error("验证码发送频繁，请稍后再试");
        }

        String smsCode = String.format("%06d", (int) ((Math.random() * 9 + 1) * 100000));

        String smsKey = SMS_CODE_PREFIX + phone;
        stringRedisTemplate.opsForValue().set(smsKey, smsCode, 5, TimeUnit.MINUTES);

        stringRedisTemplate.opsForValue().set(limitKey, "1", 60, TimeUnit.SECONDS);

        System.out.println("【短信验证码】手机号: " + phone + ", 验证码: " + smsCode);

        return Result.success("验证码已发送");
    }
}
