package com.repair.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.repair.entity.WorkOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工单Mapper接口
 */
@Mapper
public interface WorkOrderMapper extends BaseMapper<WorkOrder> {
}
