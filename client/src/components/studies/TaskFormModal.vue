<script setup>
import BaseModal from '@/components/shared/BaseModal.vue'
import { PRIORITIES, TASK_TYPES } from '@/constants/studies'
import { reactive, ref, watch } from 'vue'

const props = defineProps({
  open: { type: Boolean, default: false },
  task: { type: Object, default: null },
  subjects: { type: Array, default: () => [] },
  defaults: { type: Object, default: () => ({}) },
})
const emit = defineEmits(['close', 'save'])

const priorities = PRIORITIES
const taskTypes = TASK_TYPES
const form = reactive({
  subjectId: null,
  title: '',
  notes: '',
  priority: 'MEDIUM',
  type: 'ONE_OFF',
  done: false,
  totalUnits: 10,
  completedUnits: 0,
})
const error = ref('')

watch(
  () => [props.open, props.task, props.subjects],
  () => {
    if (!props.open) return
    form.subjectId =
      props.task?.subjectId ?? props.defaults?.subjectId ?? props.subjects[0]?.id ?? null
    form.title = props.task?.title ?? ''
    form.notes = props.task?.notes ?? ''
    form.priority = props.task?.priority ?? 'MEDIUM'
    form.type = props.task?.type ?? 'ONE_OFF'
    form.done = props.task?.done ?? false
    form.totalUnits = props.task?.totalUnits ?? 10
    form.completedUnits = props.task?.completedUnits ?? 0
    error.value = ''
  },
  { immediate: true },
)

function submit() {
  const title = form.title.trim()
  if (!form.subjectId) {
    error.value = 'A subject is required.'
    return
  }
  if (!title) {
    error.value = 'A task title is required.'
    return
  }

  if (form.type === 'PROGRESS') {
    const totalUnits = Number(form.totalUnits)
    const completedUnits = Number(form.completedUnits)

    if (!Number.isInteger(totalUnits) || totalUnits < 1) {
      error.value = 'Total units must be at least 1.'
      return
    }
    if (!Number.isInteger(completedUnits) || completedUnits < 0) {
      error.value = 'Units complete cannot be negative.'
      return
    }
    if (completedUnits > totalUnits) {
      error.value = 'Units complete cannot exceed total units.'
      return
    }
  }

  emit('save', {
    ...(props.task ? { id: props.task.id } : {}),
    subjectId: Number(form.subjectId),
    title,
    notes: form.notes.trim(),
    priority: form.priority,
    type: form.type,
    done: form.type === 'ONE_OFF' ? Boolean(form.done) : false,
    totalUnits: form.type === 'PROGRESS' ? Number(form.totalUnits) : null,
    completedUnits: form.type === 'PROGRESS' ? Number(form.completedUnits) : 0,
  })
}
</script>

<template>
  <BaseModal
    :open="open"
    :title="task ? 'Amend Task' : 'Log Task'"
    :subtitle="task ? `ID #${task.id} // EDIT MODE` : 'TASK LOG // CREATE MODE'"
    @close="emit('close')"
  >
    <form id="task-form" class="space-y-4" @submit.prevent="submit">
      <div class="grid gap-4 sm:grid-cols-2">
        <div>
          <label class="field-label" for="task-subject">Subject</label>
          <select id="task-subject" v-model="form.subjectId" class="field">
            <option v-for="subject in subjects" :key="subject.id" :value="subject.id">
              {{ subject.title }}
            </option>
          </select>
        </div>
        <div>
          <label class="field-label" for="task-priority">Priority</label>
          <select id="task-priority" v-model="form.priority" class="field">
            <option v-for="priority in priorities" :key="priority" :value="priority">
              {{ priority }}
            </option>
          </select>
        </div>
      </div>

      <div>
        <label class="field-label" for="task-title">Designation / Title</label>
        <input
          id="task-title"
          v-model="form.title"
          class="field"
          type="text"
          placeholder="e.g. Complete the MIT Course"
          maxlength="200"
        />
      </div>

      <div>
        <label class="field-label" for="task-notes">Field Notes</label>
        <textarea
          id="task-notes"
          v-model="form.notes"
          class="field min-h-20 resize-y"
          maxlength="4000"
          placeholder="What needs to be cleared?"
        ></textarea>
      </div>

      <div>
        <label class="field-label" for="task-mode">Mode</label>
        <select id="task-mode" v-model="form.type" class="field">
          <option v-for="type in taskTypes" :key="type" :value="type">
            {{ type.replace('_', ' ') }}
          </option>
        </select>
      </div>

      <div v-if="form.type === 'ONE_OFF'" class="flex items-center gap-2 border border-waste-600/60 bg-waste-900/50 px-3 py-3">
        <input id="task-done" v-model="form.done" type="checkbox" class="size-4 accent-signal-500" />
        <label for="task-done" class="text-xs uppercase tracking-[0.14em] text-bone-300">Already cleared</label>
      </div>

      <div v-else class="grid grid-cols-2 gap-4">
        <div>
          <label class="field-label" for="task-total">Total Units</label>
          <input
            id="task-total"
            v-model.number="form.totalUnits"
            class="field"
            type="number"
            min="1"
            step="1"
          />
        </div>
        <div>
          <label class="field-label" for="task-completed">Units Complete</label>
          <input
            id="task-completed"
            v-model.number="form.completedUnits"
            class="field"
            type="number"
            min="0"
            step="1"
          />
        </div>
      </div>

      <p v-if="error" class="border-l-2 border-rust-500 bg-rust-500/10 px-3 py-2 text-xs text-rust-400">
        ! {{ error }}
      </p>
    </form>

    <template #footer>
      <button type="button" class="btn-ghost" @click="emit('close')">Abort</button>
      <button type="submit" form="task-form" class="btn-signal">
        {{ task ? 'Save Changes' : 'Seal Record' }}
      </button>
    </template>
  </BaseModal>
</template>
