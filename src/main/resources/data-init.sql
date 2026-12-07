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
(100001, '蜜语甜鉴·中央旗舰店', '上海市黄浦区人民广场南京东路88号', 121.4737, 31.2304, '09:00 - 22:00', 1, 0, @now, @now);

-- ============================================================
-- 2. 商品分类 (shop_id=100001 下的分类)
-- ============================================================
INSERT INTO t_category (id, shop_id, name, sort_no, status, deleted, created_time, updated_time) VALUES
(200001, 100001, '茶饮',     1, 1, 0, @now, @now),
(200002, 100001, '甜品',     2, 1, 0, @now, @now),
(200003, 100001, '低糖',     3, 1, 0, @now, @now),
(200004, 100001, '新品上线', 4, 1, 0, @now, @now),
(200005, 100001, '治愈特调', 5, 1, 0, @now, @now);

-- ============================================================
-- 3. 商品 (与前端 fallback 数据对齐, 增强版)
-- ============================================================
INSERT INTO t_product (id, shop_id, category_id, name, image, description, healing_desc, price, stock, sold_count, score_avg, emotion_tags, status, version, deleted, created_time, updated_time) VALUES
(300001, 100001, 200001, '焦糖奶茶',
 'https://a0ai.marscode.cn/api/ide/v1/text_to_image?prompt=creamy%20caramel%20milk%20tea%20in%20a%20clear%20cup%2C%20warm%20lighting%2C%20cozy%20atmosphere&image_size=square_hd',
 '香浓丝滑的焦糖奶茶，选用进口红茶底配上甜蜜焦糖酱，温暖每一个疲惫的瞬间。',
 '香浓丝滑 · 暖心治愈', 22.00, 120, 356, 4.90, 'low,tired,daily', 1, 0, 0, @now, @now),

(300002, 100001, 200002, '草莓奶油蛋糕',
 'https://a0ai.marscode.cn/api/ide/v1/text_to_image?prompt=delicate%20strawberry%20cream%20cake%20on%20a%20white%20plate%2C%20fresh%20strawberries%2C%20soft%20pink%20color&image_size=square_hd',
 '新鲜草莓层层叠加，轻盈的奶油如云朵般柔软，每一口都是甜蜜惊喜。',
 '鲜果酸甜 · 柔软如云', 28.00, 80, 218, 4.80, 'happy,daily', 1, 0, 0, @now, @now),

(300003, 100001, 200002, '焦糖布丁',
 'https://a0ai.marscode.cn/api/ide/v1/text_to_image?prompt=classic%20caramel%20pudding%20with%20golden%20caramel%20sauce%2C%20smooth%20silky%20texture%2C%20elegant%20dessert&image_size=square_hd',
 '经典法式焦糖布丁，入口即化，焦糖香气在舌尖层层绽放。',
 '焦糖香气 · 入口即化', 18.00, 150, 423, 4.70, 'low,anxious,daily', 1, 0, 0, @now, @now),

(300004, 100001, 200003, '零卡柠檬气泡饮',
 'https://a0ai.marscode.cn/api/ide/v1/text_to_image?prompt=refreshing%20lemon%20sparkling%20drink%20with%20ice%20cubes%2C%20vibrant%20yellow%20color%2C%20summer%20vibe&image_size=square_hd',
 '零卡路里清爽气泡饮，柠檬的清新与气泡的活泼，让每一口都充满活力。',
 '清爽解腻 · 活力满格', 15.00, 200, 189, 4.60, 'tired,anxious,daily', 1, 0, 0, @now, @now),

(300005, 100001, 200001, '蜜桃乌龙奶盖',
 'https://a0ai.marscode.cn/api/ide/v1/text_to_image?prompt=peach%20oolong%20tea%20with%20milky%20foam%20top%2C%20peach%20slices%2C%20pastel%20peach%20color&image_size=square_hd',
 '水蜜桃的清甜遇上乌龙的醇厚，顶部绵密奶盖带来丝滑口感。',
 '蜜桃清甜 · 乌龙醇厚', 24.00, 100, 267, 4.85, 'happy,lonely,daily', 1, 0, 0, @now, @now),

