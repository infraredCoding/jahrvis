<script setup>
import BaseModal from '@/components/shared/BaseModal.vue'
import { ACCOUNT_TYPE_LABELS, ACCOUNT_TYPES } from '@/constants/finance'
import { reactive, ref, watch } from 'vue'

const props = defineProps({
  open: { type: Boolean, default: false },
  account: { type: Object, default: null },
})
const emit = defineEmits(['close', 'save'])

const form = reactive({
  name: '',
  type: 'BANK',
  institution: '',
  accountNumber: '',
  startingBalance: 0,
  notes: '',
  archived: false,
})
const error = ref('')

watch(
  () => [props.open, props.account],
  () => {
    if (!props.open) return
    form.name = props.account?.name ?? ''
    form.type = props.account?.type ?? 'BANK'
    form.institution = props.account?.institution ?? ''
    form.accountNumber = props.account?.accountNumber ?? ''
    form.startingBalance = props.account?.startingBalance ?? 0
    form.notes = props.account?.notes ?? ''
    form.archived = props.account?.archived ?? false
    error.value = ''
  },
  { immediate: true },
)

function submit() {
  const name = form.name.trim()
  const startingBalance = Number(form.startingBalance)
  if (!name) return (error.value = 'An account name is required.')
  if (!Number.isFinite(startingBalance) || startingBalance < 0)
    return (error.value = 'Starting balance cannot be negative.')

  emit('save', {
    ...(props.account ? { id: props.account.id } : {}),
    name,
    type: form.type,
    institution: form.institution.trim(),
    accountNumber: form.accountNumber.trim(),
    startingBalance: Math.round(startingBalance * 100) / 100,
    notes: form.notes.trim(),
    archived: form.archived,
  })
}
</script>

<template>
  <BaseModal
    :open="open"
    :title="account ? 'Amend Account' : 'New Account'"
    :subtitle="account ? `ID #${account.id} // EDIT MODE` : 'FINANCE // ACCOUNT REGISTRY'"
    @close="emit('close')"
  >
    <form id="finance-account-form" class="space-y-4" @submit.prevent="submit">
      <div>
        <label class="field-label" for="fa-name">Account Name</label>
        <input id="fa-name" v-model="form.name" class="field" type="text" maxlength="120" />
      </div>
      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="field-label" for="fa-type">Type</label>
          <select id="fa-type" v-model="form.type" class="field">
            <option v-for="t in ACCOUNT_TYPES" :key="t" :value="t">{{ ACCOUNT_TYPE_LABELS[t] }}</option>
          </select>
        </div>
        <div>
          <label class="field-label" for="fa-balance">Starting Balance (৳)</label>
          <input id="fa-balance" v-model.number="form.startingBalance" class="field" type="number" min="0" step="0.01" />
        </div>
      </div>
      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="field-label" for="fa-inst">Institution (Optional)</label>
          <input id="fa-inst" v-model="form.institution" class="field" type="text" maxlength="120" />
        </div>
        <div>
          <label class="field-label" for="fa-num">Account Number (Optional)</label>
          <input id="fa-num" v-model="form.accountNumber" class="field" type="text" maxlength="64" />
        </div>
      </div>
      <div>
        <label class="field-label" for="fa-notes">Notes (Optional)</label>
        <textarea id="fa-notes" v-model="form.notes" class="field min-h-20" maxlength="2000"></textarea>
      </div>
      <label class="flex cursor-pointer items-center gap-2 text-xs text-bone-300">
        <input v-model="form.archived" type="checkbox" class="size-4 accent-signal-500" />
        Archive this account
      </label>
      <p v-if="error" class="border-l-2 border-rust-500 bg-rust-500/10 px-3 py-2 text-xs text-rust-400">! {{ error }}</p>
    </form>
    <template #footer>
      <button type="button" class="btn-ghost" @click="emit('close')">Abort</button>
      <button type="submit" form="finance-account-form" class="btn-signal">{{ account ? 'Save Changes' : 'Log Account' }}</button>
    </template>
  </BaseModal>
</template>
