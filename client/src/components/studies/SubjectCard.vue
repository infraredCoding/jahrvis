<script setup>
import { computed } from 'vue'
import TaskRow from './TaskRow.vue'

const props = defineProps({
  subject: { type: Object, required: true },
  tasks: { type: Array, default: () => [] },
})
const emit = defineEmits([
  'edit',
  'delete',
  'add-task',
  'edit-task',
  'delete-task',
  'toggle-task',
  'units-task',
])

const statusStyles = {
  PLANNING: 'border-waste-600 bg-waste-700/60 text-bone-300',
  STUDYING: 'border-signal-500/50 bg-signal-500/10 text-signal-400',
  PAUSED: 'border-rust-500/50 bg-rust-500/10 text-rust-400',
  BACKLOG: 'border-bone-500/40 bg-bone-500/10 text-bone-500',
  COMPLETED: 'border-moss-500/50 bg-moss-500/10 text-moss-500',
}

const statusStyle = computed(() => statusStyles[props.subject.status] ?? statusStyles.BACKLOG)
const resources = computed(() => props.subject.resources ?? [])
const completeCount = computed(() => props.tasks.filter((task) => task.complete).length)

const progress = computed(() =>
  props.tasks.length ? Math.round((completeCount.value / props.tasks.length) * 100) : 0,
)

const barColor = computed(() => {
  if (progress.value >= 100) return 'bg-moss-500'
  if (progress.value >= 50) return 'bg-signal-500'
  return 'bg-rust-500'
})
</script>

<template>
  <article class="border border-waste-600/60 bg-waste-800/50">
    <div class="hazard-strip h-0.5 opacity-40"></div>

    <div class="p-4">
      <header class="flex flex-wrap items-start justify-between gap-3">
        <div class="min-w-0">
          <p class="panel-label">Dossier // {{ String(subject.id).padStart(4, '0') }}</p>
          <h4 class="mt-1 text-base font-semibold tracking-wide text-bone-100" :title="subject.title">
            {{ subject.title }}
          </h4>
        </div>
        <div class="flex flex-wrap items-center gap-2">
          <span
            class="border px-2 py-1 text-[9px] font-semibold uppercase tracking-[0.14em]"
            :class="statusStyle"
          >
            {{ (subject.status ?? 'BACKLOG').replace('_', ' ') }}
          </span>
          <button type="button" class="btn-signal px-2 py-1.5" @click="emit('add-task', props.subject)">
            + Task
          </button>
          <button type="button" class="btn-ghost px-2 py-1.5" @click="emit('edit')">Edit</button>
          <button type="button" class="btn-rust px-2 py-1.5" @click="emit('delete')">Purge</button>
        </div>
      </header>

      <p v-if="subject.description" class="mt-3 max-w-3xl text-xs leading-relaxed text-bone-300">
        {{ subject.description }}
      </p>

      <div v-if="resources.length" class="mt-4">
        <p class="panel-label">Supply Links</p>
        <ul class="mt-1 flex flex-wrap gap-x-5 gap-y-1">
          <li v-for="(resource, index) in resources" :key="index" class="text-xs">
            <a
              :href="resource.url"
              target="_blank"
              rel="noopener noreferrer"
              class="text-bone-300 underline decoration-waste-600 underline-offset-2 transition-colors hover:text-signal-400"
              :aria-label="`Open ${resource.label || resource.url}`"
            >
              {{ resource.label || resource.url }}
            </a>
          </li>
        </ul>
      </div>

      <div class="mt-4">
        <div class="flex items-end justify-between gap-2">
          <span class="panel-label">Task Log</span>
          <span class="text-xs font-semibold text-bone-100">
            {{ completeCount }}<span class="mx-1 text-bone-500">/</span>{{ tasks.length }}
          </span>
        </div>
        <div
          class="mt-2 h-1.5 w-full overflow-hidden border border-waste-600 bg-waste-950"
          role="progressbar"
          :aria-valuenow="progress"
          aria-valuemin="0"
          aria-valuemax="100"
          :aria-label="`Tasks completed for ${subject.title}`"
        >
          <div
            class="h-full transition-[width] duration-300"
            :class="barColor"
            :style="{ width: `${progress}%` }"
          ></div>
        </div>
      </div>
    </div>

    <div class="border-t border-waste-600/60">
      <TaskRow
        v-for="task in tasks"
        :key="task.id"
        :task="task"
        @edit="emit('edit-task', $event)"
        @delete="emit('delete-task', $event)"
        @toggle="emit('toggle-task', { task, done: $event })"
        @units="emit('units-task', { task, units: $event })"
      />
      <p v-if="!tasks.length" class="px-4 py-4 text-center text-[10px] uppercase tracking-[0.2em] text-bone-500">
        No tasks logged for this subject.
      </p>
    </div>
  </article>
</template>