(300006, 100001, 200005, '治愈系蜂蜜柚子茶',
 'https://a0ai.marscode.cn/api/ide/v1/text_to_image?prompt=honey%20yuzu%20tea%20in%20a%20cozy%20mug%2C%20honey%20drips%2C%20warm%20golden%20tone%2C%20healing%20drink&image_size=square_hd',
 '精选蜂蜜与日本柚子慢熬，温暖身心的每一个瞬间。',
 '温润甜蜜 · 驱散阴霾', 26.00, 90, 134, 4.75, 'low,lonely,anxious', 1, 0, 0, @now, @now),

(300007, 100001, 200004, '抹茶千层蛋糕',
 'https://a0ai.marscode.cn/api/ide/v1/text_to_image?prompt=matcha%20mille%20crepe%20cake%2C%20layered%20green%20tea%20cake%20with%20powdered%20sugar%2C%20japanese%20dessert&image_size=square_hd',
 '24层薄如蝉翼的饼皮，配上宇治抹茶奶油，层次分明。',
 '层次分明 · 日式风情', 32.00, 60, 98, 4.90, 'happy,daily', 1, 0, 0, @now, @now),

(300008, 100001, 200003, '低糖芒果西米露',
 'https://a0ai.marscode.cn/api/ide/v1/text_to_image?prompt=low%20sugar%20mango%20sago%20pudding%20with%20fresh%20mango%20cubes%2C%20tropical%20colorful%20dessert&image_size=square_hd',
 '低糖版芒果西米露，满足嘴馋又不添负担。',
 '低糖香甜 · 轻盈无负担', 16.00, 180, 275, 4.65, 'tired,daily', 1, 0, 0, @now, @now);

-- ============================================================
-- 4. 商家账号 (密码 = MD5('明文密码' + 'miyu-admin-2026'))
--    admin  / admin123   -> 店主 (OWNER)
--    zhangsan / 123456   -> 店员 (STAFF)
-- ============================================================
INSERT INTO t_merchant_user (id, shop_id, username, password_hash, real_name, role, status, last_login_time, deleted, created_time, updated_time) VALUES
(400001, 100001, 'admin',    MD5(CONCAT('admin123',  'miyu-admin-2026')), '蜜语店主', 'OWNER',  1, @now, 0, @now, @now),
(400002, 100001, 'zhangsan', MD5(CONCAT('123456',    'miyu-admin-2026')), '张三',     'STAFF',  1, @now, 0, @now, @now);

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
(700001, 800001, 900001, 500001, 300001, 100001, 5, '加班一整天喝到这杯真的太治愈了！丝滑的焦糖配上浓郁奶茶，一下子把疲惫都带走了。', 'tired', 23, 1, '感谢您的喜欢，加班辛苦啦~下次来可以试试焦糖布丁奶茶升级版哦！', @now, 1, 1, 0, 0, @now, @now),
(700002, 800002, 900001, 500002, 300002, 100001, 5, '草莓奶油蛋糕太好吃了！奶油一点都不腻，草莓特别新鲜，推荐！', 'happy', 45, 0, '谢谢认可！我们每天都是新鲜草莓现做的~', @now, 0, 1, 0, 0, @now, @now),
(700003, 800003, 900002, 500003, 300003, 100001, 4, '焦糖布丁入口即化，就是稍微有点甜，下次试试少糖版本。', 'daily', 12, 1, '', NULL, 0, 1, 0, 0, @now, @now),
(700004, 800004, 900002, 500001, 300005, 100001, 5, '蜜桃乌龙奶盖真的绝了！奶盖太好吃了，一口下去心情都变好了~', 'happy', 67, 0, '蜜桃乌龙是我们今年的爆款，谢谢支持！', @now, 1, 1, 0, 0, @now, @now),
(700005, 800005, 900003, 500002, 300006, 100001, 5, '最近心情很低落，喝了蜂蜜柚子茶感觉暖了一点，谢谢蜜语甜鉴~', 'low', 89, 0, '抱抱~ 希望这杯茶能给你带去温暖。心情不好的时候随时来店里坐坐呀！', @now, 1, 1, 0, 0, @now, @now),
(700006, 800006, 900003, 500003, 300004, 100001, 4, '零卡柠檬气泡饮夏天喝真的太爽了，不胖还解腻。', 'daily', 18, 1, '', NULL, 0, 1, 0, 0, @now, @now),
(700007, 800007, 900004, 500001, 300007, 100001, 5, '抹茶千层的层次太绝了！24层饼皮+抹茶奶油，每一口都是享受。', 'happy', 34, 0, '抹茶千层是我们的招牌之一，谢谢喜欢~', @now, 0, 1, 0, 0, @now, @now);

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