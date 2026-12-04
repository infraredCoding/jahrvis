<script setup>
import { ACCOUNT_TYPE_LABELS } from '@/constants/finance'
import { formatMoney } from '@/utils/money'

defineProps({ account: { type: Object, required: true } })
defineEmits(['edit', 'delete'])
</script>

<template>
  <article class="panel group flex flex-col transition-colors duration-200 hover:border-signal-500/40">
    <div class="hazard-strip h-1 opacity-40 transition-opacity duration-200 group-hover:opacity-90"></div>
    <div class="flex flex-1 flex-col gap-4 p-5">
      <header class="flex items-start justify-between gap-3">
        <div class="min-w-0">
          <p class="panel-label">ACCOUNT // {{ String(account.id).padStart(4, '0') }}</p>
          <h3 class="mt-1 truncate text-base font-semibold tracking-wide text-bone-100" :title="account.name">
            {{ account.name }}
          </h3>
          <p class="mt-1 text-[10px] uppercase tracking-[0.14em] text-bone-500">
            {{ ACCOUNT_TYPE_LABELS[account.type] ?? account.type }}
            <span v-if="account.institution"> // {{ account.institution }}</span>
          </p>
        </div>
        <span
          class="shrink-0 border px-2 py-1 text-[9px] font-semibold uppercase tracking-[0.14em]"
          :class="account.archived ? 'border-waste-600 bg-waste-700/60 text-bone-500' : 'border-moss-500/50 bg-moss-500/10 text-moss-500'"
        >
          {{ account.archived ? 'Archived' : 'Active' }}
        </span>
      </header>

      <div class="grid grid-cols-2 gap-3 border-y border-waste-600/60 py-3">
        <div>
          <p class="panel-label">Current Balance</p>
          <p class="mt-1 text-sm font-semibold" :class="(Number(account.currentBalance) || 0) < 0 ? 'text-rust-400' : 'text-signal-400'">
            {{ formatMoney(account.currentBalance) }}
          </p>
        </div>
        <div>
          <p class="panel-label">Starting Balance</p>
          <p class="mt-1 text-sm font-semibold text-bone-300">{{ formatMoney(account.startingBalance) }}</p>
        </div>
      </div>

      <div class="space-y-1 text-xs text-bone-500">
        <p v-if="account.accountNumber"><span class="text-bone-400">Acct #:</span> {{ account.accountNumber }}</p>
        <p v-if="account.notes" class="line-clamp-2">{{ account.notes }}</p>
      </div>

      <footer class="mt-auto flex gap-2 border-t border-waste-600/60 pt-4">
        <button type="button" class="btn-ghost flex-1" @click="$emit('edit', account)">Edit</button>
        <button type="button" class="btn-rust flex-1" @click="$emit('delete', account)">Purge</button>
      </footer>
    </div>
  </article>
</template>
