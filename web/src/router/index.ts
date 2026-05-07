import { createRouter, createWebHistory } from 'vue-router'
import CarsView from '../views/CarsView.vue'
import DetailView from '../views/DetailView.vue'
import EmployeeLoginView from '../views/EmployeeLoginView.vue'
import EmployeeWorkbenchView from '../views/EmployeeWorkbenchView.vue'
import HomeView from '../views/HomeView.vue'
import IdentitySelectView from '../views/IdentitySelectView.vue'
import LoginView from '../views/LoginView.vue'
import ManagerLoginView from '../views/ManagerLoginView.vue'
import ManagerWorkbenchView from '../views/ManagerWorkbenchView.vue'
import PayView from '../views/PayView.vue'
import ProfileView from '../views/ProfileView.vue'
import SearchResultsView from '../views/SearchResultsView.vue'
import StoresView from '../views/StoresView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView,
    },
    {
      path: '/cars',
      name: 'cars',
      component: CarsView,
    },
    {
      path: '/detail',
      name: 'detail',
      component: DetailView,
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView,
    },
    {
      path: '/identity-select',
      name: 'identity-select',
      component: IdentitySelectView,
    },
    {
      path: '/manager-login',
      name: 'manager-login',
      component: ManagerLoginView,
    },
    {
      path: '/employee-login',
      name: 'employee-login',
      component: EmployeeLoginView,
    },
    {
      path: '/manager-workbench',
      name: 'manager-workbench',
      component: ManagerWorkbenchView,
    },
    {
      path: '/employee-workbench',
      name: 'employee-workbench',
      component: EmployeeWorkbenchView,
    },
    {
      path: '/pay',
      name: 'pay',
      component: PayView,
    },
    {
      path: '/search-results',
      name: 'search-results',
      component: SearchResultsView,
    },
    {
      path: '/stores',
      name: 'stores',
      component: StoresView,
    },
    {
      path: '/profile',
      name: 'profile',
      component: ProfileView,
    },
  ],
})

export default router
