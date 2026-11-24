<script setup>
import SubjectCard from './SubjectCard.vue'

const props = defineProps({
  category: { type: Object, required: true },
  subjects: { type: Array, default: () => [] },
  tasks: { type: Array, default: () => [] },
  expanded: { type: Boolean, default: true },
})
const emit = defineEmits([
  'toggle',
  'edit-category',
  'delete-category',
  'add-subject',
  'edit-subject',
  'delete-subject',
  'add-task',
  'edit-task',
  'delete-task',
  'toggle-task',
  'units-task',
])

function tasksFor(subjectId) {
  return props.tasks.filter((task) => task.subjectId === subjectId)
}
</script>

<template>
  <section class="panel">
    <div class="hazard-strip h-1 opacity-50"></div>

    <header class="flex flex-wrap items-center justify-between gap-3 px-5 py-4">
      <button
        type="button"
        class="flex min-w-0 items-center gap-3 text-left"
        :aria-expanded="expanded"
        :aria-label="`${expanded ? 'Collapse' : 'Expand'} ${category.name}`"
        @click="emit('toggle')"
      >
        <span class="border border-waste-600 px-1.5 py-0.5 text-[10px] text-signal-400">
          {{ expanded ? '—' : '+' }}
        </span>
        <span class="min-w-0">
          <span class="panel-label">Category // {{ String(category.id).padStart(4, '0') }}</span>
          <span class="mt-1 block truncate text-base font-semibold uppercase tracking-wide text-bone-100">
            {{ category.name }}
          </span>
        </span>
        <span
          class="shrink-0 border border-waste-600 px-2 py-1 text-[9px] uppercase tracking-[0.14em] text-bone-500"
        >
          {{ subjects.length }} subjects
        </span>
      </button>

      <div class="flex flex-wrap gap-2">
        <button type="button" class="btn-signal px-2 py-1.5" @click="emit('add-subject')">
          + Subject
        </button>
        <button type="button" class="btn-ghost px-2 py-1.5" @click="emit('edit-category')">Edit</button>
        <button type="button" class="btn-rust px-2 py-1.5" @click="emit('delete-category')">Purge</button>
      </div>
    </header>

    <div v-if="expanded" class="space-y-3 border-t border-waste-600/60 bg-waste-900/40 p-4">
      <SubjectCard
        v-for="subject in subjects"
        :key="subject.id"
        :subject="subject"
        :tasks="tasksFor(subject.id)"
        @edit="emit('edit-subject', $event)"
        @delete="emit('delete-subject', $event)"
        @add-task="emit('add-task', $event)"
        @edit-task="emit('edit-task', $event)"
        @delete-task="emit('delete-task', $event)"
        @toggle-task="emit('toggle-task', $event)"
        @units-task="emit('units-task', $event)"
      />
      <p v-if="!subjects.length" class="py-4 text-center text-[10px] uppercase tracking-[0.2em] text-bone-500">
        No subjects logged in this sector.
      </p>
    </div>
  </section>
</template>
