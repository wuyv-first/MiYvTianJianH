package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.DrainageCode;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DrainageCodeMapper {

    int insert(DrainageCode code);
}