<script setup>
import ConfirmModal from '@/components/shared/ConfirmModal.vue'
import ShoppingItemCard from '@/components/shopping/ShoppingItemCard.vue'
import ShoppingItemFormModal from '@/components/shopping/ShoppingItemFormModal.vue'
import { PRIORITY_RANK, SHOPPING_PRIORITIES } from '@/constants/shopping'
import { isCleared, useShoppingStore } from '@/stores/shopping'
import { formatMoney } from '@/utils/money'
import { computed, onMounted, ref } from 'vue'

const store = useShoppingStore()

const search = ref('')
const priorityFilter = ref('ALL')
const stateFilter = ref('ALL')
const formOpen = ref(false)
const editingItem = ref(null)
const deletingItem = ref(null)

const priorities = ['ALL', ...SHOPPING_PRIORITIES]
const states = ['ALL', 'SAVING', 'CLEARED', 'ACQUIRED']

onMounted(store.fetchItems)

const filteredItems = computed(() => {
  const term = search.value.trim().toLowerCase()

  return store.items
    .filter((item) => {
      const matchesPriority = priorityFilter.value === 'ALL' || item.priority === priorityFilter.value
      const matchesState =
        stateFilter.value === 'ALL' ||
        (stateFilter.value === 'ACQUIRED' && item.bought) ||
        (stateFilter.value === 'SAVING' && !item.bought && !isCleared(item)) ||
        (stateFilter.value === 'CLEARED' && !item.bought && isCleared(item))
      const matchesTerm = !term || (item.title ?? '').toLowerCase().includes(term)
      return matchesPriority && matchesState && matchesTerm
    })
    .slice()
    .sort(
      (a, b) =>
        (PRIORITY_RANK[a.priority] ?? 3) - (PRIORITY_RANK[b.priority] ?? 3) ||
        Number(a.id) - Number(b.id),
    )
})

const nextTarget = computed(() =>
  store.items
    .filter((item) => !item.bought)
    .slice()
    .sort(
      (a, b) =>
        (PRIORITY_RANK[a.priority] ?? 3) - (PRIORITY_RANK[b.priority] ?? 3) ||
        Number(a.id) - Number(b.id),
    )[0],
)

function openCreate() {
  editingItem.value = null
  formOpen.value = true
}

function openEdit(item) {
  editingItem.value = item
  formOpen.value = true
}

async function saveItem(payload) {
  const saved = editingItem.value
    ? await store.updateItem(editingItem.value.id, payload)
    : await store.createItem(payload)
  if (saved) formOpen.value = false
}

function setBought({ item, bought }) {
  return store.setBought(item.id, bought)
}

function setSaved({ item, savedAmount }) {
  return store.setSavedAmount(item.id, savedAmount)
}

async function confirmDelete() {
  if (!deletingItem.value) return
  const removed = await store.deleteItem(deletingItem.value.id)
  if (removed) deletingItem.value = null
}
</script>

