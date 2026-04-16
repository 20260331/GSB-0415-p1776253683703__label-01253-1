package com.carrental.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.carrental.common.PageResult;
import com.carrental.common.Result;
import com.carrental.entity.OperationLog;
import com.carrental.service.OperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * 操作日志控制器
 */
@Slf4j
@RestController
@RequestMapping(value = "/log", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
public class OperationLogController {

    @Autowired
    private OperationLogService logService;

    /**
     * 分页查询日志列表
     */
    @GetMapping("/list")
    public Result<PageResult<OperationLog>> getLogList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) Long userId) {
        IPage<OperationLog> page = logService.getLogList(current, size, module, userId);
        return Result.success(PageResult.of(page));
    }

    /**
     * 清空日志
     */
    @DeleteMapping("/clear")
    public Result<Void> clearLogs() {
        logService.clearLogs();
        return Result.success("日志已清空", null);
    }
}
