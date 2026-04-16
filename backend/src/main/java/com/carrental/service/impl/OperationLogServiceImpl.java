package com.carrental.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carrental.entity.OperationLog;
import com.carrental.mapper.OperationLogMapper;
import com.carrental.service.OperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 操作日志服务实现类
 */
@Slf4j
@Service
public class OperationLogServiceImpl implements OperationLogService {

    @Autowired
    private OperationLogMapper logMapper;

    @Override
    public IPage<OperationLog> getLogList(Integer current, Integer size, String module, Long userId) {
        Page<OperationLog> page = new Page<>(current, size);
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(module)) {
            wrapper.like(OperationLog::getModule, module);
        }

        if (userId != null) {
            wrapper.eq(OperationLog::getUserId, userId);
        }

        wrapper.orderByDesc(OperationLog::getCreateTime);
        return logMapper.selectPage(page, wrapper);
    }

    @Override
    @Async
    public void saveLog(OperationLog operationLog) {
        try {
            logMapper.insert(operationLog);
        } catch (Exception e) {
            log.error("保存操作日志失败", e);
        }
    }

    @Override
    public boolean clearLogs() {
        // 删除所有日志
        int rows = logMapper.delete(null);
        log.info("清空操作日志，共删除{}条", rows);
        return true;
    }
}
