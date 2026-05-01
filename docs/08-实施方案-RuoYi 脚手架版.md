# 无人机GIS巡检系统 - 实施方案（基于 RuoYi-Vue-Plus 脚手架）

> **版本**：V2.0（基于 RuoYi-Vue-Plus 5.5.3 脚手架）  
> **更新**：2026-04-21  
> **作者**：宸小虾

---

## 一、项目定位

在现有 **RuoYi-Vue-Plus 5.5.3** 脚手架基础上，新增 `ruoyi-uav` 模块，实现无人机GIS巡检功能。

### 1.1 现有脚手架资源

| 资源 | 位置 | 说明 |
|------|------|------|
| **后端源码** | `/opt/gas-sales/projects/gas-sales-system/` | RuoYi-Vue-Plus 5.5.3 官方源码 |
| **数据库** | `gas_sales`（MySQL 8.0） | 已有 9 张 `gas_*` 业务表 |
| **中间件** | MySQL + Redis 容器 | 已运行 |
| **前端项目** | 需克隆 plus-ui | 官方前端：https://gitee.com/JavaLionLi/plus-ui |

### 1.2 技术栈对齐

| 层级 | 技术选型 | 版本 |
|------|---------|------|
| **后端框架** | RuoYi-Vue-Plus | 5.5.3 |
| **Spring Boot** | 3.5.x | - |
| **JDK** | 17/21 | - |
| **ORM** | MyBatis-Plus | 3.5.16 |
| **数据库** | MySQL 8.0 | 复用现有 |
| **缓存** | Redis 7 | 复用现有 |
| **前端框架** | Vue 3 + TypeScript | - |
| **UI 组件** | Element Plus | - |
| **构建工具** | Vite | - |
| **GIS 地图** | Leaflet / OpenLayers | 需集成 |
| **AI 服务** | Python FastAPI | 独立微服务 |

---

## 二、后端开发方案

### 2.1 模块结构

在 `/opt/gas-sales/projects/gas-sales-system/ruoyi-modules/` 下新增 `ruoyi-uav` 模块：

```
ruoyi-modules/
├── ruoyi-demo/          # 官方 demo（参考）
├── ruoyi-system/        # 系统模块
├── ruoyi-generator/     # 代码生成
├── ruoyi-job/           # 定时任务
├── ruoyi-workflow/      # 工作流
└── ruoyi-uav/           # 【新增】无人机巡检模块
    └── src/main/java/org/dromara/uav/
        ├── controller/
        │   ├── UavDeviceController.java
        │   ├── UavInspectionTaskController.java
        │   ├── UavDetectionTargetController.java
        │   ├── UavInspectionReportController.java
        │   └── UavGisController.java          # GIS 空间查询接口
        ├── domain/
        │   ├── UavDevice.java                 # Entity（extends TenantEntity）
        │   ├── UavInspectionTask.java
        │   ├── UavDetectionTarget.java
        │   ├── UavInspectionReport.java
        │   ├── bo/                            # 业务对象（extends BaseEntity）
        │   │   ├── UavDeviceBo.java
        │   │   ├── UavInspectionTaskBo.java
        │   │   └── ...
        │   └── vo/                            # 视图对象
        │       ├── UavDeviceVo.java
        │       ├── UavInspectionTaskVo.java
        │       └── ...
        ├── mapper/
        │   ├── UavDeviceMapper.java           # extends BaseMapperPlus
        │   ├── UavInspectionTaskMapper.java
        │   └── ...
        ├── service/
        │   ├── IUavDeviceService.java
        │   ├── IUavInspectionTaskService.java
        │   └── ...
        └── service/impl/
            ├── UavDeviceServiceImpl.java
            ├── UavInspectionTaskServiceImpl.java
            └── ...
```

### 2.2 代码规范（严格遵循脚手架）

