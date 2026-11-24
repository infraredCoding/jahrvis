<script setup>
import { computed, ref, watch } from 'vue'

const props = defineProps({
  task: { type: Object, required: true },
})
const emit = defineEmits(['edit', 'delete', 'toggle', 'units'])

const priorityStyles = {
  LOW: 'border-waste-600 bg-waste-700/60 text-bone-500',
  MEDIUM: 'border-signal-500/40 bg-signal-500/10 text-signal-400',
  HIGH: 'border-rust-500/50 bg-rust-500/10 text-rust-400',
}

const unitsInput = ref(props.task.completedUnits ?? 0)
const notesOpen = ref(false)

watch(
  () => props.task.completedUnits,
  (value) => {
    unitsInput.value = value ?? 0
  },
)

const isProgress = computed(() => props.task.type === 'PROGRESS')
const total = computed(() => Number(props.task.totalUnits) || 0)
const completed = computed(() => Math.max(0, Number(props.task.completedUnits) || 0))

const progress = computed(() => {
  if (!isProgress.value || total.value < 1) return 0
  return Math.min(100, Math.round((completed.value / total.value) * 100))
})

const barColor = computed(() => {
  if (progress.value >= 100) return 'bg-moss-500'
  if (progress.value >= 50) return 'bg-signal-500'
  return 'bg-rust-500'
})

const priorityStyle = computed(() => priorityStyles[props.task.priority] ?? priorityStyles.MEDIUM)

function logUnits() {
  let value = Number(unitsInput.value)

  if (!Number.isFinite(value) || value < 0) value = 0
  if (total.value > 0) value = Math.min(value, total.value)

  unitsInput.value = value
  if (value !== completed.value) emit('units', value)
}
</script>

<template>
  <div class="flex flex-col gap-3 px-4 py-3 sm:flex-row sm:items-center sm:justify-between">
    <div class="flex min-w-0 flex-1 items-start gap-3">
      <button
        v-if="!isProgress"
        type="button"
        class="mt-0.5 size-4 shrink-0 border text-[10px] leading-none transition-colors"
        :class="
          task.complete
            ? 'border-moss-500 bg-moss-500/20 text-moss-500'
            : 'border-waste-600 text-transparent hover:border-signal-500'
        "
        :aria-label="task.complete ? 'Mark task incomplete' : 'Mark task done'"
        :aria-pressed="Boolean(task.complete)"
        @click="emit('toggle', !task.complete)"
      >
        ✓
      </button>

      <div class="min-w-0">
        <div class="flex flex-wrap items-center gap-2">
          <p
            class="truncate text-sm"
            :class="task.complete ? 'text-bone-500 line-through' : 'text-bone-100'"
            :title="task.title"
          >
            {{ task.title }}
          </p>
          <span
            class="shrink-0 border px-1.5 py-0.5 text-[9px] font-semibold uppercase tracking-[0.14em]"
            :class="priorityStyle"
          >
            {{ task.priority ?? 'MEDIUM' }}
          </span>
        </div>

        <div v-if="isProgress" class="mt-2 max-w-xs">
          <div
            class="h-1.5 w-full overflow-hidden border border-waste-600 bg-waste-950"
            role="progressbar"
            :aria-valuenow="progress"
            aria-valuemin="0"
            aria-valuemax="100"
            :aria-label="`Units completed for ${task.title}`"
          >
            <div
              class="h-full transition-[width] duration-300"
              :class="barColor"
              :style="{ width: `${progress}%` }"
            ></div>
          </div>
          <p class="mt-1 text-[10px] uppercase tracking-[0.14em] text-bone-500">
            {{ completed }} / {{ total }} units logged
          </p>
        </div>

        <button
          v-if="task.notes"
          type="button"
          class="mt-1 text-[10px] font-semibold uppercase tracking-[0.18em] text-bone-500 transition-colors hover:text-signal-400"
          @click="notesOpen = !notesOpen"
        >
          {{ notesOpen ? 'Hide field notes' : 'Field notes' }}
        </button>
        <p v-if="notesOpen && task.notes" class="mt-1 text-xs leading-relaxed text-bone-300">
          {{ task.notes }}
        </p>
      </div>
    </div>

    <div class="flex shrink-0 items-end gap-2">
      <form v-if="isProgress" class="flex items-end gap-2" @submit.prevent="logUnits">
        <div>
          <label class="field-label" :for="`units-${task.id}`">Units Complete</label>
          <input
            :id="`units-${task.id}`"
            v-model.number="unitsInput"
            class="field w-20 py-1.5 text-xs"
            type="number"
            min="0"
            step="1"
          />
        </div>
        <button type="submit" class="btn-ghost py-1.5">Log</button>
      </form>

      <div v-else class="text-right">
        <p class="panel-label">Status</p>
        <p class="text-xs font-semibold" :class="task.complete ? 'text-moss-500' : 'text-bone-500'">
          {{ task.complete ? 'Cleared' : 'Pending' }}
        </p>
      </div>

      <button type="button" class="btn-ghost px-2 py-1.5" @click="emit('edit', task)">Edit</button>
      <button type="button" class="btn-rust px-2 py-1.5" @click="emit('delete', task)">Purge</button>
    </div>
  </div>
</template>
