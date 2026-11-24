import { categoriesApi } from '@/api/categories'
import { STUDY_STATUSES } from '@/constants/studies'
import { subjectsApi } from '@/api/subjects'
import { tasksApi } from '@/api/tasks'
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

export const useStudiesStore = defineStore('studies', () => {
  const categories = ref([])
  const subjects = ref([])
  const tasks = ref([])
  const loading = ref(false)
  const error = ref(null)

  async function run(action) {
    loading.value = true
    error.value = null

    try {
      return { ok: true, data: await action() }
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'Unknown archive fault.'
      return { ok: false, data: null }
    } finally {
      loading.value = false
    }
  }

  async function mutate(action) {
    const result = await run(action)
    if (result.ok) await loadAll()
    return result.ok
  }

  async function loadAll() {
    const result = await run(async () => {
      const [loadedCategories, loadedSubjects, loadedTasks] = await Promise.all([
        categoriesApi.list(),
        subjectsApi.list(),
        tasksApi.list(),
      ])

      categories.value = loadedCategories ?? []
      subjects.value = loadedSubjects ?? []
      tasks.value = loadedTasks ?? []
    })
    return result.ok
  }

  const createCategory = (category) => mutate(() => categoriesApi.create(category))
  const updateCategory = (id, category) => mutate(() => categoriesApi.update(id, category))
  const deleteCategory = (id) => mutate(() => categoriesApi.remove(id))

  const createSubject = (subject) => mutate(() => subjectsApi.create(subject))
  const updateSubject = (id, subject) => mutate(() => subjectsApi.update(id, subject))
  const deleteSubject = (id) => mutate(() => subjectsApi.remove(id))

  const createTask = (task) => mutate(() => tasksApi.create(task))
  const updateTask = (id, task) => mutate(() => tasksApi.update(id, task))
  const deleteTask = (id) => mutate(() => tasksApi.remove(id))

  function setTaskDone(id, done) {
    const task = tasks.value.find((entry) => entry.id === id)
    if (!task) return Promise.resolve(false)
    return updateTask(task.id, { ...task, type: 'ONE_OFF', done })
  }

  function setCompletedUnits(id, completedUnits) {
    const task = tasks.value.find((entry) => entry.id === id)
    if (!task) return Promise.resolve(false)
    return updateTask(task.id, { ...task, completedUnits })
  }

  function subjectsFor(categoryId) {
    return subjects.value.filter((subject) => subject.categoryId === categoryId)
  }

  function tasksFor(subjectId) {
    return tasks.value.filter((task) => task.subjectId === subjectId)
  }

  function blockerFor(type, entity) {
    if (!entity) return null

    if (type === 'category') {
      const count = subjectsFor(entity.id).length
      return count
        ? `Purge blocked — clear ${count} subject${count === 1 ? '' : 's'} in this category first.`
        : null
    }

    if (type === 'subject') {
      const count = tasksFor(entity.id).length
      return count
        ? `Purge blocked — clear ${count} task${count === 1 ? '' : 's'} in this subject first.`
        : null
    }

    return null
  }

  const stats = computed(() => {
    const completedTasks = tasks.value.filter((task) => task.complete).length

    return {
      categories: categories.value.length,
      subjects: subjects.value.length,
      activeSubjects: subjects.value.filter((subject) => subject.status === 'STUDYING').length,
      tasks: tasks.value.length,
      completedTasks,
      percent: tasks.value.length ? Math.round((completedTasks / tasks.value.length) * 100) : 0,
      highPriority: tasks.value.filter((task) => task.priority === 'HIGH' && !task.complete).length,
      byStatus: Object.fromEntries(
        STUDY_STATUSES.map((status) => [
          status,
          subjects.value.filter((subject) => subject.status === status).length,
        ]),
      ),
    }
  })

  return {
    categories,
    subjects,
    tasks,
    loading,
    error,
    stats,
    loadAll,
    createCategory,
    updateCategory,
    deleteCategory,
    createSubject,
    updateSubject,
    deleteSubject,
    createTask,
    updateTask,
    deleteTask,
    setTaskDone,
    setCompletedUnits,
    subjectsFor,
    tasksFor,
    blockerFor,
  }
})