| 规范项 | 要求 | 示例 |
|--------|------|------|
| **包名** | `org.dromara.uav` | 不是 `com.ruoyi` |
| **Entity** | `extends TenantEntity` + `@Data` + `@TableName` | Lombok 自动生成 getter/setter |
| **Bo** | `extends BaseEntity` + `@AutoMapper` + 校验注解 | 用于新增/修改 |
| **Vo** | `implements Serializable` + `@AutoMapper` | 用于返回前端 |
| **Mapper** | `extends BaseMapperPlus<Entity, Vo>` | 无需 XML |
| **Service** | `@RequiredArgsConstructor` + `final` Mapper | 构造器注入 |
| **Controller** | `@SaCheckPermission` + `extends BaseController` | 权限注解用 SaToken |
| **分页** | `PageQuery` + `TableDataInfo` | 框架统一分页 |
| **返回值** | `R<T>` | 不是 `AjaxResult` |
| **逻辑删除** | `@TableLogic` | 自动处理 del_flag |
| **数据权限** | `@DataPermission` | 自动过滤数据范围 |

### 2.3 示例代码模板

#### Entity（UavDevice.java）

```java
package org.dromara.uav.domain;

import com.baomidou.mybatisplus.annotation.*;
import org.dromara.common.tenant.core.TenantEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 无人机设备对象 uav_device
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("uav_device")
public class UavDevice extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 设备 ID */
    @TableId(value = "device_id")
    private Long deviceId;

    /** 设备名称 */
    private String deviceName;

    /** 设备序列号 */
    private String deviceSn;

    /** 设备类型 */
    private String deviceType;

    /** 状态 (0 正常 1 停用) */
    private String status;

    // ... 其他业务字段

    /** 删除标志（0 存在 1 删除） */
    @TableLogic
    private Long delFlag;

}
```

#### Bo（UavDeviceBo.java）

```java
package org.dromara.uav.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.uav.domain.UavDevice;

/**
 * 无人机设备业务对象 uav_device
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = UavDevice.class, reverseConvertGenerate = false)
public class UavDeviceBo extends BaseEntity {

    /** 设备 ID */
    @NotNull(message = "设备 ID 不能为空", groups = {EditGroup.class})
    private Long deviceId;

    /** 设备名称 */
    @NotBlank(message = "设备名称不能为空")
    private String deviceName;

    /** 设备序列号 */
    @NotBlank(message = "设备序列号不能为空")
    private String deviceSn;

    // ... 其他业务字段

}
```

#### Vo（UavDeviceVo.java）

```java
package org.dromara.uav.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.uav.domain.UavDevice;

import java.io.Serial;
import java.io.Serializable;

/**
 * 无人机设备视图对象 uav_device
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = UavDevice.class)
public class UavDeviceVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 设备 ID */
    @ExcelProperty(value = "设备 ID")
    private Long deviceId;

    /** 设备名称 */
    @ExcelProperty(value = "设备名称")
    private String deviceName;

    /** 设备序列号 */
    @ExcelProperty(value = "设备序列号")
    private String deviceSn;

    // ... 其他业务字段

}
```

#### Mapper（UavDeviceMapper.java）

```java
package org.dromara.uav.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.dromara.common.mybatis.annotation.DataColumn;
import org.dromara.common.mybatis.annotation.DataPermission;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.uav.domain.UavDevice;
import org.dromara.uav.domain.vo.UavDeviceVo;

import java.util.List;

/**
 * 无人机设备 Mapper 接口
 */
public interface UavDeviceMapper extends BaseMapperPlus<UavDevice, UavDeviceVo> {

    /**
     * 分页查询设备列表
     */
    @DataPermission({
        @DataColumn(key = "deptName", value = "dept_id"),
        @DataColumn(key = "userName", value = "create_by")
    })
    default Page<UavDeviceVo> selectPageDeviceList(Page<UavDevice> page, Wrapper<UavDevice> queryWrapper) {
        return this.selectVoPage(page, queryWrapper);
    }

    /**
     * 查询设备列表
     */
    @DataPermission
    default List<UavDeviceVo> selectDeviceList(Wrapper<UavDevice> queryWrapper) {
        return this.selectVoList(queryWrapper);
    }

}
```

#### Controller（UavDeviceController.java）

