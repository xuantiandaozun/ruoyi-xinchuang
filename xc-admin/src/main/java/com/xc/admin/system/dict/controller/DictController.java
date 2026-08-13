package com.xc.admin.system.dict.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.dev33.satoken.annotation.SaCheckPermission;

import com.xc.admin.system.dict.domain.DictDataQuery;
import com.xc.admin.system.dict.domain.DictTypeQuery;
import com.xc.admin.system.dict.domain.SysDictData;
import com.xc.admin.system.dict.domain.SysDictType;
import com.xc.admin.system.dict.service.DictService;
import com.xc.admin.system.log.domain.OperLog;
import com.xc.framework.web.AjaxResult;

@RestController
@RequestMapping("/system/dict")
public class DictController {

    private final DictService dictService;

    public DictController(DictService dictService) {
        this.dictService = dictService;
    }

    @SaCheckPermission("system:dict:list")
    @GetMapping("/type/list")
    public AjaxResult typeList(DictTypeQuery query) {
        return AjaxResult.ok("查询成功", dictService.pageTypes(query));
    }

    @SaCheckPermission("system:dict:query")
    @GetMapping("/type/{dictId}")
    public AjaxResult getType(@PathVariable Long dictId) {
        return AjaxResult.ok("查询成功", dictService.getType(dictId));
    }

    @OperLog(title = "字典", businessType = 1)
    @SaCheckPermission("system:dict:add")
    @PostMapping("/type")
    public AjaxResult addType(@RequestBody SysDictType type) {
        dictService.addType(type);
        return AjaxResult.ok("已新增字典", null);
    }

    @OperLog(title = "字典", businessType = 2)
    @SaCheckPermission("system:dict:edit")
    @PutMapping("/type")
    public AjaxResult updateType(@RequestBody SysDictType type) {
        dictService.updateType(type);
        return AjaxResult.ok("已保存", null);
    }

    @OperLog(title = "字典", businessType = 3)
    @SaCheckPermission("system:dict:remove")
    @DeleteMapping("/type/{dictIds}")
    public AjaxResult removeTypes(@PathVariable Long[] dictIds) {
        dictService.removeTypes(dictIds);
        return AjaxResult.ok("已删除", null);
    }

    @SaCheckPermission("system:dict:list")
    @GetMapping("/data/list")
    public AjaxResult dataList(DictDataQuery query) {
        return AjaxResult.ok("查询成功", dictService.pageData(query));
    }

    @SaCheckPermission("system:dict:list")
    @GetMapping("/data/type/{dictType}")
    public AjaxResult listByType(@PathVariable String dictType) {
        return AjaxResult.ok("查询成功", dictService.listByType(dictType));
    }

    @SaCheckPermission("system:dict:query")
    @GetMapping("/data/{dictCode}")
    public AjaxResult getData(@PathVariable Long dictCode) {
        return AjaxResult.ok("查询成功", dictService.getData(dictCode));
    }

    @OperLog(title = "字典", businessType = 1)
    @SaCheckPermission("system:dict:add")
    @PostMapping("/data")
    public AjaxResult addData(@RequestBody SysDictData data) {
        dictService.addData(data);
        return AjaxResult.ok("已新增字典项", null);
    }

    @OperLog(title = "字典", businessType = 2)
    @SaCheckPermission("system:dict:edit")
    @PutMapping("/data")
    public AjaxResult updateData(@RequestBody SysDictData data) {
        dictService.updateData(data);
        return AjaxResult.ok("已保存", null);
    }

    @OperLog(title = "字典", businessType = 3)
    @SaCheckPermission("system:dict:remove")
    @DeleteMapping("/data/{dictCodes}")
    public AjaxResult removeData(@PathVariable Long[] dictCodes) {
        dictService.removeData(dictCodes);
        return AjaxResult.ok("已删除", null);
    }
}
