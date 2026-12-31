package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.CommentAppend;
import com.miyvtianjianh.entity.CommentVectorRow;
import com.miyvtianjianh.entity.ProductComment;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CommentMapper {

    @Select("<script>SELECT c.*, u.nickname AS nickname, u.avatar AS avatar, p.name AS product_name, p.image AS product_image " +
            "FROM t_product_comment c " +
            "LEFT JOIN t_user u ON u.id = c.user_id " +
            "LEFT JOIN t_product p ON p.id = c.product_id " +
            "WHERE c.status = 1 AND c.deleted = 0 " +
            "<if test='emotionTag != null and emotionTag != \"\"'>AND c.emotion_tag = #{emotionTag}</if> " +
            "<if test='productId != null'>AND c.product_id = #{productId}</if> " +
            "ORDER BY c.is_top DESC, c.created_time DESC LIMIT #{offset}, #{pageSize}</script>")
    List<ProductComment> listPage(@Param("emotionTag") String emotionTag,
                                   @Param("productId") Long productId,
                                   @Param("offset") int offset,
                                   @Param("pageSize") int pageSize);

    @Select("<script>SELECT COUNT(*) FROM t_product_comment WHERE status = 1 AND deleted = 0 " +
            "<if test='emotionTag != null and emotionTag != \"\"'>AND emotion_tag = #{emotionTag}</if> " +
            "<if test='productId != null'>AND product_id = #{productId}</if></script>")
    long countPage(@Param("emotionTag") String emotionTag, @Param("productId") Long productId);

    @Select("SELECT star, COUNT(*) AS cnt FROM t_product_comment " +
            "WHERE product_id = #{productId} AND status = 1 AND deleted = 0 GROUP BY star")
    List<java.util.Map<String, Object>> countStarGroupByProduct(@Param("productId") Long productId);

    @Select("SELECT AVG(star) FROM t_product_comment " +
            "WHERE product_id = #{productId} AND status = 1 AND deleted = 0")
    java.math.BigDecimal avgStarByProduct(@Param("productId") Long productId);

    @Select("SELECT COUNT(*) FROM t_product_comment WHERE user_id = #{userId} AND deleted = 0")
    long countByUser(@Param("userId") Long userId);

    int insert(ProductComment comment);

    @Select("SELECT c.*, p.name AS product_name, p.image AS product_image FROM t_product_comment c " +
            "LEFT JOIN t_product p ON p.id = c.product_id " +
            "WHERE c.user_id = #{userId} AND c.deleted = 0 " +
            "ORDER BY c.created_time DESC LIMIT #{offset}, #{pageSize}")
    List<ProductComment> listMinePage(@Param("userId") Long userId,
                                      @Param("offset") int offset,
                                      @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM t_product_comment WHERE user_id = #{userId} AND deleted = 0")
    long countMine(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM t_product_comment WHERE order_item_id = #{orderItemId} AND deleted = 0")
    long countByOrderItem(@Param("orderItemId") Long orderItemId);

    @Select("<script>SELECT c.* FROM t_product_comment c " +
            "LEFT JOIN t_user u ON u.id = c.user_id " +
            "WHERE c.shop_id = #{shopId} AND c.deleted = 0 " +
            "<if test='status != null'>AND c.status = #{status}</if> " +
            "<if test='star != null'>AND c.star = #{star}</if> " +
            "<if test='keyword != null and keyword != \"\"'>AND (c.content LIKE CONCAT('%', #{keyword}, '%') OR u.nickname LIKE CONCAT('%', #{keyword}, '%'))</if> " +
            "ORDER BY c.is_top DESC, c.created_time DESC LIMIT #{offset}, #{pageSize}</script>")
    List<ProductComment> listByShop(@Param("shopId") Long shopId,
                                    @Param("status") Integer status,
                                    @Param("star") Integer star,
                                    @Param("keyword") String keyword,
                                    @Param("offset") int offset,
                                    @Param("pageSize") int pageSize);

    @Select("<script>SELECT COUNT(*) FROM t_product_comment c " +
            "LEFT JOIN t_user u ON u.id = c.user_id " +
            "WHERE c.shop_id = #{shopId} AND c.deleted = 0 " +
            "<if test='status != null'>AND c.status = #{status}</if> " +
            "<if test='star != null'>AND c.star = #{star}</if> " +
            "<if test='keyword != null and keyword != \"\"'>AND (c.content LIKE CONCAT('%', #{keyword}, '%') OR u.nickname LIKE CONCAT('%', #{keyword}, '%'))</if>" +
            "</script>")
    long countByShop(@Param("shopId") Long shopId,
                     @Param("status") Integer status,
                     @Param("star") Integer star,
                     @Param("keyword") String keyword);

    @Select("SELECT COUNT(*) FROM t_product_comment WHERE shop_id = #{shopId} AND status = 0 AND deleted = 0")
    long countPendingByShop(@Param("shopId") Long shopId);

    @Select("SELECT * FROM t_product_comment WHERE id = #{id} AND deleted = 0")
    ProductComment selectById(@Param("id") Long id);

    @Update("UPDATE t_product_comment SET status = #{status}, updated_time = NOW(3) WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("UPDATE t_product_comment SET merchant_reply = #{reply}, reply_time = NOW(3), updated_time = NOW(3) WHERE id = #{id}")
    int updateReply(@Param("id") Long id, @Param("reply") String reply);

    @Update("UPDATE t_product_comment SET is_top = #{isTop}, updated_time = NOW(3) WHERE id = #{id}")
    int updateTop(@Param("id") Long id, @Param("isTop") Integer isTop);

    @Update("UPDATE t_product_comment SET deleted = #{now}, version = version + 1, updated_time = NOW(3) WHERE id = #{id} AND deleted = 0")
    int softDelete(@Param("id") Long id, @Param("now") long now);

    int insertAppend(CommentAppend append);

    List<CommentAppend> listAppendsByCommentIds(@Param("commentIds") List<Long> commentIds);

    @Select("SELECT COUNT(*) FROM t_product_comment_append WHERE comment_id = #{commentId}")
    long countAppends(@Param("commentId") Long commentId);

    @Delete("DELETE FROM t_product_comment_append WHERE comment_id = #{commentId}")
    int deleteAppendsByCommentId(@Param("commentId") Long commentId);

    @Select("SELECT COUNT(*) FROM t_product_comment_like WHERE comment_id = #{commentId} AND user_id = #{userId}")
    long countLike(@Param("commentId") Long commentId, @Param("userId") Long userId);

    @Insert("INSERT INTO t_product_comment_like (id, comment_id, user_id, created_time) " +
            "VALUES (#{id}, #{commentId}, #{userId}, NOW(3))")
    int insertLike(@Param("id") Long id, @Param("commentId") Long commentId, @Param("userId") Long userId);

    @Delete("DELETE FROM t_product_comment_like WHERE comment_id = #{commentId} AND user_id = #{userId}")
    int deleteLike(@Param("commentId") Long commentId, @Param("userId") Long userId);

    @Update("UPDATE t_product_comment SET like_count = CASE WHEN like_count + #{delta} < 0 THEN 0 ELSE like_count + #{delta} END, " +
            "updated_time = NOW(3) WHERE id = #{id} AND deleted = 0")
    int addLikeCount(@Param("id") Long id, @Param("delta") int delta);

    @Select("<script>SELECT comment_id FROM t_product_comment_like WHERE user_id = #{userId} " +
            "AND comment_id IN <foreach collection='commentIds' item='cid' open='(' separator=',' close=')'>#{cid}</foreach></script>")
    List<Long> listLikedCommentIds(@Param("userId") Long userId, @Param("commentIds") List<Long> commentIds);

    @Select("<script>SELECT c.id, c.product_id, c.star, c.content, c.emotion_tag, c.like_count, c.embedding " +
            "FROM t_product_comment c " +
            "WHERE c.status = 1 AND c.deleted = 0 " +
            "<if test='productId != null'>AND c.product_id = #{productId}</if> " +
            "<if test='shopId != null'>AND c.shop_id = #{shopId}</if> " +
            "<if test='minStar != null'>AND c.star &gt;= #{minStar}</if> " +
            "<if test='maxStar != null'>AND c.star &lt;= #{maxStar}</if> " +
            "LIMIT #{limit}</script>")
    List<CommentVectorRow> listVectorCandidates(@Param("productId") Long productId,
                                                @Param("shopId") Long shopId,
                                                @Param("minStar") Integer minStar,
                                                @Param("maxStar") Integer maxStar,
                                                @Param("limit") int limit);

    @Update("UPDATE t_product_comment SET embedding = #{embedding}, embedding_model = #{model}, " +
            "embedding_time = NOW(3) WHERE id = #{id} AND deleted = 0")
    int updateEmbedding(@Param("id") Long id, @Param("embedding") byte[] embedding, @Param("model") String model);

    @Select("SELECT c.id, c.product_id, c.star, c.content, c.emotion_tag " +
            "FROM t_product_comment c " +
            "WHERE c.status = 1 AND c.deleted = 0 AND c.embedding_time IS NULL " +
            "AND CHAR_LENGTH(c.content) >= 6 " +
            "ORDER BY c.id ASC LIMIT #{limit}")
    List<CommentVectorRow> listPendingEmbedding(@Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM t_product_comment WHERE status = 1 AND deleted = 0 " +
            "AND embedding_time IS NULL AND CHAR_LENGTH(content) >= 6")
    long countPendingEmbedding();
}