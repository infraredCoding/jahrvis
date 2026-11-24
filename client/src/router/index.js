import { createRouter, createWebHistory } from 'vue-router'
import BooksView from '../views/BooksView.vue'
import StudiesView from '../views/StudiesView.vue'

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
  ],
})

export default router
