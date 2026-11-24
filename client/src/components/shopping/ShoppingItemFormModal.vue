<script setup>
import BaseModal from '@/components/shared/BaseModal.vue'
import { SHOPPING_PRIORITIES } from '@/constants/shopping'
import { reactive, ref, watch } from 'vue'

const props = defineProps({
  open: { type: Boolean, default: false },
  item: { type: Object, default: null },
})
const emit = defineEmits(['close', 'save'])

const form = reactive({
  imageUrl: '',
  title: '',
  priority: 'MEDIUM',
  cost: 0,
  eligibility: 0,
  savedAmount: 0,
  bought: false,
})
const error = ref('')

watch(
  () => [props.open, props.item],
  () => {
    if (!props.open) return
    form.imageUrl = props.item?.imageUrl ?? ''
    form.title = props.item?.title ?? ''
    form.priority = props.item?.priority ?? 'MEDIUM'
    form.cost = props.item?.cost ?? 0
    form.eligibility = props.item?.eligibility ?? 0
    form.savedAmount = props.item?.savedAmount ?? 0
    form.bought = props.item?.bought ?? false
    error.value = ''
  },
  { immediate: true },
)

function money(value) {
  return Math.round(value * 100) / 100
}

function submit() {
  const title = form.title.trim()
  const imageUrl = form.imageUrl.trim()
  const cost = Number(form.cost)
  const eligibility = Number(form.eligibility)
  const savedAmount = Number(form.savedAmount)

  if (!title) {
    error.value = 'A target designation is required.'
    return
  }
  if (imageUrl.length > 2048) {
    error.value = 'Image URL must be 2048 characters or fewer.'
    return
  }
  if (!Number.isFinite(cost) || cost <= 0) {
    error.value = 'Cost must be greater than zero.'
    return
  }
  if (!Number.isFinite(eligibility) || eligibility <= 0) {
    error.value = 'Eligibility must be greater than zero.'
    return
  }
  if (eligibility < cost) {
    error.value = 'Eligibility must be at least the item cost.'
    return
  }
  if (!Number.isFinite(savedAmount) || savedAmount < 0) {
    error.value = 'Saved amount cannot be negative.'
    return
  }

  emit('save', {
    ...(props.item ? { id: props.item.id } : {}),
    title,
    imageUrl,
    priority: form.priority,
    cost: money(cost),
    eligibility: money(eligibility),
    savedAmount: money(savedAmount),
    bought: form.bought,
  })
}
</script>

<template>
  <BaseModal
    :open="open"
    :title="item ? 'Amend Target' : 'New Target'"
    :subtitle="item ? `ID #${item.id} // EDIT MODE` : 'SUPPLY LIST // CREATE MODE'"
    @close="emit('close')"
  >
    <form id="shopping-form" class="space-y-4" @submit.prevent="submit">
      <div>
        <label class="field-label" for="shopping-title">Designation / Title</label>
        <input
          id="shopping-title"
          v-model="form.title"
          class="field"
          type="text"
          placeholder="e.g. Mac Mini M4"
          maxlength="200"
        />
      </div>

      <div>
        <label class="field-label" for="shopping-image">Image URL (Optional)</label>
        <input
          id="shopping-image"
          v-model="form.imageUrl"
          class="field"
          type="text"
          placeholder="https://... — leave blank for generic signal"
          maxlength="2048"
        />
      </div>

      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="field-label" for="shopping-cost">Cost (৳)</label>
          <input
            id="shopping-cost"
            v-model.number="form.cost"
            class="field"
            type="number"
            min="0.01"
            step="0.01"
          />
        </div>
        <div>
          <label class="field-label" for="shopping-eligibility">Eligibility Gate (৳)</label>
          <input
            id="shopping-eligibility"
            v-model.number="form.eligibility"
            class="field"
            type="number"
            min="0.01"
            step="0.01"
          />
        </div>
      </div>

      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="field-label" for="shopping-saved">Capital Secured (৳)</label>
          <input
            id="shopping-saved"
            v-model.number="form.savedAmount"
            class="field"
            type="number"
            min="0"
            step="0.01"
          />
        </div>
        <div>
          <label class="field-label" for="shopping-priority">Priority</label>
          <select id="shopping-priority" v-model="form.priority" class="field">
            <option v-for="priority in SHOPPING_PRIORITIES" :key="priority" :value="priority">
              {{ priority }}
            </option>
          </select>
        </div>
      </div>

      <label class="flex cursor-pointer items-center gap-2 text-xs text-bone-300">
        <input v-model="form.bought" type="checkbox" class="size-4 accent-signal-500" />
        Target acquired / already bought
      </label>

      <p v-if="error" class="border-l-2 border-rust-500 bg-rust-500/10 px-3 py-2 text-xs text-rust-400">
        ! {{ error }}
      </p>
    </form>

    <template #footer>
      <button type="button" class="btn-ghost" @click="emit('close')">Abort</button>
      <button type="submit" form="shopping-form" class="btn-signal">
        {{ item ? 'Save Changes' : 'Log Target' }}
      </button>
    </template>
  </BaseModal>
</template>
