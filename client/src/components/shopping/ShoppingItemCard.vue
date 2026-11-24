<script setup>
import { isCleared } from '@/stores/shopping'
import { formatMoney } from '@/utils/money'
import { computed, ref, watch } from 'vue'
import GenericItemImage from './GenericItemImage.vue'

const props = defineProps({
  item: { type: Object, required: true },
})
const emit = defineEmits(['edit', 'delete', 'saved', 'bought'])

const priorityStyles = {
  LOW: 'border-waste-600 bg-waste-700/60 text-bone-300',
  MEDIUM: 'border-signal-500/50 bg-signal-500/10 text-signal-400',
  HIGH: 'border-rust-500/50 bg-rust-500/10 text-rust-400',
}

const imageFailed = ref(false)

watch(
  () => props.item.imageUrl,
  () => {
    imageFailed.value = false
  },
)

const showImage = computed(() => Boolean(props.item.imageUrl) && !imageFailed.value)

const savedInput = ref(props.item.savedAmount ?? 0)

watch(
  () => props.item.savedAmount,
  (value) => {
    savedInput.value = value
  },
)

const cleared = computed(() => isCleared(props.item))

const status = computed(() => {
  if (props.item.bought) return 'ACQUIRED'
  return cleared.value ? 'CLEARED' : 'SAVING'
})

const statusStyle = computed(() => {
  if (props.item.bought) return 'border-moss-500/50 bg-moss-500/10 text-moss-500'
  if (cleared.value) return 'border-signal-500/50 bg-signal-500/10 text-signal-400'
  return 'border-waste-600 bg-waste-700/60 text-bone-300'
})

const progress = computed(() => {
  const eligibility = Number(props.item.eligibility) || 0
  const saved = Math.max(0, Number(props.item.savedAmount) || 0)
  return eligibility > 0 ? Math.min(100, Math.round((saved / eligibility) * 100)) : 0
})

const barColor = computed(() => {
  if (props.item.bought || cleared.value) return 'bg-moss-500'
  if (progress.value >= 50) return 'bg-signal-500'
  return 'bg-rust-500'
})

function logSavings() {
  let value = Number(savedInput.value)
  if (!Number.isFinite(value) || value < 0) value = 0
  value = Math.round(value * 100) / 100

  savedInput.value = value
  if (value !== (Number(props.item.savedAmount) || 0)) {
    emit('saved', { item: props.item, savedAmount: value })
  }
}
</script>

<template>
  <article class="panel group flex flex-col transition-colors duration-200 hover:border-signal-500/40">
    <div class="hazard-strip h-1 opacity-40 transition-opacity duration-200 group-hover:opacity-90"></div>

    <div class="relative h-36 overflow-hidden border-b border-waste-600/60 bg-waste-950">
      <img
        v-if="showImage"
        :src="item.imageUrl"
        :alt="item.title"
        class="size-full object-cover"
        @error="imageFailed = true"
      />
      <GenericItemImage v-else />
      <span
        class="absolute bottom-2 right-2 border border-waste-600 bg-waste-950/85 px-2 py-0.5 text-[9px] font-semibold uppercase tracking-[0.14em] text-bone-500"
      >
        {{ showImage ? 'Image / Linked' : 'Image / Generic' }}
      </span>
    </div>

    <div class="flex flex-1 flex-col gap-4 p-5">
      <header class="flex items-start justify-between gap-3">
        <div class="min-w-0">
          <p class="panel-label">TARGET // {{ String(item.id).padStart(4, '0') }}</p>
          <h3 class="mt-1 truncate text-base font-semibold tracking-wide text-bone-100" :title="item.title">
            {{ item.title }}
          </h3>
        </div>
        <span
          class="shrink-0 border px-2 py-1 text-[9px] font-semibold uppercase tracking-[0.14em]"
          :class="priorityStyles[item.priority] ?? priorityStyles.MEDIUM"
        >
          {{ (item.priority ?? 'MEDIUM').replace('_', ' ') }}
        </span>
      </header>

      <div class="grid grid-cols-2 gap-3 border-y border-waste-600/60 py-3">
        <div>
          <p class="panel-label">Cost</p>
          <p class="mt-1 text-sm font-semibold text-rust-400">{{ formatMoney(item.cost) }}</p>
        </div>
        <div>
          <p class="panel-label">Eligibility Gate</p>
          <p class="mt-1 text-sm font-semibold text-signal-400">{{ formatMoney(item.eligibility) }}</p>
        </div>
      </div>

      <div>
        <div class="flex items-end justify-between gap-2">
          <div class="flex items-center gap-2">
            <span class="panel-label">Capital Secured</span>
            <span
              class="border px-1.5 py-0.5 text-[9px] font-semibold uppercase tracking-[0.12em]"
              :class="statusStyle"
            >
              {{ status }}
            </span>
          </div>
          <span class="text-sm font-semibold text-bone-100">{{ progress }}%</span>
        </div>

        <div
          class="mt-2 h-2 w-full overflow-hidden border border-waste-600 bg-waste-950"
          role="progressbar"
          :aria-valuenow="progress"
          aria-valuemin="0"
          aria-valuemax="100"
          :aria-label="`Saved toward eligibility for ${item.title}`"
        >
          <div
            class="h-full transition-[width] duration-300"
            :class="barColor"
            :style="{ width: `${progress}%` }"
          ></div>
        </div>

        <p class="mt-2 text-xs text-bone-500">
          <span class="text-bone-300">{{ formatMoney(item.savedAmount) }}</span>
          /
          {{ formatMoney(item.eligibility) }} stashed
        </p>
      </div>

      <form class="flex items-end gap-2" @submit.prevent="logSavings">
        <div class="min-w-0 flex-1">
          <label class="field-label" :for="`savings-${item.id}`">Log Savings</label>
          <input
            :id="`savings-${item.id}`"
            v-model.number="savedInput"
            class="field py-1.5 text-xs"
            type="number"
            min="0"
            step="0.01"
          />
        </div>
        <button type="submit" class="btn-ghost py-1.5">Log</button>
      </form>

      <footer class="mt-auto flex gap-2 border-t border-waste-600/60 pt-4">
        <button
          type="button"
          class="btn-ghost flex-1 px-2"
          :class="item.bought ? 'border-moss-500/60 text-moss-500' : ''"
          @click="emit('bought', { item, bought: !item.bought })"
        >
          {{ item.bought ? 'Unbuy' : 'Bought' }}
        </button>
        <button type="button" class="btn-ghost flex-1" @click="emit('edit', item)">Edit</button>
        <button type="button" class="btn-rust flex-1" @click="emit('delete', item)">Purge</button>
      </footer>
    </div>
  </article>
</template>
