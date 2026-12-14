# 在线教育平台 · 前端

基于 Vue 3 的前端工程骨架，只搭好运行环境和目录约定，暂未编写业务页面。

## 技术栈

| 用途 | 依赖 |
|---|---|
| 核心框架 | Vue 3 |
| 构建工具 | Vite |
| 路由 | Vue Router |
| 状态管理 | Pinia |
| UI 组件库 | Element Plus + @element-plus/icons-vue |
| HTTP 请求 | Axios |
| 图表 | ECharts |

## 环境要求

- Node.js >= 20.19.0（本机已验证 Node 24.19.0）
- npm（随 Node.js 安装）

## 常用命令

在 `frontend` 目录下执行：

```bash
npm install     # 安装依赖
npm run dev     # 启动开发服务器，默认 http://localhost:5173
npm run build   # 生产构建，输出到 dist 目录
npm run preview # 本地预览生产构建结果
```

## 目录结构

```text
frontend/
├── index.html            # 页面入口
├── package.json          # 依赖与脚本
├── vite.config.js        # Vite 配置（@ 别名、开发代理）
├── jsconfig.json         # 编辑器识别 @ 路径别名
└── src/
    ├── main.js           # 应用入口：注册 Pinia、Router、Element Plus
    ├── App.vue           # 根组件
    ├── api/              # 按业务模块拆分的接口文件（待补充）
    ├── assets/           # 图片、字体等静态资源
    ├── components/       # 公共组件（待补充）
    ├── layouts/          # 布局组件（待补充）
    ├── router/           # 路由配置
    ├── stores/           # Pinia 状态库（待补充）
    ├── styles/           # 全局样式
    ├── utils/            # 工具函数（待补充）
    └── views/            # 页面组件
```

## 已做的约定

- **路径别名**：`@` 指向 `src`，例如 `@/views/HomeView.vue`。
- **组件库**：Element Plus 已在 `main.js` 中全局注册，并使用中文语言包；图标库已安装，尚未全局注册。
- **开发代理**：`npm run dev` 时，`/api` 和 `/uploads` 会转发到 `http://localhost:8080`，因此浏览器里直接请求 `/api/xxx` 即可，无需写完整后端地址。代理只在开发环境生效。
- **路由**：目前只有占位首页 `/` 和 404 兜底页；学生端、教师端、管理员的布局和路由尚未划分。
- **Axios / ECharts**：只安装了依赖，请求封装和图表组件尚未编写。

> 说明：当前仅用于验证前端工程能启动、能构建。后端接口、登录鉴权、业务页面均未在这个前端工程中实现。
