<script setup>
import BaseModal from '@/components/shared/BaseModal.vue'
import { STUDY_STATUSES } from '@/constants/studies'
import { reactive, ref, watch } from 'vue'

const props = defineProps({
  open: { type: Boolean, default: false },
  subject: { type: Object, default: null },
  categories: { type: Array, default: () => [] },
  defaults: { type: Object, default: () => ({}) },
})
const emit = defineEmits(['close', 'save'])

const statuses = STUDY_STATUSES
const form = reactive({
  categoryId: null,
  title: '',
  description: '',
  status: 'PLANNING',
  resources: [],
})
const error = ref('')

watch(
  () => [props.open, props.subject, props.categories],
  () => {
    if (!props.open) return
    form.categoryId =
      props.subject?.categoryId ?? props.defaults?.categoryId ?? props.categories[0]?.id ?? null
    form.title = props.subject?.title ?? ''
    form.description = props.subject?.description ?? ''
    form.status = props.subject?.status ?? 'PLANNING'
    form.resources = (props.subject?.resources ?? []).map((resource) => ({
      label: resource.label ?? '',
      url: resource.url ?? '',
    }))
    if (!form.resources.length) form.resources.push({ label: '', url: '' })
    error.value = ''
  },
  { immediate: true },
)

function addResource() {
  form.resources.push({ label: '', url: '' })
}

function removeResource(index) {
  form.resources.splice(index, 1)
}

function submit() {
  const title = form.title.trim()
  if (!form.categoryId) {
    error.value = 'A category is required.'
    return
  }
  if (!title) {
    error.value = 'A subject title is required.'
    return
  }

  const resources = form.resources
    .map((resource) => ({ label: (resource.label ?? '').trim(), url: (resource.url ?? '').trim() }))
    .filter((resource) => resource.url)

  if (resources.some((resource) => !/^https?:\/\/\S+$/.test(resource.url))) {
    error.value = 'Supply links must start with http:// or https://.'
    return
  }

  emit('save', {
    ...(props.subject ? { id: props.subject.id } : {}),
    categoryId: Number(form.categoryId),
    title,
    description: form.description.trim(),
    status: form.status,
    resources,
  })
}
</script>

<template>
  <BaseModal
    :open="open"
    :title="subject ? 'Amend Subject' : 'Log Subject'"
    :subtitle="subject ? `ID #${subject.id} // EDIT MODE` : 'STUDIES ARCHIVE // CREATE MODE'"
    @close="emit('close')"
  >
    <form id="subject-form" class="space-y-4" @submit.prevent="submit">
      <div class="grid gap-4 sm:grid-cols-2">
        <div>
          <label class="field-label" for="subject-category">Category</label>
          <select id="subject-category" v-model="form.categoryId" class="field">
            <option v-for="category in categories" :key="category.id" :value="category.id">
              {{ category.name }}
            </option>
          </select>
        </div>
        <div>
          <label class="field-label" for="subject-status">Status</label>
          <select id="subject-status" v-model="form.status" class="field">
            <option v-for="status in statuses" :key="status" :value="status">
              {{ status.replace('_', ' ') }}
            </option>
          </select>
        </div>
      </div>

      <div>
        <label class="field-label" for="subject-title">Designation / Title</label>
        <input
          id="subject-title"
          v-model="form.title"
          class="field"
          type="text"
          placeholder="e.g. Distributed Systems"
          maxlength="200"
        />
      </div>

      <div>
        <label class="field-label" for="subject-description">Field Notes</label>
        <textarea
          id="subject-description"
          v-model="form.description"
          class="field min-h-20 resize-y"
          maxlength="4000"
          placeholder="What are you trying to learn?"
        ></textarea>
      </div>

      <div>
        <p class="field-label">Supply Links</p>
        <div class="space-y-2">
          <div v-for="(resource, index) in form.resources" :key="index" class="grid grid-cols-[1fr_2fr_auto] gap-2">
            <input
              v-model="resource.label"
              class="field py-1.5 text-xs"
              type="text"
              placeholder="Label"
              aria-label="Resource label"
              maxlength="120"
            />
            <input
              v-model="resource.url"
              class="field py-1.5 text-xs"
              type="url"
              placeholder="https://..."
              aria-label="Resource URL"
            />
            <button
              type="button"
              class="btn-rust px-2 py-1.5"
              :aria-label="`Remove supply link ${index + 1}`"
              @click="removeResource(index)"
            >
              ✕
            </button>
          </div>
        </div>
        <button type="button" class="btn-ghost mt-2 py-1.5" @click="addResource">+ Supply Link</button>
      </div>

      <p v-if="error" class="border-l-2 border-rust-500 bg-rust-500/10 px-3 py-2 text-xs text-rust-400">
        ! {{ error }}
      </p>
    </form>

    <template #footer>
      <button type="button" class="btn-ghost" @click="emit('close')">Abort</button>
      <button type="submit" form="subject-form" class="btn-signal">
        {{ subject ? 'Save Changes' : 'Seal Record' }}
      </button>
    </template>
  </BaseModal>
</template>
