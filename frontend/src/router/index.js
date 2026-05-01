import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/layout/index.vue'

const routes = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/dashboard',
    component: Layout,
    children: [
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'House' }
      }
    ]
  },
  {
    path: '/uav',
    component: Layout,
    redirect: '/uav/device',
    meta: { title: '无人机管理', icon: 'Menu' },
    children: [
      {
        path: 'device',
        name: 'DeviceManagement',
        component: () => import('@/views/uav/device/index.vue'),
        meta: { title: '设备管理', icon: 'Monitor' }
      },
      {
        path: 'task',
        name: 'TaskManagement',
        component: () => import('@/views/uav/task/index.vue'),
        meta: { title: '任务管理', icon: 'List' }
      },
      {
        path: 'detection',
        name: 'DetectionRecords',
        component: () => import('@/views/uav/detection/index.vue'),
        meta: { title: '检测记录', icon: 'CollectionTag' }
      },
      {
        path: 'alert',
        name: 'AlertManagement',
        component: () => import('@/views/uav/alert/index.vue'),
        meta: { title: '告警管理', icon: 'WarningFilled' }
      },
      {
        path: 'report',
        name: 'InspectionReport',
        component: () => import('@/views/uav/report/index.vue'),
        meta: { title: '巡检报告', icon: 'Document' }
      },
      {
        path: 'gis',
        name: 'GISVisualization',
        component: () => import('@/views/uav/gis/index.vue'),
        meta: { title: 'GIS可视化', icon: 'Location' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router