-- ============================================================
-- 蜜语甜鉴 初始化数据脚本
-- 数据库: miyu_tianjian
-- 执行前确保已跑完 schema.sql (建表脚本)
-- 顺序: shop -> category -> product -> merchant_user -> user -> comment -> coupon
-- ============================================================

USE miyu_tianjian;

SET @now = NOW();

-- ============================================================
-- 1. 门店 (selectDefaultShop 查 status=1 deleted=0 ORDER BY id ASC LIMIT 1)
-- ============================================================
INSERT INTO t_shop (id, name, address, longitude, latitude, business_hours, status, deleted, created_time, updated_time) VALUES
(1, '蜜语甜间·旗舰店', '杭州市西湖区文三路 128 号', 120.1245, 30.2769, '09:00 - 22:00', 1, 0, @now, @now);

-- ============================================================
-- 2. 商品分类 (shop_id=1 下的分类)
-- ============================================================
INSERT INTO t_category (id, shop_id, name, sort_no, status, deleted, created_time, updated_time) VALUES
(1, 1, '招牌特调', 1, 1, 0, @now, @now),
(2, 1, '果茶冰品', 2, 1, 0, @now, @now),
(3, 1, '暖心热饮', 3, 1, 0, @now, @now),
(4, 1, '轻食小食', 4, 1, 0, @now, @now);

-- ============================================================
-- 3. 商品 (与前端 fallback 数据对齐, 增强版)
-- ============================================================
INSERT INTO t_product (id, shop_id, category_id, name, image, description, healing_desc, price, stock, sold_count, score_avg, emotion_tags, status, version, deleted, created_time, updated_time) VALUES
(1, 1, 1, '桂花乌龙拿铁',
 '/images/products/photo1.png',
 '现磨桂花乌龙茶与鲜牛乳的温柔碰撞，不苦不涩回甘好',
 '慢下来，这一杯只为你', 22.00, 198, 164, 4.80, 'low,tired,daily', 1, 0, 0, @now, @now),

(2, 1, 1, '海盐焦糖玛奇朵',
 '/images/products/photo2.png',
 '咸甜交织的层次感，温柔不腻口',
 '生活有点苦，来杯甜的', 24.00, 148, 101, 4.60, 'happy,tired,daily', 1, 0, 0, @now, @now),

(3, 1, 2, '草莓芝士冰沙',
 '/images/products/photo3.png',
 '新鲜草莓果肉与芝士奶盖，绵密口感',
 '甜到心窝里的快乐', 27.00, 116, 208, 4.90, 'happy,anxious,daily', 1, 0, 0, @now, @now),

(4, 1, 2, '满杯百香果',
 '/images/products/photo4.png',
 '酸甜解腻，维C满满',
 '阳光正好，值得被温柔对待', 18.00, 292, 326, 4.50, 'low,lonely,daily', 1, 0, 0, @now, @now),

(5, 1, 3, '港式丝袜奶茶',
 '/images/products/photo5.png',
 '经典港式风味，茶香浓郁奶香醇厚',
 '这一口，是家的味道', 20.00, 180, 187, 4.70, 'tired,lonely,daily', 1, 0, 0, @now, @now),

(6, 1, 3, '蜂蜜柚子茶',
 '/images/products/photo6.png',
 '温润养生，适合秋冬的暖意',
 '照顾好自己，才能照顾好爱你的人', 19.00, 234, 189, 4.60, 'low,anxious,daily', 1, 0, 0, @now, @now);

-- ============================================================
-- 4. 商家账号 (账号 + 密码, 密码 = MD5('明文密码' + 'miyu-admin-2026'))
--    19876235965 / admin123 -> 店主 (OWNER)
--    zhangsan    / 123456   -> 店员 (STAFF)
-- ============================================================
INSERT INTO t_merchant_user (id, shop_id, username, password_hash, real_name, role, status, last_login_time, deleted, created_time, updated_time) VALUES
(400001, 1, '19876235965', MD5(CONCAT('admin123',  'miyu-admin-2026')), '蜜语店主', 'OWNER',  1, @now, 0, @now, @now),
(400002, 1, 'zhangsan',    MD5(CONCAT('123456',    'miyu-admin-2026')), '张三',     'STAFF',  1, @now, 0, @now, @now);

-- ============================================================
-- 5. 测试用户 (phone_hash = MD5('手机号'), 登录通过短信验证码)
--    13800001234 / 13812345678 / 13999999999
--    phone_cipher 存空字节, 登录时 AuthServiceImpl 会自动补全 phone_mask
-- ============================================================
INSERT INTO t_user (id, phone_hash, phone_cipher, phone_mask, nickname, avatar, sweet_pref, ice_pref, save_chat, status, version, deleted, created_time, updated_time) VALUES
(500001, MD5('13800001234'), '', '138****1234', '蜜友小甜', '', '半糖', '去冰', 1, 1, 0, 0, @now, @now),
(500002, MD5('13812345678'), '', '138****5678', '蜜友阿苦', '', '少糖', '少冰', 1, 1, 0, 0, @now, @now),
(500003, MD5('13999999999'), '', '139****9999', '蜜友暖心', '', '全糖', '热饮', 1, 1, 0, 0, @now, @now);

