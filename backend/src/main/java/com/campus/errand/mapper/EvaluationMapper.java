package com.campus.errand.mapper;

import com.campus.errand.entity.Evaluation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface EvaluationMapper {
    List<Evaluation> selectList(@Param("content") String content, @Param("score") Integer score,
                                @Param("offset") int offset, @Param("limit") int limit);
    long countList(@Param("content") String content, @Param("score") Integer score);
    Evaluation selectById(@Param("id") Long id);
    Evaluation selectByOrderId(@Param("orderId") Long orderId);
    List<Evaluation> selectByUserId(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);
    long countByUserId(@Param("userId") Long userId);
    int insert(Evaluation evaluation);
}
