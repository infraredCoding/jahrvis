<script setup>
import { LOAN_DIRECTION_LABELS, LOAN_STATUS_LABELS } from '@/constants/finance'
import { formatMoney } from '@/utils/money'

defineProps({ loan: { type: Object, required: true } })
defineEmits(['edit', 'delete', 'payments'])
</script>

<template>
  <article class="panel group flex flex-col transition-colors duration-200 hover:border-signal-500/40">
    <div class="hazard-strip h-1 opacity-40 transition-opacity duration-200 group-hover:opacity-90"></div>
    <div class="flex flex-1 flex-col gap-4 p-5">
      <header class="flex items-start justify-between gap-3">
        <div class="min-w-0">
          <p class="panel-label">LOAN // {{ String(loan.id).padStart(4, '0') }}</p>
          <h3 class="mt-1 truncate text-base font-semibold tracking-wide text-bone-100">{{ loan.counterparty }}</h3>
          <p class="mt-1 text-[10px] uppercase tracking-[0.14em] text-bone-500">
            {{ LOAN_DIRECTION_LABELS[loan.direction] ?? loan.direction }}
          </p>
        </div>
        <span
          class="shrink-0 border px-2 py-1 text-[9px] font-semibold uppercase tracking-[0.14em]"
          :class="loan.status === 'PAID' ? 'border-moss-500/50 bg-moss-500/10 text-moss-500' : loan.status === 'CLOSED' ? 'border-waste-600 bg-waste-700/60 text-bone-400' : 'border-signal-500/50 bg-signal-500/10 text-signal-400'"
        >
          {{ LOAN_STATUS_LABELS[loan.status] ?? loan.status }}
        </span>
      </header>

      <div class="grid grid-cols-2 gap-3 border-y border-waste-600/60 py-3">
        <div>
          <p class="panel-label">Remaining</p>
          <p class="mt-1 text-sm font-semibold" :class="loan.direction === 'I_OWE' ? 'text-rust-400' : 'text-moss-500'">{{ formatMoney(loan.remainingAmount) }}</p>
        </div>
        <div>
          <p class="panel-label">Principal</p>
          <p class="mt-1 text-sm font-semibold text-bone-300">{{ formatMoney(loan.principal) }}</p>
        </div>
      </div>

      <div class="space-y-1 text-xs text-bone-500">
        <p v-if="loan.startDate"><span class="text-bone-400">Start:</span> {{ loan.startDate }}</p>
        <p v-if="loan.dueDate"><span class="text-bone-400">Due:</span> {{ loan.dueDate }}</p>
        <p v-if="loan.notes" class="line-clamp-2">{{ loan.notes }}</p>
      </div>

      <footer class="mt-auto flex gap-2 border-t border-waste-600/60 pt-4">
        <button type="button" class="btn-ghost flex-1" @click="$emit('payments', loan)">Payments</button>
        <button type="button" class="btn-ghost flex-1" @click="$emit('edit', loan)">Edit</button>
        <button type="button" class="btn-rust flex-1" @click="$emit('delete', loan)">Purge</button>
      </footer>
    </div>
  </article>
</template>