```java
package org.dromara.uav.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.core.validate.QueryGroup;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.web.core.BaseController;
import org.dromara.uav.domain.UavDevice;
import org.dromara.uav.domain.bo.UavDeviceBo;
import org.dromara.uav.domain.vo.UavDeviceVo;
import org.dromara.uav.service.IUavDeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 无人机设备 Controller
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/uav/device")
public class UavDeviceController extends BaseController {

    private final IUavDeviceService uavDeviceService;

    /**
     * 查询设备列表
     */
    @SaCheckPermission("uav:device:list")
    @GetMapping("/list")
    public TableDataInfo<UavDeviceVo> list(@Validated(QueryGroup.class) UavDeviceBo bo, PageQuery pageQuery) {
        return uavDeviceService.queryPageList(bo, pageQuery);
    }

    /**
     * 获取设备详细信息
     */
    @SaCheckPermission("uav:device:query")
    @GetMapping("/{deviceId}")
    public R<UavDeviceVo> getInfo(@PathVariable Long deviceId) {
        return R.ok(uavDeviceService.queryById(deviceId));
    }

    /**
     * 新增设备
     */
    @SaCheckPermission("uav:device:add")
    @Log(title = "无人机设备", businessType = BusinessType.INSERT)
    @PostMapping()
    public R<Void> add(@RequestBody UavDeviceBo bo) {
        return toAjax(uavDeviceService.insertByBo(bo));
    }

    /**
     * 修改设备
     */
    @SaCheckPermission("uav:device:edit")
    @Log(title = "无人机设备", businessType = BusinessType.UPDATE)
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody UavDeviceBo bo) {
        return toAjax(uavDeviceService.updateByBo(bo));
    }

    /**
     * 删除设备
     */
    @SaCheckPermission("uav:device:remove")
    @Log(title = "无人机设备", businessType = BusinessType.DELETE)
    @DeleteMapping("/{deviceIds}")
    public R<Void> remove(@PathVariable Long[] deviceIds) {
        return toAjax(uavDeviceService.deleteWithValidByIds(java.util.Arrays.asList(deviceIds), true));
    }

}
```

### 2.4 依赖配置（pom.xml）

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <parent>
        <groupId>org.dromara</groupId>
        <artifactId>ruoyi-modules</artifactId>
        <version>${revision}</version>
    </parent>
    <modelVersion>4.0.0</modelVersion>

    <artifactId>ruoyi-uav</artifactId>

    <description>
        无人机巡检模块
    </description>

    <dependencies>
        <!-- 通用工具 -->
        <dependency>
            <groupId>org.dromara</groupId>
            <artifactId>ruoyi-common-core</artifactId>
        </dependency>

        <dependency>
            <groupId>org.dromara</groupId>
            <artifactId>ruoyi-common-doc</artifactId>
        </dependency>

        <dependency>
            <groupId>org.dromara</groupId>
            <artifactId>ruoyi-common-redis</artifactId>
        </dependency>

        <dependency>
            <groupId>org.dromara</groupId>
            <artifactId>ruoyi-common-mybatis</artifactId>
        </dependency>

        <dependency>
            <groupId>org.dromara</groupId>
            <artifactId>ruoyi-common-log</artifactId>
        </dependency>

        <dependency>
            <groupId>org.dromara</groupId>
            <artifactId>ruoyi-common-excel</artifactId>
        </dependency>

        <dependency>
            <groupId>org.dromara</groupId>
            <artifactId>ruoyi-common-security</artifactId>
        </dependency>

        <dependency>
            <groupId>org.dromara</groupId>
            <artifactId>ruoyi-common-web</artifactId>
        </dependency>

        <dependency>
            <groupId>org.dromara</groupId>
            <artifactId>ruoyi-common-translation</artifactId>
        </dependency>

        <dependency>
            <groupId>org.dromara</groupId>
            <artifactId>ruoyi-common-tenant</artifactId>
        </dependency>

    </dependencies>

</project>
```

### 2.5 集成到主应用

修改 `ruoyi-admin/pom.xml`，添加 `ruoyi-uav` 依赖：

```xml
<!-- 无人机巡检模块 -->
<dependency>
    <groupId>org.dromara</groupId>
    <artifactId>ruoyi-uav</artifactId>