-- ============================================================
-- 6. 用户地址 (user_id=500001 的默认地址)
--    phone_cipher 简单用空字节占位
-- ============================================================
INSERT INTO t_user_address (id, user_id, receiver_name, phone_cipher, phone_mask, region, detail, is_default, deleted, created_time, updated_time) VALUES
(600001, 500001, '蜜友小甜', '', '138****1234', '上海市黄浦区', '南京东路100号 蜜语大厦 2301', 1, 0, @now, @now);

-- ============================================================
-- 7. 商品评价 (让商品列表更丰富)
-- ============================================================
INSERT INTO t_product_comment (id, order_item_id, order_id, user_id, product_id, shop_id, star, content, emotion_tag, like_count, is_anonymous, merchant_reply, reply_time, is_top, status, version, deleted, created_time, updated_time) VALUES
(700001, 800001, 900001, 500001, 1, 1, 5, '加班一整天喝到这杯真的太治愈了！桂花香混着奶香，一下子把疲惫都带走了。', 'tired', 23, 1, '感谢您的喜欢，加班辛苦啦~下次来可以试试海盐焦糖玛奇朵哦！', @now, 1, 1, 0, 0, @now, @now),
(700002, 800002, 900001, 500002, 3, 1, 5, '草莓芝士冰沙太好喝了！芝士奶盖一点都不腻，草莓特别新鲜，推荐！', 'happy', 45, 0, '谢谢认可！我们每天都是新鲜草莓现做的~', @now, 0, 1, 0, 0, @now, @now),
(700003, 800003, 900002, 500003, 2, 1, 4, '海盐焦糖玛奇朵咸甜交织，就是稍微有点甜，下次试试少糖版本。', 'daily', 12, 1, '', NULL, 0, 1, 0, 0, @now, @now),
(700004, 800004, 900002, 500001, 4, 1, 5, '满杯百香果真的绝了！酸甜解腻，一口下去心情都变好了~', 'happy', 67, 0, '满杯百香果是我们今年的爆款，谢谢支持！', @now, 1, 1, 0, 0, @now, @now),
(700005, 800005, 900003, 500002, 6, 1, 5, '最近心情很低落，喝了蜂蜜柚子茶感觉暖了一点，谢谢蜜语甜间~', 'low', 89, 0, '抱抱~ 希望这杯茶能给你带去温暖。心情不好的时候随时来店里坐坐呀！', @now, 1, 1, 0, 0, @now, @now),
(700006, 800006, 900003, 500003, 5, 1, 4, '港式丝袜奶茶茶香浓郁，奶味醇厚，冬天喝真的太暖了。', 'daily', 18, 1, '', NULL, 0, 1, 0, 0, @now, @now);

-- ============================================================
-- 8. 优惠券 (用于前端领券/展示)
--    对齐 schema.sql t_coupon 表结构
--    threshold_amount: 使用门槛 0=无门槛, reduce_amount: 减免金额
--    total_stock: 发放总量 0=不限量, issued_count: 已领数量
--    valid_from/valid_to: 生效/失效时间
-- ============================================================
INSERT INTO t_coupon (id, name, threshold_amount, reduce_amount, total_stock, issued_count, per_user_limit, valid_from, valid_to, status, version, deleted, created_time, updated_time) VALUES
(100001, '新人首单减5元', 0.00,  5.00, 1000, 0, 1, @now, DATE_ADD(@now, INTERVAL 30 DAY), 1, 0, 0, @now, @now),
(100002, '满30减10',     30.00, 10.00, 500,  0, 1, @now, DATE_ADD(@now, INTERVAL 60 DAY), 1, 0, 0, @now, @now),
(100003, '满20减3元',    20.00, 3.00, 200,  0, 1, @now, DATE_ADD(@now, INTERVAL 45 DAY), 1, 0, 0, @now, @now);

-- ============================================================
-- 验证查询 (执行完后可以跑)
-- ============================================================
-- SELECT '门店' AS tbl, COUNT(*) AS cnt FROM t_shop WHERE deleted=0
-- UNION ALL SELECT '分类', COUNT(*) FROM t_category WHERE deleted=0
-- UNION ALL SELECT '商品', COUNT(*) FROM t_product WHERE deleted=0 AND status=1
-- UNION ALL SELECT '商家账号', COUNT(*) FROM t_merchant_user WHERE deleted=0
-- UNION ALL SELECT '用户', COUNT(*) FROM t_user WHERE deleted=0
-- UNION ALL SELECT '评价', COUNT(*) FROM t_product_comment WHERE deleted=0
-- UNION ALL SELECT '优惠券', COUNT(*) FROM t_coupon WHERE deleted=0;