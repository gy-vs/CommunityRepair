package com.repair.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.repair.entity.OrderLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工单状态日志Mapper接口
 */
@Mapper
public interface OrderLogMapper extends BaseMapper<OrderLog> {
}
