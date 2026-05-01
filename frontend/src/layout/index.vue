<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '210px'" class="sidebar">
      <div class="logo">
        <img src="@/assets/vue.svg" alt="Logo" />
        <h1 v-show="!isCollapse">无人机巡检系统</h1>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        :unique-opened="true"
        :router="true"
        class="menu"
      >
        <el-menu-item index="/dashboard">
          <el-icon><House /></el-icon>
          <span>首页</span>
        </el-menu-item>
        
        <!-- 递归菜单组件 -->
        <template v-for="route in menuRoutes" :key="route.name">
          <el-sub-menu v-if="route.children" :index="route.path">
            <template #title>
              <el-icon v-if="route.meta?.icon">
                <component :is="route.meta.icon" />
              </el-icon>
              <span>{{ route.meta?.title }}</span>
            </template>
            <el-menu-item
              v-for="child in route.children"
              :key="child.name"
              :index="child.path"
            >
              <el-icon v-if="child.meta?.icon">
                <component :is="child.meta.icon" />
              </el-icon>
              <span>{{ child.meta?.title }}</span>
            </el-menu-item>
          </el-sub-menu>
          
          <el-menu-item v-else :index="route.path">
            <el-icon v-if="route.meta?.icon">
              <component :is="route.meta.icon" />
            </el-icon>
            <span>{{ route.meta?.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-icon" @click="toggleCollapse">
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="el-dropdown-link">
              管理员<i class="el-icon-arrow-down el-icon--right"></i>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>个人中心</el-dropdown-item>
                <el-dropdown-item>设置</el-dropdown-item>
                <el-dropdown-item divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 标签页 -->
      <div class="tags-view">
        <el-tag
          v-for="tag in visitedViews"
          :key="tag.path"
          :class="{ active: isActive(tag) }"
          closable
          @close="closeSelectedTag(tag)"
          @click="toSelectedTag(tag)"
        >
          {{ tag.title }}
        </el-tag>
      </div>
      
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <keep-alive>
              <component :is="Component" />
            </keep-alive>
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { House, Fold, Expand } from '@element-plus/icons-vue'

const isCollapse = ref(false)
const route = useRoute()
const router = useRouter()
const visitedViews = ref([])

// 获取菜单路由（非 Layout 自身）
const menuRoutes = computed(() => {
  return router.options.routes.filter(route => route.path !== '/')
})

// 切换侧边栏展开/收起
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

// 添加访问过的视图
const addVisitedView = (view) => {
  if (visitedViews.value.some(v => v.path === view.path)) return
  visitedViews.value.push({
    path: view.path,
    title: view.meta?.title || 'no-name'
  })
}

// 关闭选中的标签
const closeSelectedTag = (view) => {
  const index = visitedViews.value.findIndex(item => item.path === view.path)
  if (index > -1) {
    visitedViews.value.splice(index, 1)
    
    if (isActive(view)) {
      const latestView = visitedViews.value.slice(-1)[0]
      if (latestView) {
        router.push(latestView.path)
      } else {
        router.push('/')
      }
    }
  }
}

// 是否为当前激活的标签
const isActive = (view) => {
  return view.path === route.path
}

// 跳转到选中的标签
const toSelectedTag = (view) => {
  router.push(view.path)
}

// 监听路由变化，添加访问过的视图
watch(
  () => route.fullPath,
  () => {
    addVisitedView(route)
  },
  { immediate: true }
)
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;

  .sidebar {
    background-color: #304156;
    transition: width 0.3s;

    .logo {
      display: flex;
      align-items: center;
      height: 50px;
      padding: 0 16px;
      background-color: #263445;

      img {
        height: 32px;
        width: 32px;
        margin-right: 8px;
      }

      h1 {
        color: white;
        font-size: 14px;
        font-weight: bold;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
    }

    .menu {
      border: none;
      background-color: #304156;

      :deep(.el-menu-item),
      :deep(.el-sub-menu__title) {
        color: #bfcbd9;

        &.is-active,
        &:hover {
          background-color: #263445;
          color: #f4f4f5;
        }
      }

      :deep(.el-sub-menu) {
        .el-menu {
          background-color: #1f2d3d;

          .el-menu-item {
            &.is-active {
              background-color: #001528;
            }
          }
        }
      }
    }
  }

  .header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 50px;
    padding: 0;
    background-color: #fff;
    border-bottom: 1px solid #d8dce5;

    .header-left {
      display: flex;
      align-items: center;

      .collapse-icon {
        padding: 0 20px;
        font-size: 20px;
        cursor: pointer;
        &:hover {
          background-color: #f6f6f6;
        }
      }
    }

    .header-right {
      padding-right: 20px;

      .el-dropdown-link {
        cursor: pointer;
      }
    }
  }

  .tags-view {
    padding: 8px 16px;
    background-color: #fff;
    border-bottom: 1px solid #d8dce5;
    box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.12), 0 0 3px 0 rgba(0, 0, 0, 0.04);

    .el-tag {
      margin-right: 6px;
      cursor: pointer;

      &.active {
        background-color: #42b983;
        color: #fff;
        border-color: #42b983;
      }
    }
  }

  .main-content {
    background-color: #f0f2f5;
  }
}

.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all 0.2s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>