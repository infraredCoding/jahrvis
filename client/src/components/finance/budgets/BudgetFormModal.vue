<script setup>
import BaseModal from '@/components/shared/BaseModal.vue'
import { BUDGET_PERIOD_LABELS, BUDGET_PERIOD_TYPES } from '@/constants/finance'
import { reactive, ref, watch } from 'vue'

const props = defineProps({
  open: { type: Boolean, default: false },
  budget: { type: Object, default: null },
})
const emit = defineEmits(['close', 'save'])

const defaultName = (periodType) => (periodType === 'WEEKLY' ? 'Weekly Budget' : 'Monthly Budget')

const form = reactive({
  name: defaultName('MONTHLY'),
  periodType: 'MONTHLY',
  limitAmount: 0,
  carryForwardEnabled: false,
  notes: '',
})
const error = ref('')

watch(
  () => [props.open, props.budget],
  () => {
    if (!props.open) return
    form.periodType = props.budget?.periodType ?? 'MONTHLY'
    form.name = props.budget?.name ?? defaultName(form.periodType)
    form.limitAmount = props.budget?.limitAmount ?? 0
    form.carryForwardEnabled = props.budget?.carryForwardEnabled ?? false
    form.notes = props.budget?.notes ?? ''
    error.value = ''
  },
  { immediate: true },
)

watch(
  () => form.periodType,
  (type, previous) => {
    if (type === 'WEEKLY') form.carryForwardEnabled = false
    if (!props.budget && (!form.name || form.name === defaultName(previous))) {
      form.name = defaultName(type)
    }
  },
)

function submit() {
  const name = form.name.trim()
  const limitAmount = Number(form.limitAmount)
  if (!name) return (error.value = 'A budget name is required.')
  if (!Number.isFinite(limitAmount) || limitAmount < 0) return (error.value = 'Limit amount cannot be negative.')

  emit('save', {
    ...(props.budget ? { id: props.budget.id } : {}),
    name,
    periodType: form.periodType,
    limitAmount: Math.round(limitAmount * 100) / 100,
    carryForwardEnabled: form.periodType === 'MONTHLY' ? form.carryForwardEnabled : false,
    notes: form.notes.trim(),
  })
}
</script>

<template>
  <BaseModal
    :open="open"
    :title="budget ? 'Amend Budget' : 'New Budget'"
    :subtitle="budget ? `ID #${budget.id} // EDIT MODE` : 'FINANCE // SPENDING LIMIT'"
    @close="emit('close')"
  >
    <form id="finance-budget-form" class="space-y-4" @submit.prevent="submit">
      <div>
        <label class="field-label" for="fb-name">Budget Name</label>
        <input id="fb-name" v-model="form.name" class="field" type="text" maxlength="120" placeholder="Monthly Budget" />
      </div>
      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="field-label" for="fb-period">Period</label>
          <select id="fb-period" v-model="form.periodType" class="field">
            <option v-for="p in BUDGET_PERIOD_TYPES" :key="p" :value="p">{{ BUDGET_PERIOD_LABELS[p] }}</option>
          </select>
        </div>
        <div>
          <label class="field-label" for="fb-limit">Limit Amount (৳)</label>
          <input id="fb-limit" v-model.number="form.limitAmount" class="field" type="number" min="0" step="0.01" />
        </div>
      </div>
      <p class="text-[10px] uppercase tracking-[0.14em] text-bone-500">This limit applies to every expense transaction in each period.</p>
      <label class="flex cursor-pointer items-center gap-2 text-xs text-bone-300" :class="form.periodType === 'WEEKLY' ? 'opacity-50' : ''">
        <input v-model="form.carryForwardEnabled" type="checkbox" class="size-4 accent-signal-500" :disabled="form.periodType === 'WEEKLY'" />
        Enable carry-forward for this monthly budget
      </label>
      <p class="text-[10px] uppercase tracking-[0.14em] text-bone-500">Carry-forward applies to monthly budgets only.</p>
      <div>
        <label class="field-label" for="fb-notes">Notes (Optional)</label>
        <textarea id="fb-notes" v-model="form.notes" class="field min-h-20" maxlength="2000"></textarea>
      </div>
      <p v-if="error" class="border-l-2 border-rust-500 bg-rust-500/10 px-3 py-2 text-xs text-rust-400">! {{ error }}</p>
    </form>
    <template #footer>
      <button type="button" class="btn-ghost" @click="emit('close')">Abort</button>
      <button type="submit" form="finance-budget-form" class="btn-signal">{{ budget ? 'Save Changes' : 'Log Budget' }}</button>
    </template>
  </BaseModal>
</template>
