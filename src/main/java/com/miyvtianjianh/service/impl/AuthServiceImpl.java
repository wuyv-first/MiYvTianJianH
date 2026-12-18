package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.common.BusinessException;
import com.miyvtianjianh.common.ErrorCode;
import com.miyvtianjianh.common.IdGenerator;
import com.miyvtianjianh.dto.req.LoginReq;
import com.miyvtianjianh.dto.req.RefreshTokenReq;
import com.miyvtianjianh.dto.req.SendSmsReq;
import com.miyvtianjianh.dto.resp.TokenResp;
import com.miyvtianjianh.entity.MerchantUser;
import com.miyvtianjianh.entity.User;
import com.miyvtianjianh.mapper.MerchantUserMapper;
import com.miyvtianjianh.mapper.UserMapper;
import com.miyvtianjianh.security.JwtUtil;
import com.miyvtianjianh.security.TerminalType;
import com.miyvtianjianh.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String SMS_CODE_PREFIX = "sms:code:";
    private static final String SMS_SENT_PREFIX = "sms:sent:";
    private static final String REFRESH_TOKEN_PREFIX = "refresh:token:";
    private static final String ADMIN_TOKEN_PREFIX = "admin:token:";
    private static final String ROLE_OWNER = "OWNER";

    private final StringRedisTemplate redisTemplate;
    private final UserMapper userMapper;
    private final MerchantUserMapper merchantUserMapper;
    private final JwtUtil jwtUtil;
    private final IdGenerator idGenerator;

    @Override
    public void sendSms(SendSmsReq req) {
        String phone = req.getPhone();
        String sentKey = SMS_SENT_PREFIX + phone;
        Boolean tooFrequent = redisTemplate.hasKey(sentKey);
        if (Boolean.TRUE.equals(tooFrequent)) {
            throw new BusinessException(ErrorCode.SMS_CODE_FREQUENT);
        }

        String code = "123456";
        redisTemplate.opsForValue().set(SMS_CODE_PREFIX + phone + ":LOGIN", code, 5, TimeUnit.MINUTES);
        redisTemplate.opsForValue().set(sentKey, "1", 60, TimeUnit.SECONDS);
        log.info("sendSms phone={} code={} (dev-mode)", phone, code);
    }

    @Override
    public TokenResp login(LoginReq req) {
        String phone = req.getPhone();
        String storedCode = redisTemplate.opsForValue().get(SMS_CODE_PREFIX + phone + ":LOGIN");
        if (storedCode == null || !storedCode.equals(req.getCode())) {
            throw new BusinessException(ErrorCode.SMS_CODE_INVALID);
        }
        redisTemplate.delete(SMS_CODE_PREFIX + phone + ":LOGIN");

        String phoneHash = DigestUtils.md5DigestAsHex(phone.getBytes(StandardCharsets.UTF_8));
        User user = userMapper.selectByPhoneHash(phoneHash);
        if (user == null) {
            user = new User();
            user.setId(idGenerator.nextId());
            user.setPhoneHash(phoneHash);
            user.setPhoneCipher(new byte[0]);
            user.setPhoneMask(phone.substring(0, 3) + "****" + phone.substring(7));
            user.setNickname("蜜友" + phone.substring(phone.length() - 4));
            user.setAvatar("");
            user.setSweetPref("");
            user.setIcePref("");
            user.setSaveChat(1);
            user.setStatus(1);
            userMapper.insert(user);
        } else if (user.getStatus() != 1) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }

        TerminalType terminal = TerminalType.valueOf(req.getSource().toUpperCase());
        String accessToken = jwtUtil.issueAccessToken(user.getId(), terminal);
        String refreshToken = UUID.randomUUID().toString().replace("-", "");
        redisTemplate.opsForValue().set(REFRESH_TOKEN_PREFIX + refreshToken,
                user.getId() + ":" + terminal.name(),
                jwtUtil.getRefreshExpireSec(), TimeUnit.SECONDS);

        TokenResp resp = new TokenResp();
        resp.setAccessToken(accessToken);
        resp.setRefreshToken(refreshToken);
        resp.setExpiresIn(jwtUtil.getAccessExpireSec());

        MerchantUser merchant = merchantUserMapper.selectByUsername(phone);
        if (merchant != null && merchant.getStatus() != null && merchant.getStatus() == 1
                && ROLE_OWNER.equals(merchant.getRole())) {
            String adminToken = "MADMIN_" + UUID.randomUUID().toString().replace("-", "");
            redisTemplate.opsForValue().set(ADMIN_TOKEN_PREFIX + adminToken,
                    merchant.getId() + ":" + merchant.getShopId() + ":" + merchant.getRole(),
                    7, TimeUnit.DAYS);
            merchantUserMapper.updateLastLoginTime(merchant.getId());
            resp.setAdminAccessToken(adminToken);
            resp.setAdminUserId(merchant.getId());
            resp.setAdminShopId(merchant.getShopId());
            resp.setAdminUsername(merchant.getUsername());
            resp.setAdminRealName(merchant.getRealName());
            resp.setAdminRole(merchant.getRole());
        }
        return resp;
    }

    @Override
    public TokenResp refresh(RefreshTokenReq req) {
        String value = redisTemplate.opsForValue().get(REFRESH_TOKEN_PREFIX + req.getRefreshToken());
        if (value == null) {
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }
        String[] parts = value.split(":");
        Long userId = Long.parseLong(parts[0]);
        TerminalType terminal = TerminalType.valueOf(parts[1]);

        String accessToken = jwtUtil.issueAccessToken(userId, terminal);
        TokenResp resp = new TokenResp();
        resp.setAccessToken(accessToken);
        resp.setRefreshToken(req.getRefreshToken());
        resp.setExpiresIn(jwtUtil.getAccessExpireSec());
        return resp;
    }

    @Override
    public void logout(Long userId, String terminal) {
        log.info("logout userId={} terminal={}", userId, terminal);
    }
}