</dependency>
```

---

## 三、前端开发方案

### 3.1 前端项目来源

**官方 plus-ui**：https://gitee.com/JavaLionLi/plus-ui

```bash
# 克隆前端项目
git clone https://gitee.com/JavaLionLi/plus-ui.git /opt/gas-sales/projects/plus-ui

# 或使用国内镜像
git clone https://gitee.com/JavaLionLi/plus-ui.git
```

### 3.2 前端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.x |  Composition API |
| TypeScript | 5.x | 类型安全 |
| Element Plus | 2.x | UI 组件库 |
| Vite | 5.x | 构建工具 |
| Pinia | 2.x | 状态管理 |
| Vue Router | 4.x | 路由 |
| Axios | 1.x | HTTP 请求 |
| **Leaflet** | 1.9.x | GIS 地图（需集成） |
| **ECharts** | 5.x | 图表（需集成） |

### 3.3 前端目录结构

在 plus-ui 的 `src/views/` 下新增 `uav/` 目录：

```
src/views/
├── system/              # 系统管理页面
├── demo/                # 示例页面
└── uav/                 # 【新增】无人机巡检
    ├── device/
    │   ├── index.vue    # 设备列表
    │   └── form.vue     # 设备表单
    ├── task/
    │   ├── index.vue    # 任务列表
    │   ├── form.vue     # 任务表单
    │   └── map.vue      # 航线地图
    ├── detection/
    │   ├── index.vue    # 检测记录列表
    │   └── detail.vue   # 检测详情
    ├── report/
    │   ├── index.vue    # 巡检报告列表
    │   └── detail.vue   # 报告详情
    └── gis/
        └── map.vue      # GIS 地图总览
```

### 3.4 前端 API 封装

在 `src/api/` 下新增 `uav/` 目录：

```
src/api/
├── system/
├── demo/
└── uav/                 # 【新增】
    ├── device.ts        # 设备 API
    ├── task.ts          # 任务 API
    ├── detection.ts     # 检测 API
    ├── report.ts        # 报告 API
    └── gis.ts           # GIS API
```

**示例：device.ts**

```typescript
import request from '@/utils/request'

// 查询设备列表
export function listDevice(query: any) {
  return request({
    url: '/uav/device/list',
    method: 'get',
    params: query
  })
}

// 查询设备详细
export function getDevice(deviceId: number) {
  return request({
    url: '/uav/device/' + deviceId,
    method: 'get'
  })
}

// 新增设备
export function addDevice(data: any) {
  return request({
    url: '/uav/device',
    method: 'post',
    data: data
  })
}

// 修改设备
export function updateDevice(data: any) {
  return request({
    url: '/uav/device',
    method: 'put',
    data: data
  })
}

// 删除设备
export function delDevice(deviceIds: string) {
  return request({
    url: '/uav/device/' + deviceIds,
    method: 'delete'
  })
}
```

### 3.5 前端页面示例（设备列表）

```vue
<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch">
      <el-form-item label="设备名称" prop="deviceName">
        <el-input v-model="queryParams.deviceName" placeholder="请输入设备名称" clearable />
      </el-form-item>
      <el-form-item label="设备类型" prop="deviceType">
        <el-select v-model="queryParams.deviceType" placeholder="请选择设备类型" clearable>
          <el-option label="多旋翼" value="multirotor" />
          <el-option label="固定翼" value="fixedwing" />
          <el-option label="直升机" value="helicopter" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
          <el-option label="正常" value="0" />
          <el-option label="停用" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">
          <Icon icon="ep:search" /> 搜索
        </el-button>
        <el-button @click="resetQuery">
          <Icon icon="ep:refresh" /> 重置
        </el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain @click="handleAdd">
          <Icon icon="ep:plus" /> 新增
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain :disabled="multiple" @click="handleDelete">
          <Icon icon="ep:delete" /> 删除
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain @click="handleExport">
          <Icon icon="ep:download" /> 导出
        </el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="deviceList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="设备 ID" align="center" prop="deviceId" />
      <el-table-column label="设备名称" align="center" prop="deviceName" />
      <el-table-column label="设备序列号" align="center" prop="deviceSn" />
      <el-table-column label="设备类型" align="center" prop="deviceType" />
      <el-table-column label="状态" align="center" prop="status" />
      <el-table-column label="操作" align="center" width="200" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button type="primary" link @click="handleUpdate(scope.row)">
            <Icon icon="ep:edit" /> 修改
          </el-button>
          <el-button type="danger" link @click="handleDelete(scope.row)">
            <Icon icon="ep:delete" /> 删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 新增/修改对话框 -->
    <el-dialog :title="title" v-model="open" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="form.deviceName" placeholder="请输入设备名称" />
        </el-form-item>
        <el-form-item label="序列号" prop="deviceSn">
          <el-input v-model="form.deviceSn" placeholder="请输入序列号" />
        </el-form-item>
        <!-- 其他字段 -->
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Device">
import { listDevice, getDevice, addDevice, updateDevice, delDevice } from "@/api/uav/device"