<template>
  <main class="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
    <div class="flex items-center justify-between border-b border-waste-600/60 pb-3">
      <p class="text-[10px] font-semibold uppercase tracking-[0.3em] text-bone-500">
        JAHRVIS // SUPPLY NODE 11
      </p>
      <p class="flex items-center gap-2 text-[10px] uppercase tracking-[0.2em] text-bone-500">
        <span class="inline-block size-1.5 animate-pulse rounded-full bg-moss-500"></span>
        Link: Online
      </p>
    </div>

    <header class="relative mt-8 overflow-hidden border border-waste-600/70 bg-waste-800/60 px-6 py-8 sm:px-10">
      <div class="absolute inset-y-0 left-0 w-1.5 hazard-strip"></div>
      <p class="panel-label">Supply Run // Acquisition Recovery</p>
      <h1 class="mt-2 text-3xl font-bold uppercase tracking-[0.18em] text-bone-100 sm:text-5xl">
        Supply List
      </h1>
      <p class="mt-3 max-w-xl text-sm leading-relaxed text-bone-500">
        Big-ticket salvage logged and accounted for. Stash capital, watch the eligibility gate, and
        only break the seal once the numbers say you can afford it.
      </p>
    </header>

    <section class="mt-6 grid grid-cols-2 gap-3 lg:grid-cols-4" aria-label="Supply overview">
      <div class="panel px-4 py-4">
        <p class="panel-label">Targets Tracked</p>
        <p class="mt-2 text-2xl font-semibold text-bone-100">{{ store.stats.total }}</p>
      </div>
      <div class="panel px-4 py-4">
        <p class="panel-label">Acquisition Queue</p>
        <p class="mt-2 text-2xl font-semibold text-signal-400">{{ store.stats.unbought }}</p>
      </div>
      <div class="panel px-4 py-4">
        <p class="panel-label">Secured / Cleared</p>
        <p class="mt-2 text-2xl font-semibold text-moss-500">
          {{ store.stats.bought }}<span class="mx-1 text-bone-500">/</span>{{ store.stats.cleared }}
        </p>
      </div>
      <div class="panel px-4 py-4">
        <p class="panel-label">Capital Outstanding</p>
        <p class="mt-2 text-2xl font-semibold text-rust-400">
          {{ formatMoney(store.stats.outstanding) }}
        </p>
      </div>
    </section>

    <section class="mt-3 grid gap-3 md:grid-cols-2">
      <div class="panel px-4 py-4">
        <p class="panel-label">Next Acquisition</p>
        <p v-if="nextTarget" class="mt-3 text-sm font-semibold uppercase tracking-wide text-bone-100">
          {{ nextTarget.title }}
        </p>
        <p v-if="nextTarget" class="mt-1 text-xs text-bone-500">
          {{ (nextTarget.priority ?? 'MEDIUM') }} priority // {{ formatMoney(nextTarget.cost) }} cost
        </p>
        <p v-else class="mt-3 text-xs text-bone-500">No open targets in the queue.</p>
      </div>

      <div class="panel px-4 py-4">
        <p class="panel-label">Priority Signals</p>
        <div class="mt-3 flex flex-wrap gap-2">
          <span
            v-for="priority in SHOPPING_PRIORITIES"
            :key="priority"
            class="border border-waste-600 bg-waste-900/60 px-2 py-1 text-[10px] font-semibold uppercase tracking-[0.14em] text-bone-300"
          >
            {{ priority }}
            <span class="ml-1 text-signal-400">{{ store.stats.byPriority[priority] }}</span>
          </span>
        </div>
      </div>
    </section>

    <section class="mt-8">
      <div class="flex flex-col gap-4 border-b border-waste-600/60 pb-4 lg:flex-row lg:items-center lg:justify-between">
        <div class="flex flex-wrap items-center gap-4">
          <div class="flex flex-wrap items-center gap-2">
            <button
              v-for="priority in priorities"
              :key="priority"
              type="button"
              class="border px-2.5 py-1.5 text-[10px] font-semibold uppercase tracking-[0.14em] transition-colors"
              :class="
                priorityFilter === priority
                  ? 'border-signal-500 bg-signal-500/15 text-signal-400'
                  : 'border-waste-600 text-bone-500 hover:border-bone-500 hover:text-bone-300'
              "
              @click="priorityFilter = priority"
            >
              {{ priority }}
            </button>
          </div>
          <div class="flex flex-wrap items-center gap-2 border-l border-waste-600/60 pl-4">
            <button
              v-for="state in states"
              :key="state"
              type="button"
              class="border px-2.5 py-1.5 text-[10px] font-semibold uppercase tracking-[0.14em] transition-colors"
              :class="
                stateFilter === state
                  ? 'border-rust-500 bg-rust-500/15 text-rust-400'
                  : 'border-waste-600 text-bone-500 hover:border-bone-500 hover:text-bone-300'
              "
              @click="stateFilter = state"
            >
              {{ state }}
            </button>
          </div>
        </div>

        <div class="flex flex-col gap-3 sm:flex-row sm:items-center">
          <input
            v-model="search"
            class="field w-full py-2 text-xs sm:w-56"
            type="search"
            placeholder="Search targets..."
            aria-label="Search shopping targets"
          />
          <button type="button" class="btn-signal whitespace-nowrap" @click="openCreate">
            + New Target
          </button>
        </div>
      </div>

      <div
        v-if="store.error"
        class="mt-5 flex flex-col gap-3 border border-rust-500/50 bg-rust-500/10 px-4 py-3 sm:flex-row sm:items-center sm:justify-between"
        role="alert"
      >
        <p class="text-sm text-rust-400">! {{ store.error }}</p>
        <button type="button" class="btn-ghost" @click="store.fetchItems()">Retry</button>
      </div>

      <div v-if="store.loading" class="mt-10 text-center text-xs uppercase tracking-[0.3em] text-bone-500">
        Scanning supply lines...
      </div>

      <div
        v-else-if="filteredItems.length === 0"
        class="panel mt-10 flex flex-col items-center gap-3 px-6 py-16 text-center"
      >
        <p class="text-lg font-semibold uppercase tracking-[0.2em] text-bone-300">No Signals Found</p>
        <p class="max-w-sm text-sm text-bone-500">
          No targets match the current filters. Adjust the search or log a new acquisition target.
        </p>
        <button type="button" class="btn-signal mt-2" @click="openCreate">+ New Target</button>
      </div>

      <div v-else class="mt-6 grid gap-4 md:grid-cols-2 xl:grid-cols-3">
        <ShoppingItemCard
          v-for="item in filteredItems"
          :key="item.id"
          :item="item"
          @edit="openEdit"
          @delete="deletingItem = $event"
          @saved="setSaved"
          @bought="setBought"
        />
      </div>
    </section>

    <footer class="mt-12 border-t border-waste-600/60 pt-4 text-[10px] uppercase tracking-[0.2em] text-bone-500">
      Supply terminal // End of transmission
    </footer>

    <ShoppingItemFormModal
      :open="formOpen"
      :item="editingItem"
      @close="formOpen = false"
      @save="saveItem"
    />

    <ConfirmModal
      :open="Boolean(deletingItem)"
      title="Purge Target"
      subtitle="DESTRUCTIVE ACTION // CONFIRMATION REQUIRED"
      :target="deletingItem?.title ?? '—'"
      @close="deletingItem = null"
      @confirm="confirmDelete"
    />
  </main>
</template>
