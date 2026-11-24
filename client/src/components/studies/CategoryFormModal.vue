<script setup>
import BaseModal from '@/components/shared/BaseModal.vue'
import { reactive, ref, watch } from 'vue'

const props = defineProps({
  open: { type: Boolean, default: false },
  category: { type: Object, default: null },
})
const emit = defineEmits(['close', 'save'])

const form = reactive({ name: '' })
const error = ref('')

watch(
  () => [props.open, props.category],
  () => {
    if (!props.open) return
    form.name = props.category?.name ?? ''
    error.value = ''
  },
  { immediate: true },
)

function submit() {
  const name = form.name.trim()
  if (!name) {
    error.value = 'A category designation is required.'
    return
  }
  if (name.length > 120) {
    error.value = 'Designation must be 120 characters or fewer.'
    return
  }

  emit('save', {
    ...(props.category ? { id: props.category.id } : {}),
    name,
  })
}
</script>

<template>
  <BaseModal
    :open="open"
    :title="category ? 'Amend Category' : 'New Category'"
    :subtitle="category ? `ID #${category.id} // EDIT MODE` : 'STUDIES ARCHIVE // CREATE MODE'"
    @close="emit('close')"
  >
    <form id="category-form" class="space-y-4" @submit.prevent="submit">
      <div>
        <label class="field-label" for="category-name">Designation</label>
        <input
          id="category-name"
          v-model="form.name"
          class="field"
          type="text"
          placeholder="e.g. Computer science"
          maxlength="120"
        />
      </div>

      <p v-if="error" class="border-l-2 border-rust-500 bg-rust-500/10 px-3 py-2 text-xs text-rust-400">
        ! {{ error }}
      </p>
    </form>

    <template #footer>
      <button type="button" class="btn-ghost" @click="emit('close')">Abort</button>
      <button type="submit" form="category-form" class="btn-signal">
        {{ category ? 'Save Changes' : 'Seal Record' }}
      </button>
    </template>
  </BaseModal>
</template>