const { proxy } = getCurrentInstance()

const deviceList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const multiple = ref(true)
const total = ref(0)
const title = ref("")

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    deviceName: undefined,
    deviceType: undefined,
    status: undefined
  },
  rules: {
    deviceName: [{ required: true, message: "设备名称不能为空", trigger: "blur" }],
    deviceSn: [{ required: true, message: "设备序列号不能为空", trigger: "blur" }]
  }
})

const { queryParams, form, rules } = toRefs(data)

/** 查询列表 */
function getList() {
  loading.value = true
  listDevice(queryParams.value).then(response => {
    deviceList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

/** 取消按钮 */
function cancel() {
  open.value = false
  reset()
}

/** 表单重置 */
function reset() {
  form.value = {
    deviceId: undefined,
    deviceName: undefined,
    deviceSn: undefined,
    deviceType: undefined,
    status: "0"
  }
  proxy.resetForm("formRef")
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef")
  handleQuery()
}

/** 多选框选中数据 */
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.deviceId)
  multiple.value = !selection.length
}

/** 新增按钮操作 */
function handleAdd() {
  reset()
  open.value = true
  title.value = "添加设备"
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  const deviceId = row.deviceId || ids.value[0]
  getDevice(deviceId).then(response => {
    form.value = response.data
    open.value = true
    title.value = "修改设备"
  })
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["formRef"].validate(valid => {
    if (valid) {
      if (form.value.deviceId != undefined) {
        updateDevice(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功")
          open.value = false
          getList()
        })
      } else {
        addDevice(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功")
          open.value = false
          getList()
        })
      }
    }
  })
}

/** 删除按钮操作 */
function handleDelete(row) {
  const deviceIds = row.deviceId || ids.value
  proxy.$modal.confirm('是否确认删除设备编号为"' + deviceIds + '"的数据项？').then(function() {
    return delDevice(deviceIds)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download("uav/device/export", {
    ...queryParams.value
  }, `device_${new Date().getTime()}.xlsx`)
}

getList()
</script>
```

### 3.6 GIS 地图集成

**安装 Leaflet**：

```bash
cd /opt/gas-sales/projects/plus-ui
npm install leaflet @types/leaflet
```

**GIS 地图页面示例（map.vue）**：

```vue
<template>
  <div class="gis-map-container">
    <div ref="mapContainer" class="map"></div>
    <div class="map-controls">
      <el-button type="primary" @click="loadDevices">显示设备</el-button>
      <el-button type="success" @click="loadTasks">显示任务</el-button>
      <el-button type="warning" @click="loadDetections">显示检测目标</el-button>
    </div>
  </div>
</template>

<script setup name="GisMap">
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { listDevice } from "@/api/uav/device"
import { listTask } from "@/api/uav/task"
import { listDetection } from "@/api/uav/detection"

const mapContainer = ref(null)
let map = null
const deviceMarkers = ref([])
const taskLines = ref([])
const detectionMarkers = ref([])

// 初始化地图
onMounted(() => {
  map = L.map(mapContainer.value).setView([39.9042, 116.4074], 10) // 北京
  
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '© OpenStreetMap contributors'
  }).addTo(map)
})

