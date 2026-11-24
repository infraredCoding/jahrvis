<script setup>
import CategoryFormModal from '@/components/studies/CategoryFormModal.vue'
import CategorySection from '@/components/studies/CategorySection.vue'
import SubjectFormModal from '@/components/studies/SubjectFormModal.vue'
import TaskFormModal from '@/components/studies/TaskFormModal.vue'
import ConfirmModal from '@/components/shared/ConfirmModal.vue'
import { STUDY_STATUSES } from '@/constants/studies'
import { useStudiesStore } from '@/stores/studies'
import { computed, onMounted, ref } from 'vue'

const store = useStudiesStore()

const search = ref('')
const statusFilter = ref('ALL')
const categoryFilter = ref('ALL')
const expanded = ref({})
const activeForm = ref(null)
const deleting = ref(null)

const statuses = ['ALL', ...STUDY_STATUSES]

onMounted(store.loadAll)

const term = computed(() => search.value.trim().toLowerCase())

function matches(text) {
  return !term.value || String(text ?? '').toLowerCase().includes(term.value)
}

const filtered = computed(() => {
  return store.categories
    .filter(
      (category) =>
        categoryFilter.value === 'ALL' || category.id === Number(categoryFilter.value),
    )
    .map((category) => {
      const categoryMatch = matches(category.name)

      const subjects = store.subjects
        .filter((subject) => subject.categoryId === category.id)
        .filter((subject) => statusFilter.value === 'ALL' || subject.status === statusFilter.value)
        .map((subject) => {
          const subjectMatch = matches(subject.title) || matches(subject.description)
          const tasks = store.tasks
            .filter((task) => task.subjectId === subject.id)
            .filter(
              (task) =>
                categoryMatch || subjectMatch || matches(task.title) || matches(task.notes),
            )

          if (!categoryMatch && !subjectMatch && !tasks.length) return null
          return { ...subject, visibleTasks: tasks }
        })
        .filter(Boolean)

      if (!categoryMatch && !subjects.length) return null
      return { category, subjects }
    })
    .filter(Boolean)
})

const visibleTasks = computed(() =>
  filtered.value.flatMap((entry) => entry.subjects.flatMap((subject) => subject.visibleTasks)),
)

const highPriorityTasks = computed(() =>
  store.tasks.filter((task) => task.priority === 'HIGH' && !task.complete).slice(0, 5),
)

function subjectTitle(id) {
  return store.subjects.find((subject) => subject.id === id)?.title ?? '—'
}

function isExpanded(id) {
  return expanded.value[id] !== false
}

function toggleExpanded(id) {
  expanded.value = { ...expanded.value, [id]: !isExpanded(id) }
}

function openForm(type, entity = null, defaults = {}) {
  activeForm.value = { type, entity, defaults }
}

function closeForm() {
  activeForm.value = null
}

function openDelete(type, entity) {
  deleting.value = { type, entity }
}

async function save(payload) {
  if (!activeForm.value) return
  const { type, entity } = activeForm.value

  let saved
  if (type === 'category') {
    saved = entity
      ? await store.updateCategory(payload.id, payload)
      : await store.createCategory(payload)
  } else if (type === 'subject') {
    saved = entity ? await store.updateSubject(payload.id, payload) : await store.createSubject(payload)
  } else {
    saved = entity ? await store.updateTask(payload.id, payload) : await store.createTask(payload)
  }

  if (saved) closeForm()
}

async function confirmDelete() {
  if (!deleting.value) return
  const { type, entity } = deleting.value

  let removed
  if (type === 'category') removed = await store.deleteCategory(entity.id)
  else if (type === 'subject') removed = await store.deleteSubject(entity.id)
  else removed = await store.deleteTask(entity.id)

  if (removed) deleting.value = null
}

function handleUnits({ task, units }) {
  return store.setCompletedUnits(task.id, units)
}

function handleToggle({ task, done }) {
  return store.setTaskDone(task.id, done)
}

const deleteWarning = computed(() =>
  deleting.value ? store.blockerFor(deleting.value.type, deleting.value.entity) : null,
)
</script>

