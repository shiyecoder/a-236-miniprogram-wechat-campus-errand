package com.campus.errand.mapper;

import com.campus.errand.entity.Task;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 跑腿任务Mapper接口
 */
@Mapper
public interface TaskMapper {
    List<Task> selectList(@Param("title") String title, @Param("taskType") String taskType,
                          @Param("status") Integer status, @Param("userId") Long userId,
                          @Param("accepterId") Long accepterId,
                          @Param("offset") int offset, @Param("limit") int limit);
    long countList(@Param("title") String title, @Param("taskType") String taskType,
                   @Param("status") Integer status, @Param("userId") Long userId,
                   @Param("accepterId") Long accepterId);
    Task selectById(@Param("id") Long id);
    int insert(Task task);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status,
                    @Param("accepterId") Long accepterId, @Param("acceptTime") java.util.Date acceptTime,
                    @Param("completeTime") java.util.Date completeTime);
}