// 加载设备位置
async function loadDevices() {
  const response = await listDevice({ status: '0' })
  response.rows.forEach(device => {
    if (device.latitude && device.longitude) {
      const marker = L.marker([device.latitude, device.longitude])
        .addTo(map)
        .bindPopup(`<b>${device.deviceName}</b><br/>状态：${device.status}`)
      deviceMarkers.value.push(marker)
    }
  })
}

// 加载任务航线
async function loadTasks() {
  const response = await listTask({})
  response.rows.forEach(task => {
    if (task.routeWaypoints) {
      const waypoints = JSON.parse(task.routeWaypoints)
      const latlngs = waypoints.map(wp => [wp.lat, wp.lng])
      const polyline = L.polyline(latlngs, { color: 'blue' }).addTo(map)
      taskLines.value.push(polyline)
    }
  })
}

// 清理图层
function clearLayers() {
  deviceMarkers.value.forEach(m => map.removeLayer(m))
  taskLines.value.forEach(l => map.removeLayer(l))
  detectionMarkers.value.forEach(m => map.removeLayer(m))
  deviceMarkers.value = []
  taskLines.value = []
  detectionMarkers.value = []
}

onUnmounted(() => {
  if (map) {
    map.remove()
  }
})
</script>

<style scoped>
.gis-map-container {
  position: relative;
  height: calc(100vh - 120px);
}

.map {
  height: 100%;
  width: 100%;
}

.map-controls {
  position: absolute;
  top: 10px;
  right: 10px;
  z-index: 1000;
  background: white;
  padding: 10px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.2);
}
</style>
```

---

## 四、AI 服务集成方案

### 4.1 架构

AI 服务保持独立 Python FastAPI 微服务，通过 HTTP 与 RuoYi 后端通信：

```
┌─────────────┐      HTTP      ┌──────────────┐
│ RuoYi-Admin │ ◄──────────►  │ UAV-AI-Service│
│   (Java)    │                │   (Python)    │
└─────────────┘                └──────────────┘
                                      │
                                      ▼
                               ┌──────────────┐
                               │  YOLO +      │
                               │  QwenVL API  │
                               └──────────────┘
```

### 4.2 AI 服务接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/v1/detect/yolo` | POST | YOLO 粗检测 |
| `/api/v1/detect/qwen` | POST | QwenVL 精确认 |
| `/api/v1/queue/pending` | POST | 加入待检测队列 |
| `/api/v1/queue/result` | GET | 获取检测结果 |
| `/api/v1/models` | GET | 获取模型列表 |

### 4.3 RuoYi 调用 AI 服务

在 `ruoyi-uav` 模块中添加 HTTP 客户端：

```java
package org.dromara.uav.client;

import org.dromara.common.core.utils.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * AI 服务客户端
 */
@Component
public class AiServiceClient {

    @Value("${uav.ai.service.url:http://localhost:8000}")
    private String aiServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 调用 YOLO 检测
     */
    public Map<String, Object> detectYolo(String imageUrl) {
        String url = aiServiceUrl + "/api/v1/detect/yolo";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        Map<String, String> body = Map.of("image_url", imageUrl);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);
        
        return restTemplate.postForObject(url, request, Map.class);
    }

    /**
     * 调用 QwenVL确认
     */
    public Map<String, Object> confirmQwen(String imageUrl, String targetType) {
        String url = aiServiceUrl + "/api/v1/detect/qwen";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        Map<String, String> body = Map.of(
            "image_url", imageUrl,
            "target_type", targetType
        );
        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);
        
        return restTemplate.postForObject(url, request, Map.class);
    }

}
```

### 4.4 配置文件（application.yml）

在 `ruoyi-admin/src/main/resources/application.yml` 中添加：

```yaml
# UAV AI 服务配置
uav:
  ai:
    service:
      url: http://localhost:8000
  yolo:
    model: yolov8m.pt
    confidence: 0.5
    iou: 0.45
  qwen:
    model: qwen-vl-max
    api-key: ${DASHSCOPE_API_KEY}
    timeout: 60
```

---

## 五、数据库设计

### 5.1 核心表（4 张）

