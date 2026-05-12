-- ============================================
-- 种子数据: admin/admin123 + 基础RBAC
-- ============================================

USE nursing_training;

-- 管理员用户 (密码: admin123, bcrypt加密)
INSERT INTO sys_user (username, password, nickname, email, status) VALUES
('admin', '$2a$12$Y3u.EOmX.EtUVSeHFzBjb.3FFl71YyKynguKlr.08touezOy7Vwqu', '超级管理员', 'admin@nursing.com', 1);

-- 角色
INSERT INTO sys_role (role_name, role_code, description, sort_order) VALUES
('超级管理员', 'admin', '系统最高权限', 1),
('培训管理员', 'train_manager', '管理培训内容', 2),
('普通护士', 'nurse', '学习培训内容', 3);

-- 分配角色给admin
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 菜单权限树
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, icon, permission, sort_order) VALUES
-- 一级目录
(1, 0, '系统管理', 1, '/sys', NULL, 'Setting', NULL, 1),
(2, 0, '培训管理', 1, '/train', NULL, 'Reading', NULL, 2),

-- 系统管理子菜单
(11, 1, '用户管理', 2, '/sys/user', 'sys/user/index', 'User', 'sys:user:list', 1),
(12, 1, '角色管理', 2, '/sys/role', 'sys/role/index', 'UserFilled', 'sys:role:list', 2),
(13, 1, '菜单管理', 2, '/sys/menu', 'sys/menu/index', 'Menu', 'sys:menu:list', 3),

-- 用户管理按钮
(111, 11, '新增用户', 3, NULL, NULL, NULL, 'sys:user:add', 1),
(112, 11, '修改用户', 3, NULL, NULL, NULL, 'sys:user:edit', 2),
(113, 11, '删除用户', 3, NULL, NULL, NULL, 'sys:user:delete', 3),

-- 角色管理按钮
(121, 12, '新增角色', 3, NULL, NULL, NULL, 'sys:role:add', 1),
(122, 12, '修改角色', 3, NULL, NULL, NULL, 'sys:role:edit', 2),
(123, 12, '删除角色', 3, NULL, NULL, NULL, 'sys:role:delete', 3),
(124, 12, '分配权限', 3, NULL, NULL, NULL, 'sys:role:assign', 4),

-- 菜单管理按钮
(131, 13, '新增菜单', 3, NULL, NULL, NULL, 'sys:menu:add', 1),
(132, 13, '修改菜单', 3, NULL, NULL, NULL, 'sys:menu:edit', 2),
(133, 13, '删除菜单', 3, NULL, NULL, NULL, 'sys:menu:delete', 3),

-- 培训管理子菜单
(21, 2, '分类管理', 2, '/train/category', 'train/category/index', 'Collection', 'train:category:list', 1),
(22, 2, '标签管理', 2, '/train/tag', 'train/tag/index', 'PriceTag', 'train:tag:list', 2),
(23, 2, '文章管理', 2, '/train/article', 'train/article/index', 'Document', 'train:article:list', 3),
(24, 2, '视频管理', 2, '/train/video', 'train/video/index', 'VideoCamera', 'train:video:list', 4),
(25, 2, 'PPT管理', 2, '/train/ppt', 'train/ppt/index', 'Present', 'train:ppt:list', 5),
(26, 2, '学习记录', 2, '/train/learning', 'train/learning/index', 'DataAnalysis', 'train:learning:list', 6),

-- 培训管理按钮
(211, 21, '新增分类', 3, NULL, NULL, NULL, 'train:category:add', 1),
(212, 21, '修改分类', 3, NULL, NULL, NULL, 'train:category:edit', 2),
(213, 21, '删除分类', 3, NULL, NULL, NULL, 'train:category:delete', 3),
(221, 22, '新增标签', 3, NULL, NULL, NULL, 'train:tag:add', 1),
(222, 22, '修改标签', 3, NULL, NULL, NULL, 'train:tag:edit', 2),
(223, 22, '删除标签', 3, NULL, NULL, NULL, 'train:tag:delete', 3),
(231, 23, '新增文章', 3, NULL, NULL, NULL, 'train:article:add', 1),
(232, 23, '修改文章', 3, NULL, NULL, NULL, 'train:article:edit', 2),
(233, 23, '删除文章', 3, NULL, NULL, NULL, 'train:article:delete', 3),
(241, 24, '新增视频', 3, NULL, NULL, NULL, 'train:video:add', 1),
(242, 24, '修改视频', 3, NULL, NULL, NULL, 'train:video:edit', 2),
(243, 24, '删除视频', 3, NULL, NULL, NULL, 'train:video:delete', 3),
(251, 25, '新增PPT', 3, NULL, NULL, NULL, 'train:ppt:add', 1),
(252, 25, '修改PPT', 3, NULL, NULL, NULL, 'train:ppt:edit', 2),
(253, 25, '删除PPT', 3, NULL, NULL, NULL, 'train:ppt:delete', 3);

-- admin角色拥有所有菜单
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu;

-- 培训管理员角色拥有培训管理所有菜单
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 2, id FROM sys_menu WHERE id >= 2 AND id <= 26;

-- 普通护士仅有培训查看(无按钮权限)
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 3, id FROM sys_menu WHERE menu_type IN (1, 2) AND (id BETWEEN 21 AND 26);