<template>
  <main class="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
    <div class="flex items-center justify-between border-b border-waste-600/60 pb-3">
      <p class="text-[10px] font-semibold uppercase tracking-[0.3em] text-bone-500">
        JAHRVIS // LEARNING NODE 09
      </p>
      <p class="flex items-center gap-2 text-[10px] uppercase tracking-[0.2em] text-bone-500">
        <span class="inline-block size-1.5 animate-pulse rounded-full bg-moss-500"></span>
        Link: Online
      </p>
    </div>

    <header class="relative mt-8 overflow-hidden border border-waste-600/70 bg-waste-800/60 px-6 py-8 sm:px-10">
      <div class="absolute inset-y-0 left-0 w-1.5 hazard-strip"></div>
      <p class="panel-label">Field Studies // Knowledge Recovery</p>
      <h1 class="mt-2 text-3xl font-bold uppercase tracking-[0.18em] text-bone-100 sm:text-5xl">
        Studies Archive
      </h1>
      <p class="mt-3 max-w-xl text-sm leading-relaxed text-bone-500">
        Subjects catalogued by field, resources stockpiled, and every task logged on the way to
        mastery. Track what is active, what is stalled, and what has been cleared.
      </p>
    </header>

    <section class="mt-6 grid grid-cols-2 gap-3 lg:grid-cols-4" aria-label="Studies overview">
      <div class="panel px-4 py-4">
        <p class="panel-label">Categories Logged</p>
        <p class="mt-2 text-2xl font-semibold text-bone-100">{{ store.stats.categories }}</p>
      </div>
      <div class="panel px-4 py-4">
        <p class="panel-label">Subjects Active</p>
        <p class="mt-2 text-2xl font-semibold text-signal-400">
          {{ store.stats.activeSubjects }}<span class="mx-1 text-bone-500">/</span>{{ store.stats.subjects }}
        </p>
      </div>
      <div class="panel px-4 py-4">
        <p class="panel-label">Tasks Cleared</p>
        <p class="mt-2 text-2xl font-semibold text-moss-500">
          {{ store.stats.completedTasks }}<span class="mx-1 text-bone-500">/</span>{{ store.stats.tasks }}
        </p>
      </div>
      <div class="panel px-4 py-4">
        <p class="panel-label">Overall Completion</p>
        <p class="mt-2 text-2xl font-semibold text-rust-400">{{ store.stats.percent }}%</p>
      </div>
    </section>

    <section class="mt-3 grid gap-3 md:grid-cols-2">
      <div class="panel px-4 py-4">
        <p class="panel-label">Subject Status</p>
        <div class="mt-3 flex flex-wrap gap-2">
          <span
            v-for="status in STUDY_STATUSES"
            :key="status"
            class="border border-waste-600 bg-waste-900/60 px-2 py-1 text-[10px] font-semibold uppercase tracking-[0.14em] text-bone-300"
          >
            {{ status.replace('_', ' ') }}
            <span class="ml-1 text-signal-400">{{ store.stats.byStatus[status] }}</span>
          </span>
        </div>
      </div>

      <div class="panel px-4 py-4">
        <p class="panel-label">Priority Alerts</p>
        <ul v-if="highPriorityTasks.length" class="mt-3 space-y-1.5">
          <li v-for="task in highPriorityTasks" :key="task.id" class="text-xs text-bone-300">
            <span class="text-rust-400">!</span>
            {{ task.title }}
            <span class="text-bone-500">// {{ subjectTitle(task.subjectId) }}</span>
          </li>
        </ul>
        <p v-else class="mt-3 text-xs text-bone-500">No active high-priority tasks.</p>
      </div>
    </section>

    <section class="mt-8">
      <div
        class="flex flex-col gap-4 border-b border-waste-600/60 pb-4 lg:flex-row lg:items-center lg:justify-between"
      >
        <div class="flex flex-wrap items-center gap-2">
          <button
            v-for="status in statuses"
            :key="status"
            type="button"
            class="border px-2.5 py-1.5 text-[10px] font-semibold uppercase tracking-[0.14em] transition-colors"
            :class="
              statusFilter === status
                ? 'border-signal-500 bg-signal-500/15 text-signal-400'
                : 'border-waste-600 text-bone-500 hover:border-bone-500 hover:text-bone-300'
            "
            @click="statusFilter = status"
          >
            {{ status.replace('_', ' ') }}
          </button>
        </div>

        <div class="flex flex-col gap-3 sm:flex-row sm:items-center">
          <select
            v-model="categoryFilter"
            class="field w-full py-2 text-xs sm:w-44"
            aria-label="Filter by category"
          >
            <option value="ALL">All Categories</option>
            <option v-for="category in store.categories" :key="category.id" :value="category.id">
              {{ category.name }}
            </option>
          </select>
          <input
            v-model="search"
            class="field w-full py-2 text-xs sm:w-52"
            type="search"
            placeholder="Search dossiers..."
            aria-label="Search studies"
          />
          <div class="flex gap-2">
            <button type="button" class="btn-signal whitespace-nowrap" @click="openForm('category')">
              + Category
            </button>
            <button type="button" class="btn-ghost whitespace-nowrap" @click="openForm('subject')">
              + Subject
            </button>
            <button type="button" class="btn-ghost whitespace-nowrap" @click="openForm('task')">
              + Task
            </button>
          </div>
        </div>
      </div>

      <div
        v-if="store.error"
        class="mt-5 flex flex-col gap-3 border border-rust-500/50 bg-rust-500/10 px-4 py-3 sm:flex-row sm:items-center sm:justify-between"
        role="alert"
      >
        <p class="text-sm text-rust-400">! {{ store.error }}</p>
        <button type="button" class="btn-ghost" @click="store.loadAll()">Retry</button>
      </div>

      <div v-if="store.loading" class="mt-10 text-center text-xs uppercase tracking-[0.3em] text-bone-500">
        Scanning archive...
      </div>

      <div
        v-else-if="!filtered.length"
        class="panel mt-10 flex flex-col items-center gap-3 px-6 py-16 text-center"
      >
        <p class="text-lg font-semibold uppercase tracking-[0.2em] text-bone-300">No Signals Found</p>
        <p class="max-w-sm text-sm text-bone-500">
          No records match the current filters. Adjust the search or seal a new record into the archive.
        </p>
        <button type="button" class="btn-signal mt-2" @click="openForm('category')">+ Category</button>
      </div>

      <div v-else class="mt-6 space-y-4">
        <CategorySection
          v-for="entry in filtered"
          :key="entry.category.id"
          :category="entry.category"
          :subjects="entry.subjects"
          :tasks="visibleTasks"
          :expanded="isExpanded(entry.category.id)"
          @toggle="toggleExpanded(entry.category.id)"
          @edit-category="openForm('category', entry.category)"
          @delete-category="openDelete('category', entry.category)"
          @add-subject="openForm('subject', null, { categoryId: entry.category.id })"
          @edit-subject="openForm('subject', $event)"
          @delete-subject="openDelete('subject', $event)"
          @add-task="openForm('task', null, { subjectId: $event?.id })"
          @edit-task="openForm('task', $event)"
          @delete-task="openDelete('task', $event)"
          @toggle-task="handleToggle"
          @units-task="handleUnits"
        />
      </div>
    </section>

    <footer class="mt-12 border-t border-waste-600/60 pt-4 text-[10px] uppercase tracking-[0.2em] text-bone-500">
      Studies terminal // End of transmission
    </footer>

    <CategoryFormModal
      :open="activeForm?.type === 'category'"
      :category="activeForm?.type === 'category' ? activeForm.entity : null"
      @close="closeForm"
      @save="save"
    />

    <SubjectFormModal
      :open="activeForm?.type === 'subject'"
      :subject="activeForm?.type === 'subject' ? activeForm.entity : null"
      :categories="store.categories"
      :defaults="activeForm?.type === 'subject' ? activeForm.defaults : {}"
      @close="closeForm"
      @save="save"
    />

    <TaskFormModal
      :open="activeForm?.type === 'task'"
      :task="activeForm?.type === 'task' ? activeForm.entity : null"
      :subjects="store.subjects"
      :defaults="activeForm?.type === 'task' ? activeForm.defaults : {}"
      @close="closeForm"
      @save="save"
    />

    <ConfirmModal
      :open="Boolean(deleting)"
      title="Purge Record"
      subtitle="DESTRUCTIVE ACTION // CONFIRMATION REQUIRED"
      :target="deleting?.entity?.name ?? deleting?.entity?.title ?? '—'"
      :warning="deleteWarning ?? ''"
      :blocked="Boolean(deleteWarning)"
      @close="deleting = null"
      @confirm="confirmDelete"
    />
  </main>
</template>
