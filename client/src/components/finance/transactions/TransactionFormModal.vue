<script setup>
import BaseModal from '@/components/shared/BaseModal.vue'
import { TRANSACTION_TYPE_LABELS, TRANSACTION_TYPES } from '@/constants/finance'
import { computed, reactive, ref, watch } from 'vue'

const props = defineProps({
  open: { type: Boolean, default: false },
  transaction: { type: Object, default: null },
  accounts: { type: Array, default: () => [] },
  categories: { type: Array, default: () => [] },
})
const emit = defineEmits(['close', 'save'])

const today = () => new Date().toISOString().slice(0, 10)
const form = reactive({
  date: today(),
  type: 'EXPENSE',
  amount: 0,
  accountId: '',
  toAccountId: '',
  categoryId: '',
  note: '',
})
const error = ref('')

const selectableAccounts = computed(() => props.accounts.filter((a) => !a.archived || a.id === props.transaction?.accountId || a.id === props.transaction?.toAccountId))
const selectableCategories = computed(() =>
  props.categories.filter((c) => {
    if (c.archived && c.id !== props.transaction?.categoryId) return false
    if (form.type === 'INCOME') return c.kind === 'INCOME' || c.kind === 'BOTH'
    if (form.type === 'EXPENSE') return c.kind === 'EXPENSE' || c.kind === 'BOTH'
    return false
  }),
)

watch(
  () => [props.open, props.transaction],
  () => {
    if (!props.open) return
    form.date = props.transaction?.date ?? today()
    form.type = props.transaction?.type ?? 'EXPENSE'
    form.amount = props.transaction?.amount ?? 0
    form.accountId = props.transaction?.accountId ?? selectableAccounts.value[0]?.id ?? ''
    form.toAccountId = props.transaction?.toAccountId ?? ''
    form.categoryId = props.transaction?.categoryId ?? ''
    form.note = props.transaction?.note ?? ''
    error.value = ''
  },
  { immediate: true },
)

watch(
  () => form.type,
  (type) => {
    if (type === 'TRANSFER') form.categoryId = ''
    else form.toAccountId = ''
  },
)

function submit() {
  const amount = Number(form.amount)
  if (!form.date) return (error.value = 'A transaction date is required.')
  if (!Number.isFinite(amount) || amount <= 0) return (error.value = 'Amount must be greater than zero.')
  if (!form.accountId) return (error.value = 'An account is required.')
  if (form.type === 'TRANSFER') {
    if (!form.toAccountId) return (error.value = 'A destination account is required.')
    if (String(form.accountId) === String(form.toAccountId)) return (error.value = 'Source and destination must differ.')
  } else if (!form.categoryId) {
    return (error.value = 'A category is required.')
  }

  emit('save', {
    ...(props.transaction ? { id: props.transaction.id } : {}),
    date: form.date,
    type: form.type,
    amount: Math.round(amount * 100) / 100,
    accountId: Number(form.accountId),
    toAccountId: form.type === 'TRANSFER' ? Number(form.toAccountId) : null,
    categoryId: form.type === 'TRANSFER' ? null : Number(form.categoryId),
    note: form.note.trim(),
  })
}
</script>

<template>
  <BaseModal
    :open="open"
    :title="transaction ? 'Amend Transaction' : 'New Transaction'"
    :subtitle="transaction ? `ID #${transaction.id} // EDIT MODE` : 'FINANCE // LEDGER ENTRY'"
    @close="emit('close')"
  >
    <form id="finance-tx-form" class="space-y-4" @submit.prevent="submit">
      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="field-label" for="ft-type">Type</label>
          <select id="ft-type" v-model="form.type" class="field">
            <option v-for="t in TRANSACTION_TYPES" :key="t" :value="t">{{ TRANSACTION_TYPE_LABELS[t] }}</option>
          </select>
        </div>
        <div>
          <label class="field-label" for="ft-date">Date</label>
          <input id="ft-date" v-model="form.date" class="field" type="date" />
        </div>
      </div>
      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="field-label" for="ft-account">{{ form.type === 'TRANSFER' ? 'From Account' : 'Account' }}</label>
          <select id="ft-account" v-model="form.accountId" class="field">
            <option value="" disabled>Select account</option>
            <option v-for="a in selectableAccounts" :key="a.id" :value="a.id">{{ a.name }}</option>
          </select>
        </div>
        <div>
          <label class="field-label" for="ft-amount">Amount (৳)</label>
          <input id="ft-amount" v-model.number="form.amount" class="field" type="number" min="0.01" step="0.01" />
        </div>
      </div>
      <div v-if="form.type === 'TRANSFER'">
        <label class="field-label" for="ft-to">To Account</label>
        <select id="ft-to" v-model="form.toAccountId" class="field">
          <option value="" disabled>Select destination</option>
          <option v-for="a in selectableAccounts" :key="a.id" :value="a.id" :disabled="String(a.id) === String(form.accountId)">
            {{ a.name }}
          </option>
        </select>
      </div>
      <div v-else>
        <label class="field-label" for="ft-cat">Category</label>
        <select id="ft-cat" v-model="form.categoryId" class="field">
          <option value="" disabled>Select category</option>
          <option v-for="c in selectableCategories" :key="c.id" :value="c.id">{{ c.name }}</option>
        </select>
      </div>
      <div>
        <label class="field-label" for="ft-note">Note (Optional)</label>
        <input id="ft-note" v-model="form.note" class="field" type="text" maxlength="2000" />
      </div>
      <p v-if="error" class="border-l-2 border-rust-500 bg-rust-500/10 px-3 py-2 text-xs text-rust-400">! {{ error }}</p>
    </form>
    <template #footer>
      <button type="button" class="btn-ghost" @click="emit('close')">Abort</button>
      <button type="submit" form="finance-tx-form" class="btn-signal">{{ transaction ? 'Save Changes' : 'Log Transaction' }}</button>
    </template>
  </BaseModal>
</template>
