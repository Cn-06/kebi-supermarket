import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/shop',
    name: 'ShopMall',
    component: () => import('../views/ShopMall.vue')
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: '/dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue') },
      { path: '/users', name: 'UserList', component: () => import('../views/UserList.vue') },
      { path: '/categories', name: 'CategoryList', component: () => import('../views/CategoryList.vue') },
      { path: '/products', name: 'ProductList', component: () => import('../views/ProductList.vue') },
      { path: '/members', name: 'MemberList', component: () => import('../views/MemberList.vue') },
      { path: '/employees', name: 'EmployeeList', component: () => import('../views/EmployeeList.vue') },
      { path: '/suppliers', name: 'SupplierList', component: () => import('../views/SupplierList.vue') },
      { path: '/warehouses', name: 'WarehouseList', component: () => import('../views/WarehouseList.vue') },
      { path: '/inventory', name: 'InventoryList', component: () => import('../views/InventoryList.vue') },
      { path: '/purchaseOrders', name: 'PurchaseOrderList', component: () => import('../views/PurchaseOrderList.vue') },
      { path: '/salesOrders', name: 'SalesOrderList', component: () => import('../views/SalesOrderList.vue') },
      { path: '/promotions', name: 'PromotionList', component: () => import('../views/PromotionList.vue') },
      { path: '/ai-assistant', name: 'AIAssistant', component: () => import('../views/AIAssistant.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const customer = localStorage.getItem('customer')
  const isLoginPage = to.path === '/login'
  const isAuthenticated = token || customer
  
  if (!isAuthenticated && !isLoginPage) {
    next('/login')
  } else if (isAuthenticated && isLoginPage) {
    if (token) {
      next('/dashboard')
    } else {
      next('/shop')
    }
  } else {
    next()
  }
})

export default router