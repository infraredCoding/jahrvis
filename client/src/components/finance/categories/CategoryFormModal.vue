<script setup>
import BaseModal from '@/components/shared/BaseModal.vue'
import { CATEGORY_KIND_LABELS, CATEGORY_KINDS } from '@/constants/finance'
import { reactive, ref, watch } from 'vue'

const props = defineProps({
  open: { type: Boolean, default: false },
  category: { type: Object, default: null },
})
const emit = defineEmits(['close', 'save'])

const form = reactive({ name: '', kind: 'EXPENSE', archived: false })
const error = ref('')

watch(
  () => [props.open, props.category],
  () => {
    if (!props.open) return
    form.name = props.category?.name ?? ''
    form.kind = props.category?.kind ?? 'EXPENSE'
    form.archived = props.category?.archived ?? false
    error.value = ''
  },
  { immediate: true },
)

function submit() {
  const name = form.name.trim()
  if (!name) return (error.value = 'A category name is required.')
  emit('save', {
    ...(props.category ? { id: props.category.id } : {}),
    name,
    kind: form.kind,
    archived: form.archived,
  })
}
</script>

<template>
  <BaseModal
    :open="open"
    :title="category ? 'Amend Category' : 'New Category'"
    :subtitle="category ? `ID #${category.id} // EDIT MODE` : 'FINANCE // CATEGORY REGISTRY'"
    @close="emit('close')"
  >
    <form id="finance-category-form" class="space-y-4" @submit.prevent="submit">
      <div>
        <label class="field-label" for="fc-name">Category Name</label>
        <input id="fc-name" v-model="form.name" class="field" type="text" maxlength="120" />
      </div>
      <div>
        <label class="field-label" for="fc-kind">Kind</label>
        <select id="fc-kind" v-model="form.kind" class="field">
          <option v-for="k in CATEGORY_KINDS" :key="k" :value="k">{{ CATEGORY_KIND_LABELS[k] }}</option>
        </select>
      </div>
      <label class="flex cursor-pointer items-center gap-2 text-xs text-bone-300">
        <input v-model="form.archived" type="checkbox" class="size-4 accent-signal-500" />
        Archive this category
      </label>
      <p v-if="error" class="border-l-2 border-rust-500 bg-rust-500/10 px-3 py-2 text-xs text-rust-400">! {{ error }}</p>
    </form>
    <template #footer>
      <button type="button" class="btn-ghost" @click="emit('close')">Abort</button>
      <button type="submit" form="finance-category-form" class="btn-signal">{{ category ? 'Save Changes' : 'Log Category' }}</button>
    </template>
  </BaseModal>
</template>