| 表名 | 说明 | 关键字段 |
|------|------|---------|
| `uav_device` | 无人机设备 | device_id, device_name, device_sn, device_type, status, location(POINT) |
| `uav_inspection_task` | 巡检任务 | task_id, task_name, task_type, task_status, device_id, route_waypoints(JSON) |
| `uav_detection_target` | 检测目标 | target_id, task_id, target_type, confidence, bbox, location(POINT), qwen_confirm |
| `uav_inspection_report` | 巡检报告 | report_id, task_id, report_type, total_targets, alert_count, statistics(JSON) |

### 5.2 公共字段（所有表）

所有表继承 RuoYi 标准公共字段：

```sql
-- 租户相关
tenant_id       VARCHAR(20)  DEFAULT '000000'  COMMENT '租户 ID'
create_dept     BIGINT       DEFAULT NULL      COMMENT '创建部门'

-- 审计字段
create_by       BIGINT       DEFAULT NULL      COMMENT '创建者'
create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
update_by       BIGINT       DEFAULT NULL      COMMENT '更新者'
update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'

-- 逻辑删除
del_flag        TINYINT      DEFAULT 0         COMMENT '删除标志（0 存在 1 删除）'
```

### 5.3 空间索引

```sql
-- 设备位置空间索引
ALTER TABLE uav_device ADD SPATIAL INDEX idx_location (location);

-- 检测目标位置空间索引
ALTER TABLE uav_detection_target ADD SPATIAL INDEX idx_location (location);
```

### 5.4 SQL 建表脚本

见 `/root/projects/uav-gis-inspection/sql/uav_schema.sql`（已根据 RuoYi 规范更新公共字段）

---

## 六、开发计划

### 6.1 阶段划分

| 阶段 | 周期 | 目标 |
|------|------|------|
| **阶段 1：后端基础** | 3 天 | 完成 ruoyi-uav 模块框架 + 4 张表 CRUD |
| **阶段 2：AI 服务** | 5 天 | YOLO+QwenVL 集成 + 队列管理 |
| **阶段 3：前端基础** | 5 天 | plus-ui 克隆 + 设备/任务页面 |
| **阶段 4：GIS 集成** | 5 天 | Leaflet 地图 + 航线展示 + 目标标注 |
| **阶段 5：联调测试** | 5 天 | 前后端联调 + AI 服务对接 + 性能优化 |
| **阶段 6：部署上线** | 2 天 | Docker 编排 + 生产环境部署 |

### 6.2 里程碑

| 里程碑 | 时间 | 交付物 |
|--------|------|--------|
| MVP 完成 | 第 23 天 | 设备管理 + 任务管理 + 基础检测 |
| V1.0 完成 | 第 40 天 | GIS 地图 + AI 检测 + 报告生成 |
| V2.0 完成 | 第 60 天 | 实时追踪 + 多机协同 + 高级分析 |

---

## 七、部署方案

### 7.1 Docker Compose

在 `/opt/gas-sales/projects/gas-sales-system/` 下创建 `docker-compose.yml`：

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: gas-mysql
    environment:
      MYSQL_ROOT_PASSWORD: GasSales@2026
      MYSQL_DATABASE: gas_sales
    volumes:
      - ./data/mysql:/var/lib/mysql
    ports:
      - "3306:3306"
    networks:
      - uav-network

  redis:
    image: redis:7-alpine
    container_name: gas-redis
    ports:
      - "6379:6379"
    networks:
      - uav-network

  ruoyi-admin:
    build:
      context: .
      dockerfile: ruoyi-admin/Dockerfile
    container_name: ruoyi-admin
    ports:
      - "8080:8080"
    depends_on:
      - mysql
      - redis
    environment:
      - DB_HOST=mysql
      - REDIS_HOST=redis
    networks:
      - uav-network

  uav-ai:
    build:
      context: ./ruoyi-modules/ruoyi-uav/uav-ai-service
      dockerfile: Dockerfile
    container_name: uav-ai
    ports:
      - "8000:8000"
    depends_on:
      - redis
    networks:
      - uav-network
    deploy:
      resources:
        reservations:
          devices:
            - driver: nvidia
              count: 1
              capabilities: [gpu]

  nginx:
    image: nginx:alpine
    container_name: uav-nginx
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf
      - ./plus-ui/dist:/usr/share/nginx/html
    depends_on:
      - ruoyi-admin
    networks:
      - uav-network

