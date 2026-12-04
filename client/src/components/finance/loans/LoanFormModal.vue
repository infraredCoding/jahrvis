<script setup>
import BaseModal from '@/components/shared/BaseModal.vue'
import { LOAN_DIRECTION_LABELS, LOAN_DIRECTIONS, LOAN_STATUS_LABELS, LOAN_STATUSES } from '@/constants/finance'
import { reactive, ref, watch } from 'vue'

const props = defineProps({
  open: { type: Boolean, default: false },
  loan: { type: Object, default: null },
})
const emit = defineEmits(['close', 'save'])

const today = () => new Date().toISOString().slice(0, 10)
const form = reactive({
  direction: 'I_OWE',
  counterparty: '',
  principal: 0,
  startDate: today(),
  dueDate: '',
  status: 'ACTIVE',
  notes: '',
})
const error = ref('')

watch(
  () => [props.open, props.loan],
  () => {
    if (!props.open) return
    form.direction = props.loan?.direction ?? 'I_OWE'
    form.counterparty = props.loan?.counterparty ?? ''
    form.principal = props.loan?.principal ?? 0
    form.startDate = props.loan?.startDate ?? today()
    form.dueDate = props.loan?.dueDate ?? ''
    form.status = props.loan?.status ?? 'ACTIVE'
    form.notes = props.loan?.notes ?? ''
    error.value = ''
  },
  { immediate: true },
)

function submit() {
  const principal = Number(form.principal)
  if (!form.counterparty.trim()) return (error.value = 'A counterparty is required.')
  if (!Number.isFinite(principal) || principal <= 0) return (error.value = 'Principal must be greater than zero.')
  emit('save', {
    ...(props.loan ? { id: props.loan.id } : {}),
    direction: form.direction,
    counterparty: form.counterparty.trim(),
    principal: Math.round(principal * 100) / 100,
    startDate: form.startDate || null,
    dueDate: form.dueDate || null,
    status: form.status,
    notes: form.notes.trim(),
  })
}
</script>

<template>
  <BaseModal
    :open="open"
    :title="loan ? 'Amend Loan' : 'New Loan'"
    :subtitle="loan ? `ID #${loan.id} // EDIT MODE` : 'FINANCE // DEBT RECORD'"
    @close="emit('close')"
  >
    <form id="finance-loan-form" class="space-y-4" @submit.prevent="submit">
      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="field-label" for="fl-dir">Direction</label>
          <select id="fl-dir" v-model="form.direction" class="field">
            <option v-for="d in LOAN_DIRECTIONS" :key="d" :value="d">{{ LOAN_DIRECTION_LABELS[d] }}</option>
          </select>
        </div>
        <div>
          <label class="field-label" for="fl-status">Status</label>
          <select id="fl-status" v-model="form.status" class="field">
            <option v-for="s in LOAN_STATUSES" :key="s" :value="s">{{ LOAN_STATUS_LABELS[s] }}</option>
          </select>
        </div>
      </div>
      <div>
        <label class="field-label" for="fl-counterparty">Counterparty</label>
        <input id="fl-counterparty" v-model="form.counterparty" class="field" type="text" maxlength="120" />
      </div>
      <div class="grid grid-cols-3 gap-4">
        <div>
          <label class="field-label" for="fl-principal">Principal (৳)</label>
          <input id="fl-principal" v-model.number="form.principal" class="field" type="number" min="0.01" step="0.01" />
        </div>
        <div>
          <label class="field-label" for="fl-start">Start Date</label>
          <input id="fl-start" v-model="form.startDate" class="field" type="date" />
        </div>
        <div>
          <label class="field-label" for="fl-due">Due Date</label>
          <input id="fl-due" v-model="form.dueDate" class="field" type="date" />
        </div>
      </div>
      <div>
        <label class="field-label" for="fl-notes">Notes (Optional)</label>
        <textarea id="fl-notes" v-model="form.notes" class="field min-h-20" maxlength="2000"></textarea>
      </div>
      <p v-if="error" class="border-l-2 border-rust-500 bg-rust-500/10 px-3 py-2 text-xs text-rust-400">! {{ error }}</p>
    </form>
    <template #footer>
      <button type="button" class="btn-ghost" @click="emit('close')">Abort</button>
      <button type="submit" form="finance-loan-form" class="btn-signal">{{ loan ? 'Save Changes' : 'Log Loan' }}</button>
    </template>
  </BaseModal>
</template>
