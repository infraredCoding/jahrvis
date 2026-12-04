import { createRouter, createWebHistory } from 'vue-router'
import BooksView from '../views/BooksView.vue'
import StudiesView from '../views/StudiesView.vue'
import ShoppingView from '../views/ShoppingView.vue'
import FinanceView from '../views/FinanceView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'books',
      component: BooksView,
    },
    {
      path: '/studies',
      name: 'studies',
      component: StudiesView,
    },
    {
      path: '/shopping',
      name: 'shopping',
      component: ShoppingView,
    },
    {
      path: '/finance',
      name: 'finance',
      component: FinanceView,
    },
  ],
})

export default router
