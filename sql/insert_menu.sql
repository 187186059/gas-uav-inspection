-- 插入无人机巡检模块菜单数据
-- 一级目录：无人机管理
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_time)
VALUES (4202, '无人机管理', 0, 6, 'uav', '', 1, 0, 'M', '0', '0', '', 'component', NOW());

-- 二级菜单：设备管理
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_time)
VALUES (4203, '设备管理', 4202, 1, 'device', 'uav/device/index', 1, 0, 'C', '0', '0', 'uav:device:list', 'form', NOW());

-- 设备管理按钮
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4204, '设备查询', 4203, 1, 1, 0, 'F', '0', '0', 'uav:device:query', NOW());
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4205, '设备新增', 4203, 2, 1, 0, 'F', '0', '0', 'uav:device:add', NOW());
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4206, '设备修改', 4203, 3, 1, 0, 'F', '0', '0', 'uav:device:edit', NOW());
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4207, '设备删除', 4203, 4, 1, 0, 'F', '0', '0', 'uav:device:remove', NOW());
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4208, '设备导出', 4203, 5, 1, 0, 'F', '0', '0', 'uav:device:export', NOW());

-- 二级菜单：任务管理
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_time)
VALUES (4209, '任务管理', 4202, 2, 'task', 'uav/task/index', 1, 0, 'C', '0', '0', 'uav:task:list', 'form', NOW());

-- 任务管理按钮
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4210, '任务查询', 4209, 1, 1, 0, 'F', '0', '0', 'uav:task:query', NOW());
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4211, '任务新增', 4209, 2, 1, 0, 'F', '0', '0', 'uav:task:add', NOW());
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4212, '任务修改', 4209, 3, 1, 0, 'F', '0', '0', 'uav:task:edit', NOW());
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4213, '任务删除', 4209, 4, 1, 0, 'F', '0', '0', 'uav:task:remove', NOW());
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4214, '任务启动', 4209, 5, 1, 0, 'F', '0', '0', 'uav:task:start', NOW());
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4215, '任务取消', 4209, 6, 1, 0, 'F', '0', '0', 'uav:task:cancel', NOW());

-- 二级菜单：检测记录
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_time)
VALUES (4216, '检测记录', 4202, 3, 'detection', 'uav/detection/index', 1, 0, 'C', '0', '0', 'uav:detection:list', 'form', NOW());

-- 检测记录按钮
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4217, '检测查询', 4216, 1, 1, 0, 'F', '0', '0', 'uav:detection:query', NOW());
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4218, '检测导出', 4216, 2, 1, 0, 'F', '0', '0', 'uav:detection:export', NOW());
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4219, '检测确认', 4216, 3, 1, 0, 'F', '0', '0', 'uav:detection:confirm', NOW());
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4220, '检测处理', 4216, 4, 1, 0, 'F', '0', '0', 'uav:detection:handle', NOW());

-- 二级菜单：巡检报告
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_time)
VALUES (4221, '巡检报告', 4202, 4, 'report', 'uav/report/index', 1, 0, 'C', '0', '0', 'uav:report:list', 'form', NOW());

-- 巡检报告按钮
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4222, '报告查询', 4221, 1, 1, 0, 'F', '0', '0', 'uav:report:query', NOW());
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4223, '报告生成', 4221, 2, 1, 0, 'F', '0', '0', 'uav:report:generate', NOW());
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, is_frame, is_cache, menu_type, visible, status, perms, create_time)
VALUES (4224, '报告导出', 4221, 3, 1, 0, 'F', '0', '0', 'uav:report:export', NOW());

-- 二级菜单：GIS地图
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_time)
VALUES (4225, 'GIS地图', 4202, 5, 'gis', 'uav/gis/index', 1, 0, 'C', '0', '0', 'uav:gis:list', 'chart', NOW());
