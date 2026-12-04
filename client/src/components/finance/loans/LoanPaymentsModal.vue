<script setup>
import BaseModal from '@/components/shared/BaseModal.vue'
import { formatMoney } from '@/utils/money'
import { reactive, ref, watch } from 'vue'

const props = defineProps({
  open: { type: Boolean, default: false },
  loan: { type: Object, default: null },
  payments: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
})
const emit = defineEmits(['close', 'add', 'delete'])

const today = () => new Date().toISOString().slice(0, 10)
const form = reactive({ date: today(), amount: 0, note: '' })
const error = ref('')

watch(
  () => props.open,
  (open) => {
    if (!open) return
    form.date = today()
    form.amount = 0
    form.note = ''
    error.value = ''
  },
)

function submit() {
  const amount = Number(form.amount)
  if (!form.date) return (error.value = 'A payment date is required.')
  if (!Number.isFinite(amount) || amount <= 0) return (error.value = 'Payment amount must be greater than zero.')
  const remaining = Number(props.loan?.remainingAmount) || 0
  if (amount > remaining) return (error.value = 'Payment cannot exceed remaining amount.')
  emit('add', { date: form.date, amount: Math.round(amount * 100) / 100, note: form.note.trim() })
  form.amount = 0
  form.note = ''
  error.value = ''
}
</script>

<template>
  <BaseModal
    :open="open"
    :title="loan ? `Payments // ${loan.counterparty}` : 'Payments'"
    subtitle="FINANCE // LOAN PAYMENT HISTORY"
    @close="emit('close')"
  >
    <div class="space-y-4">
      <div v-if="loan" class="border border-waste-600/70 bg-waste-950/40 px-3 py-2 text-xs text-bone-400">
        Remaining: <span class="font-semibold text-signal-400">{{ formatMoney(loan.remainingAmount) }}</span>
        <span class="mx-2 text-bone-600">|</span>
        Principal: {{ formatMoney(loan.principal) }}
      </div>

      <form class="grid gap-3 border border-waste-600/60 p-3 sm:grid-cols-[1fr_1fr_1.5fr_auto]" @submit.prevent="submit">
        <div>
          <label class="field-label" for="lp-date">Date</label>
          <input id="lp-date" v-model="form.date" class="field py-1.5 text-xs" type="date" />
        </div>
        <div>
          <label class="field-label" for="lp-amount">Amount (৳)</label>
          <input id="lp-amount" v-model.number="form.amount" class="field py-1.5 text-xs" type="number" min="0.01" step="0.01" />
        </div>
        <div>
          <label class="field-label" for="lp-note">Note</label>
          <input id="lp-note" v-model="form.note" class="field py-1.5 text-xs" type="text" maxlength="2000" />
        </div>
        <div class="flex items-end">
          <button type="submit" class="btn-signal w-full py-1.5">Add</button>
        </div>
      </form>
      <p v-if="error" class="border-l-2 border-rust-500 bg-rust-500/10 px-3 py-2 text-xs text-rust-400">! {{ error }}</p>

      <div v-if="loading" class="text-xs uppercase tracking-[0.2em] text-bone-500">Loading payments...</div>
      <div v-else-if="payments.length === 0" class="text-sm text-bone-500">No payments recorded.</div>
      <ul v-else class="space-y-2">
        <li v-for="p in payments" :key="p.id" class="flex items-center justify-between gap-3 border border-waste-600/60 bg-waste-950/30 px-3 py-2">
          <div class="min-w-0 text-xs text-bone-400">
            <span class="text-bone-200">{{ p.date }}</span>
            <span class="mx-2 text-bone-600">|</span>
            <span class="font-semibold text-signal-400">{{ formatMoney(p.amount) }}</span>
            <span v-if="p.note" class="ml-2 text-bone-500">{{ p.note }}</span>
          </div>
          <button type="button" class="btn-rust px-2 py-1 text-[10px]" @click="emit('delete', p)">Delete</button>
        </li>
      </ul>
    </div>
    <template #footer>
      <button type="button" class="btn-ghost" @click="emit('close')">Close</button>
    </template>
  </BaseModal>
</template>
