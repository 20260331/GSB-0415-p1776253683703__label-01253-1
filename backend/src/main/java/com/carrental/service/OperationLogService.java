package com.carrental.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.carrental.entity.OperationLog;

/**
 * 操作日志服务接口
 */
public interface OperationLogService {

    /**
     * 分页查询日志列表
     */
    IPage<OperationLog> getLogList(Integer current, Integer size, String module, Long userId);

    /**
     * 保存日志
     */
    void saveLog(OperationLog log);

    /**
     * 清空日志
     */
    boolean clearLogs();
}
