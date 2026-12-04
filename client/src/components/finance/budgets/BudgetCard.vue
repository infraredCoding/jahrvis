<script setup>
import { BUDGET_PERIOD_LABELS } from '@/constants/finance'
import { formatMoney } from '@/utils/money'
import { computed } from 'vue'

const props = defineProps({ budget: { type: Object, required: true } })
defineEmits(['edit', 'delete', 'carry-forward'])

const spent = computed(() => Number(props.budget.spent) || 0)
const effectiveLimit = computed(() => Number(props.budget.effectiveLimit) || 0)
const progress = computed(() => (effectiveLimit.value > 0 ? Math.min(100, Math.round((spent.value / effectiveLimit.value) * 100)) : 0))
const overspent = computed(() => (Number(props.budget.overspent) || 0) > 0)
</script>

<template>
  <article class="panel group flex flex-col transition-colors duration-200 hover:border-signal-500/40">
    <div class="hazard-strip h-1 opacity-40 transition-opacity duration-200 group-hover:opacity-90"></div>
    <div class="flex flex-1 flex-col gap-4 p-5">
      <header class="flex items-start justify-between gap-3">
        <div class="min-w-0">
          <p class="panel-label">BUDGET // {{ String(budget.id).padStart(4, '0') }}</p>
          <h3 class="mt-1 truncate text-base font-semibold tracking-wide text-bone-100">{{ budget.name || 'Budget' }}</h3>
          <p class="mt-1 text-[10px] uppercase tracking-[0.14em] text-bone-500">
            {{ BUDGET_PERIOD_LABELS[budget.periodType] ?? budget.periodType }} // {{ budget.periodStart }}
          </p>
        </div>
        <span
          class="shrink-0 border px-2 py-1 text-[9px] font-semibold uppercase tracking-[0.14em]"
          :class="overspent ? 'border-rust-500/50 bg-rust-500/10 text-rust-400' : 'border-moss-500/50 bg-moss-500/10 text-moss-500'"
        >
          {{ overspent ? 'Overspent' : 'On Track' }}
        </span>
      </header>

      <div>
        <div class="flex items-end justify-between gap-2 text-xs text-bone-500">
          <span>Spent {{ formatMoney(spent) }}</span>
          <span>Limit {{ formatMoney(effectiveLimit) }}</span>
        </div>
        <div class="mt-2 h-2 w-full overflow-hidden border border-waste-600 bg-waste-950" role="progressbar" :aria-valuenow="progress" aria-valuemin="0" aria-valuemax="100">
          <div class="h-full transition-[width] duration-300" :class="overspent ? 'bg-rust-500' : progress >= 80 ? 'bg-signal-500' : 'bg-moss-500'" :style="{ width: `${progress}%` }"></div>
        </div>
        <div class="mt-2 flex flex-wrap gap-2 text-[10px] uppercase tracking-[0.14em] text-bone-500">
          <span>Remaining: <span :class="overspent ? 'text-rust-400' : 'text-bone-300'">{{ formatMoney(budget.remaining) }}</span></span>
          <span v-if="Number(budget.carriedOverAdjustment)" class="text-signal-400">Carry-in {{ formatMoney(budget.carriedOverAdjustment) }}</span>
          <span v-if="budget.carryForwardEnabled" class="text-moss-500">Carry-forward enabled</span>
        </div>
      </div>

      <footer class="mt-auto flex flex-wrap gap-2 border-t border-waste-600/60 pt-4">
        <button v-if="budget.canCarryForward" type="button" class="btn-signal flex-1" @click="$emit('carry-forward', budget)">Balance Next Month</button>
        <button type="button" class="btn-ghost flex-1" @click="$emit('edit', budget)">Edit</button>
        <button type="button" class="btn-rust flex-1" @click="$emit('delete', budget)">Purge</button>
      </footer>
    </div>
  </article>
</template>
