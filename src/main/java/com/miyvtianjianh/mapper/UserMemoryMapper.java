package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.UserMemory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface UserMemoryMapper {

    List<UserMemory> selectActiveByUser(@Param("userId") Long userId,
                                        @Param("minConfidence") BigDecimal minConfidence,
                                        @Param("limit") int limit);

    int upsert(UserMemory memory);

    int batchHit(@Param("ids") List<Long> ids);
}