networks:
  uav-network:
    driver: bridge
```

### 7.2 Nginx 配置

```nginx
events {
    worker_connections 1024;
}

http {
    upstream ruoyi-backend {
        server ruoyi-admin:8080;
    }

    upstream uav-ai {
        server uav-ai:8000;
    }

    server {
        listen 80;
        server_name localhost;

        # 前端静态文件
        location / {
            root /usr/share/nginx/html;
            try_files $uri $uri/ /index.html;
        }

        # 后端 API
        location /prod-api/ {
            proxy_pass http://ruoyi-backend/;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
        }

        # AI 服务 API
        location /api/v1/ {
            proxy_pass http://uav-ai/api/v1/;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
        }
    }
}
```

---

## 八、权限配置

### 8.1 菜单权限

在 RuoYi 系统管理中添加菜单：

| 菜单名称 | 权限标识 | 类型 | 路由 |
|---------|---------|------|------|
| 无人机管理 | `uav` | 目录 | `/uav` |
| 设备管理 | `uav:device` | 菜单 | `/uav/device` |
| 任务管理 | `uav:task` | 菜单 | `/uav/task` |
| 检测记录 | `uav:detection` | 菜单 | `/uav/detection` |
| 巡检报告 | `uav:report` | 菜单 | `/uav/report` |
| GIS 地图 | `uav:gis` | 菜单 | `/uav/gis` |

### 8.2 按钮权限

| 按钮 | 权限标识 |
|------|---------|
| 设备查询 | `uav:device:list` |
| 设备新增 | `uav:device:add` |
| 设备修改 | `uav:device:edit` |
| 设备删除 | `uav:device:remove` |
| 设备导出 | `uav:device:export` |
| 任务查询 | `uav:task:list` |
| 任务新增 | `uav:task:add` |
| 任务修改 | `uav:task:edit` |
| 任务删除 | `uav:task:remove` |
| 任务启动 | `uav:task:start` |
| 任务暂停 | `uav:task:pause` |
| 任务取消 | `uav:task:cancel` |

---

## 九、风险与应对

| 风险 | 影响 | 应对措施 |
|------|------|---------|
| RuoYi 版本升级 | 代码不兼容 | 锁定 5.5.3 版本，不随意升级 |
| AI 服务 GPU 依赖 | 部署复杂 | 准备 CPU 降级方案（仅 YOLO） |
| GIS 地图加载慢 | 用户体验差 | 使用瓦片地图 + 懒加载 |
| 多租户数据隔离 | 数据泄露 | 严格测试 @DataPermission |
| 前端 TypeScript 学习成本 | 开发进度慢 | 提供 JS 版本备选方案 |

---

## 十、总结

本方案基于 **RuoYi-Vue-Plus 5.5.3** 官方脚手架，前后端完全遵循框架规范：

- **后端**：在 `ruoyi-modules` 下新增 `ruoyi-uav` 模块，包名 `org.dromara.uav`
- **前端**：克隆官方 plus-ui，在 `src/views/uav/` 下开发页面
- **AI 服务**：独立 Python FastAPI 微服务，通过 HTTP 与 RuoYi 通信
- **数据库**：复用现有 MySQL 8.0 + Redis 7，4 张核心表继承 RuoYi 公共字段

**优势**：
1. 完全融入现有脚手架，便于维护和升级
2. 享受框架提供的权限、日志、多租户、代码生成等能力
3. 前端使用官方 plus-ui，UI 风格统一
4. 后端遵循 RuoYi 规范，降低学习成本

**下一步**：
1. 克隆 plus-ui 前端项目
2. 创建 ruoyi-uav 模块框架
3. 执行 SQL 建表脚本
4. 按模块分配开发任务

---

**文档版本**：V2.0  
**最后更新**：2026-04-21  
**维护人**：宸小虾
