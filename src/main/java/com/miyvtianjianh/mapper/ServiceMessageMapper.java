package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.ServiceMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ServiceMessageMapper {

    int insert(ServiceMessage message);

    List<ServiceMessage> listByUser(@Param("userId") Long userId, @Param("shopId") Long shopId);

    List<ServiceMessage> listByShop(@Param("shopId") Long shopId);

    int countUnhandled(@Param("shopId") Long shopId);

    int markHandled(@Param("shopId") Long shopId);

    int markHandledByUser(@Param("userId") Long userId, @Param("shopId") Long shopId);

    List<java.util.Map<String, Object>> listConversations(@Param("shopId") Long shopId);

    List<ServiceMessage> listByUserInShop(@Param("userId") Long userId, @Param("shopId") Long shopId);

    int markHandledByUserInShop(@Param("userId") Long userId, @Param("shopId") Long shopId);
}