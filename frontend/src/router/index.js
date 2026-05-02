import { createRouter, createWebHistory } from 'vue-router'
import AppLayout from '../components/AppLayout.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    component: AppLayout,
    children: [
      {
        path: '',
        redirect: '/users'
      },
      {
        path: '/users',
        name: 'UserManage',
        component: () => import('../views/UserManage.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: '/products',
        name: 'ProductManage',
        component: () => import('../views/ProductManage.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: '/products/:id',
        name: 'ProductDetail',
        component: () => import('../views/ProductDetail.vue'),
        beforeEnter: (to, from, next) => {
          const id = to.params.id
          if (id && !isNaN(id) && parseInt(id) > 0) {
            next()
          } else {
            next('/')
          }
        }
      },
      {
        path: '/category/:name',
        name: 'Category',
        component: () => import('../views/UserManage.vue')
      },
      {
        path: '/cart',
        name: 'Cart',
        component: () => import('../views/Cart.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: '/orders',
        name: 'OrderList',
        component: () => import('../views/OrderList.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: '/orders/:id',
        name: 'OrderDetail',
        component: () => import('../views/OrderDetail.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: '/admin/orders',
        name: 'AdminOrder',
        component: () => import('../views/AdminOrder.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/users')
  } else if (to.meta.requiresAdmin) {
    const userInfoStr = localStorage.getItem('userInfo')
    if (userInfoStr) {
      try {
        const userInfo = JSON.parse(userInfoStr)
        if (userInfo.role === 'ADMIN') {
          next()
        } else {
          next('/')
        }
      } catch (error) {
        next('/')
      }
    } else {
      next('/')
    }
  } else {
    next()
  }
})

export default router
