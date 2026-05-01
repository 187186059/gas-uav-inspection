-- =====================================================
-- UAV-GIS-Inspection 数据库初始化脚本
-- 数据库：gas_sales (MySQL 8.0)
-- 日期：2026-04-21
-- =====================================================

-- 设置字符集
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- =====================================================
-- 1. 无人机设备表
-- =====================================================
DROP TABLE IF EXISTS `uav_device`;
CREATE TABLE `uav_device` (
  `device_id`          BIGINT       NOT NULL COMMENT '设备 ID',
  `device_name`        VARCHAR(100) NOT NULL COMMENT '设备名称',
  `device_sn`          VARCHAR(50)  NOT NULL COMMENT '设备序列号',
  `device_type`        VARCHAR(20)  NOT NULL COMMENT '设备类型 (fixed_wing/multi_rotor/unmanned_vehicle)',
  `manufacturer`       VARCHAR(100) DEFAULT NULL COMMENT '厂商',
  `model`              VARCHAR(100) DEFAULT NULL COMMENT '型号',
  `status`             CHAR(1)      DEFAULT '0' COMMENT '状态 (0 正常 1 停用)',
  `edge_box_type`      VARCHAR(50)  DEFAULT NULL COMMENT '边缘盒子类型 (Jetson Orin/Jetson Xavier/RK3588)',
  `edge_box_ip`        VARCHAR(50)  DEFAULT NULL COMMENT '边缘盒子 IP',
  `camera_type`        VARCHAR(50)  DEFAULT NULL COMMENT '相机类型 (visible/infrared/dual)',
  `gps_enabled`        CHAR(1)      DEFAULT '1' COMMENT 'GPS enabled (0 否 1 是)',
  `battery_capacity`   DECIMAL(8,2) DEFAULT NULL COMMENT '电池容量 (mAh)',
  `max_flight_time`    INT          DEFAULT NULL COMMENT '最大飞行时长 (分钟)',
  `purchase_date`      DATE         DEFAULT NULL COMMENT '购买日期',
  `warranty_date`      DATE         DEFAULT NULL COMMENT '保修截止日期',
  `remark`             VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_by`          VARCHAR(64)  DEFAULT '' COMMENT '创建者',
  `create_time`        DATETIME     DEFAULT NULL COMMENT '创建时间',
  `update_by`          VARCHAR(64)  DEFAULT '' COMMENT '更新者',
  `update_time`        DATETIME     DEFAULT NULL COMMENT '更新时间',
  `del_flag`           CHAR(1)      DEFAULT '0' COMMENT '删除标志',
  PRIMARY KEY (`device_id`),
  UNIQUE KEY `uk_device_sn` (`device_sn`),
  KEY `idx_device_type` (`device_type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='无人机设备表';

-- =====================================================
-- 2. 巡检任务表
-- =====================================================
DROP TABLE IF EXISTS `uav_inspection_task`;
CREATE TABLE `uav_inspection_task` (
  `task_id`            BIGINT       NOT NULL COMMENT '任务 ID',
  `task_name`          VARCHAR(200) NOT NULL COMMENT '任务名称',
  `task_type`          VARCHAR(20)  NOT NULL COMMENT '任务类型 (regular/temporary/emergency)',
  `task_status`        CHAR(1)      DEFAULT '0' COMMENT '状态 (0 待执行 1 执行中 2 已完成 3 已取消)',
  `device_id`          BIGINT       NOT NULL COMMENT '设备 ID',
  `area_code`          VARCHAR(20)  DEFAULT NULL COMMENT '区域编码',
  `area_name`          VARCHAR(200) DEFAULT NULL COMMENT '区域名称',
  `route_waypoints`    JSON         DEFAULT NULL COMMENT '航点坐标 (GeoJSON)',
  `flight_height`      DECIMAL(8,2) DEFAULT 100.00 COMMENT '飞行高度 (米)',
  `flight_speed`       DECIMAL(8,2) DEFAULT 5.00 COMMENT '飞行速度 (m/s)',
  `detection_config`   JSON         DEFAULT NULL COMMENT '检测配置 (YOLO 类别/置信度/Qwen 提示词)',
  `start_time`         DATETIME     DEFAULT NULL COMMENT '计划开始时间',
  `end_time`           DATETIME     DEFAULT NULL COMMENT '计划结束时间',
  `actual_start_time`  DATETIME     DEFAULT NULL COMMENT '实际开始时间',
  `actual_end_time`    DATETIME     DEFAULT NULL COMMENT '实际结束时间',
  `operator_id`        BIGINT       DEFAULT NULL COMMENT '操作员 ID',
  `priority`           INT          DEFAULT 1 COMMENT '优先级 (1 低 2 中 3 高)',
  `powerjob_id`        BIGINT       DEFAULT NULL COMMENT 'PowerJob 任务 ID',
  `remark`             VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_by`          VARCHAR(64)  DEFAULT '' COMMENT '创建者',
  `create_time`        DATETIME     DEFAULT NULL COMMENT '创建时间',
  `update_by`          VARCHAR(64)  DEFAULT '' COMMENT '更新者',
  `update_time`        DATETIME     DEFAULT NULL COMMENT '更新时间',
  `del_flag`           CHAR(1)      DEFAULT '0' COMMENT '删除标志',
  PRIMARY KEY (`task_id`),
  KEY `idx_device_id` (`device_id`),
  KEY `idx_task_status` (`task_status`),
  KEY `idx_start_time` (`start_time`),
  KEY `idx_task_type` (`task_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='巡检任务表';

-- =====================================================
-- 3. 检测目标表（含空间字段）
-- =====================================================
DROP TABLE IF EXISTS `uav_detection_target`;
CREATE TABLE `uav_detection_target` (
  `target_id`          BIGINT       NOT NULL COMMENT '目标 ID',
  `task_id`            BIGINT       NOT NULL COMMENT '任务 ID',
  `device_id`          BIGINT       NOT NULL COMMENT '设备 ID',
  `target_type`        VARCHAR(50)  NOT NULL COMMENT '目标类型 (pedestrian/people/truck/car/motor/...)',
  `target_class`       VARCHAR(50)  DEFAULT NULL COMMENT '目标分类 (工人/车辆/...)',
  `confidence`         DECIMAL(5,4) DEFAULT NULL COMMENT '置信度',
  `bbox`               JSON         DEFAULT NULL COMMENT '检测框 [x1,y1,x2,y2]',
  `image_url`          VARCHAR(500) DEFAULT NULL COMMENT '截图 URL',
  `video_url`          VARCHAR(500) DEFAULT NULL COMMENT '视频片段 URL',
  `qwen_confirm`       CHAR(1)      DEFAULT '0' COMMENT 'Qwen 确认 (0 未确认 1 确认 2 否定)',
  `qwen_result`        TEXT         DEFAULT NULL COMMENT 'Qwen 推理结果',
  `location`           POINT        NOT NULL COMMENT '位置坐标',
  `altitude`           DECIMAL(8,2) DEFAULT NULL COMMENT '海拔 (米)',
  `geo_json`           JSON         DEFAULT NULL COMMENT '完整 GeoJSON',
  `detection_time`     DATETIME     DEFAULT NULL COMMENT '检测时间',
  `is_alert`           CHAR(1)      DEFAULT '0' COMMENT '是否告警 (0 否 1 是)',
  `alert_level`        CHAR(1)      DEFAULT NULL COMMENT '告警级别 (1 一般 2 重要 3 紧急)',
  `alert_status`       CHAR(1)      DEFAULT '0' COMMENT '告警状态 (0 未处理 1 处理中 2 已处理)',
  `handler_id`         BIGINT       DEFAULT NULL COMMENT '处理人 ID',
  `handle_time`        DATETIME     DEFAULT NULL COMMENT '处理时间',
  `handle_result`      VARCHAR(500) DEFAULT NULL COMMENT '处理结果',
  `create_time`        DATETIME     DEFAULT NULL COMMENT '创建时间',
  `update_time`        DATETIME     DEFAULT NULL COMMENT '更新时间',
  `del_flag`           CHAR(1)      DEFAULT '0' COMMENT '删除标志',
  PRIMARY KEY (`target_id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_device_id` (`device_id`),
  KEY `idx_detection_time` (`detection_time`),
  KEY `idx_is_alert` (`is_alert`),
  KEY `idx_alert_status` (`alert_status`),
  SPATIAL KEY `idx_location` (`location`),
  CONSTRAINT `fk_target_task` FOREIGN KEY (`task_id`) REFERENCES `uav_inspection_task` (`task_id`),
  CONSTRAINT `fk_target_device` FOREIGN KEY (`device_id`) REFERENCES `uav_device` (`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检测目标表';

-- =====================================================
-- 4. 巡检报告表
-- =====================================================
DROP TABLE IF EXISTS `uav_inspection_report`;
CREATE TABLE `uav_inspection_report` (
  `report_id`          BIGINT       NOT NULL COMMENT '报告 ID',
  `task_id`            BIGINT       NOT NULL COMMENT '任务 ID',
  `report_name`        VARCHAR(200) NOT NULL COMMENT '报告名称',
  `report_type`        VARCHAR(20)  DEFAULT NULL COMMENT '报告类型 (daily/weekly/monthly/special)',
  `report_status`      CHAR(1)      DEFAULT '0' COMMENT '状态 (0 生成中 1 已完成 2 已发布)',
  `report_url`         VARCHAR(500) DEFAULT NULL COMMENT '报告文件 URL',
  `total_targets`      INT          DEFAULT 0 COMMENT '检测目标总数',
  `confirmed_targets`  INT          DEFAULT 0 COMMENT '确认目标数',
  `alert_count`        INT          DEFAULT 0 COMMENT '告警数量',
  `statistics`         JSON         DEFAULT NULL COMMENT '统计数据',
  `generate_time`      DATETIME     DEFAULT NULL COMMENT '生成时间',
  `publish_time`       DATETIME     DEFAULT NULL COMMENT '发布时间',
  `create_by`          VARCHAR(64)  DEFAULT '' COMMENT '创建者',
  `create_time`        DATETIME     DEFAULT NULL COMMENT '创建时间',
  `del_flag`           CHAR(1)      DEFAULT '0' COMMENT '删除标志',
  PRIMARY KEY (`report_id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_report_type` (`report_type`),
  KEY `idx_report_status` (`report_status`),
  CONSTRAINT `fk_report_task` FOREIGN KEY (`task_id`) REFERENCES `uav_inspection_task` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='巡检报告表';

-- =====================================================
-- 5. 字典表数据
-- =====================================================
-- 设备类型字典
INSERT INTO sys_dict_type VALUES (100, 'uav_device_type', '无人机设备类型', '0', NOW(), '', NULL, '')
ON DUPLICATE KEY UPDATE dict_name = VALUES(dict_name);

INSERT INTO sys_dict_data VALUES 
(1001, 1, '固定翼',    'fixed_wing',       100, 1, '0', '0', '0', NOW(), '', NULL, ''),
(1002, 1, '多旋翼',    'multi_rotor',      100, 2, '0', '0', '0', NOW(), '', NULL, ''),
(1003, 1, '无人车',    'unmanned_vehicle', 100, 3, '0', '0', '0', NOW(), '', NULL, '')
ON DUPLICATE KEY UPDATE dict_label = VALUES(dict_label);

-- 任务状态字典
INSERT INTO sys_dict_type VALUES (101, 'uav_task_status', '巡检任务状态', '0', NOW(), '', NULL, '')
ON DUPLICATE KEY UPDATE dict_name = VALUES(dict_name);

INSERT INTO sys_dict_data VALUES 
(1011, 1, '待执行',    '0', 101, 1, '0', '0', '0', NOW(), '', NULL, ''),
(1012, 1, '执行中',    '1', 101, 2, '0', '0', '0', NOW(), '', NULL, ''),
(1013, 1, '已完成',    '2', 101, 3, '0', '0', '0', NOW(), '', NULL, ''),
(1014, 1, '已取消',    '3', 101, 4, '0', '0', '0', NOW(), '', NULL, '')
ON DUPLICATE KEY UPDATE dict_label = VALUES(dict_label);

-- 告警级别字典
INSERT INTO sys_dict_type VALUES (102, 'uav_alert_level', '告警级别', '0', NOW(), '', NULL, '')
ON DUPLICATE KEY UPDATE dict_name = VALUES(dict_name);

INSERT INTO sys_dict_data VALUES 
(1021, 1, '一般',     '1', 102, 1, '0', '0', '0', NOW(), '', NULL, ''),
(1022, 1, '重要',     '2', 102, 2, '0', '0', '0', NOW(), '', NULL, ''),
(1023, 1, '紧急',     '3', 102, 3, '0', '0', '0', NOW(), '', NULL, '')
ON DUPLICATE KEY UPDATE dict_label = VALUES(dict_label);

-- =====================================================
-- 6. 测试数据
-- =====================================================
-- 测试设备
INSERT INTO uav_device VALUES 
(1, '测试无人机 001', 'UAV-TEST-001', 'multi_rotor', 'DJI', 'Matrice 300', '0', 'Jetson Orin', '192.168.1.100', 'dual', '1', 5000, 55, '2026-01-01', '2027-01-01', '测试设备', 'admin', NOW(), '', NULL, '0');

-- 测试任务
INSERT INTO uav_inspection_task VALUES 
(1, '测试巡检任务', 'regular', '0', 1, '370100', '济南市测试区域', 
 ST_AsGeoJSON(ST_Point(116.4074, 39.9042)), 100.00, 5.00, 
 '{"yolo_classes":["pedestrian","truck"],"confidence":0.5,"qwen_prompt":"头戴黄色安全头盔和身穿黄色安全背心的工人"}',
 NOW(), DATE_ADD(NOW(), INTERVAL 1 HOUR), NULL, NULL, 1, 1, NULL, '测试任务', 'admin', NOW(), '', NULL, '0');

SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================
-- 完成
-- =====================================================
SELECT 'UAV-GIS-Inspection 数据库初始化完成！' AS message;
