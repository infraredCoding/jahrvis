<script setup>
import AccountCard from '@/components/finance/accounts/AccountCard.vue'
import AccountFormModal from '@/components/finance/accounts/AccountFormModal.vue'
import BudgetCard from '@/components/finance/budgets/BudgetCard.vue'
import BudgetFormModal from '@/components/finance/budgets/BudgetFormModal.vue'
import CategoryFormModal from '@/components/finance/categories/CategoryFormModal.vue'
import LoanCard from '@/components/finance/loans/LoanCard.vue'
import LoanFormModal from '@/components/finance/loans/LoanFormModal.vue'
import LoanPaymentsModal from '@/components/finance/loans/LoanPaymentsModal.vue'
import TransactionFormModal from '@/components/finance/transactions/TransactionFormModal.vue'
import ConfirmModal from '@/components/shared/ConfirmModal.vue'
import {
  CATEGORY_KIND_LABELS,
  FINANCE_TABS,
  TRANSACTION_TYPE_LABELS,
} from '@/constants/finance'
import { useFinanceStore } from '@/stores/finance'
import { formatMoney } from '@/utils/money'
import { computed, onMounted, ref } from 'vue'

const store = useFinanceStore()
const activeTab = ref('ACCOUNTS')

const accountFormOpen = ref(false)
const editingAccount = ref(null)
const deletingAccount = ref(null)

const categoryFormOpen = ref(false)
const editingCategory = ref(null)
const deletingCategory = ref(null)

const txFormOpen = ref(false)
const editingTx = ref(null)
const deletingTx = ref(null)

const budgetFormOpen = ref(false)
const editingBudget = ref(null)
const deletingBudget = ref(null)
const carryForwardBudget = ref(null)

const loanFormOpen = ref(false)
const editingLoan = ref(null)
const deletingLoan = ref(null)
const paymentsLoan = ref(null)
const payments = ref([])
const paymentsLoading = ref(false)
const deletingPayment = ref(null)

onMounted(store.loadAll)

const sortedTransactions = computed(() =>
  [...store.transactions].sort((a, b) => String(b.date).localeCompare(String(a.date)) || (b.id - a.id)),
)

function openCreateAccount() { editingAccount.value = null; accountFormOpen.value = true }
function openEditAccount(a) { editingAccount.value = a; accountFormOpen.value = true }
async function saveAccount(payload) {
  const ok = editingAccount.value ? await store.updateAccount(editingAccount.value.id, payload) : await store.createAccount(payload)
  if (ok) accountFormOpen.value = false
}
async function confirmDeleteAccount() {
  if (!deletingAccount.value) return
  const ok = await store.deleteAccount(deletingAccount.value.id)
  if (ok) deletingAccount.value = null
}

function openCreateCategory() { editingCategory.value = null; categoryFormOpen.value = true }
function openEditCategory(c) { editingCategory.value = c; categoryFormOpen.value = true }
async function saveCategory(payload) {
  const ok = editingCategory.value ? await store.updateCategory(editingCategory.value.id, payload) : await store.createCategory(payload)
  if (ok) categoryFormOpen.value = false
}
async function confirmDeleteCategory() {
  if (!deletingCategory.value) return
  const ok = await store.deleteCategory(deletingCategory.value.id)
  if (ok) deletingCategory.value = null
}

function openCreateTx() { editingTx.value = null; txFormOpen.value = true }
function openEditTx(t) { editingTx.value = t; txFormOpen.value = true }
async function saveTx(payload) {
  const ok = editingTx.value ? await store.updateTransaction(editingTx.value.id, payload) : await store.createTransaction(payload)
  if (ok) txFormOpen.value = false
}
async function confirmDeleteTx() {
  if (!deletingTx.value) return
  const ok = await store.deleteTransaction(deletingTx.value.id)
  if (ok) deletingTx.value = null
}

function openCreateBudget() { editingBudget.value = null; budgetFormOpen.value = true }
function openEditBudget(b) { editingBudget.value = b; budgetFormOpen.value = true }
async function saveBudget(payload) {
  const ok = editingBudget.value ? await store.updateBudget(editingBudget.value.id, payload) : await store.createBudget(payload)
  if (ok) budgetFormOpen.value = false
}
async function confirmDeleteBudget() {
  if (!deletingBudget.value) return
  const ok = await store.deleteBudget(deletingBudget.value.id)
  if (ok) deletingBudget.value = null
}
async function confirmCarryForward() {
  if (!carryForwardBudget.value) return
  const ok = await store.carryForwardBudget(carryForwardBudget.value.id, store.budgetDate)
  if (ok) carryForwardBudget.value = null
}

function openCreateLoan() { editingLoan.value = null; loanFormOpen.value = true }
function openEditLoan(l) { editingLoan.value = l; loanFormOpen.value = true }
async function saveLoan(payload) {
  const ok = editingLoan.value ? await store.updateLoan(editingLoan.value.id, payload) : await store.createLoan(payload)
  if (ok) loanFormOpen.value = false
}
async function confirmDeleteLoan() {
  if (!deletingLoan.value) return
  const ok = await store.deleteLoan(deletingLoan.value.id)
  if (ok) deletingLoan.value = null
}

async function openPayments(loan) {
  paymentsLoan.value = loan
  paymentsLoading.value = true
  const result = await store.listLoanPayments(loan.id)
  payments.value = result.ok ? (result.data ?? []) : []
  paymentsLoading.value = false
}
async function refreshPayments() {
  if (!paymentsLoan.value) return
  const result = await store.listLoanPayments(paymentsLoan.value.id)
  if (result.ok) payments.value = result.data ?? []
  const refreshedLoan = store.loans.find((l) => l.id === paymentsLoan.value.id)
  if (refreshedLoan) paymentsLoan.value = refreshedLoan
}
async function addPayment(payload) {
  if (!paymentsLoan.value) return
  const ok = await store.addLoanPayment(paymentsLoan.value.id, payload)
  if (ok) await refreshPayments()
}
async function confirmDeletePayment() {
  if (!paymentsLoan.value || !deletingPayment.value) return
  const ok = await store.deleteLoanPayment(paymentsLoan.value.id, deletingPayment.value.id)
  if (ok) {
    deletingPayment.value = null
    await refreshPayments()
  }
}

function txAmountClass(tx) {
  if (tx.type === 'INCOME') return 'text-moss-500'
  if (tx.type === 'EXPENSE') return 'text-rust-400'
  return 'text-signal-400'
}
function txSign(tx) {
  if (tx.type === 'INCOME') return '+'
  if (tx.type === 'EXPENSE') return '-'
  return ''
}
</script>

<template>
  <main class="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
    <div class="flex items-center justify-between border-b border-waste-600/60 pb-3">
      <p class="text-[10px] font-semibold uppercase tracking-[0.3em] text-bone-500">JAHRVIS // FINANCE NODE 13</p>
      <p class="flex items-center gap-2 text-[10px] uppercase tracking-[0.2em] text-bone-500">
        <span class="inline-block size-1.5 animate-pulse rounded-full bg-moss-500"></span>Link: Online
      </p>
    </div>

    <header class="relative mt-8 overflow-hidden border border-waste-600/70 bg-waste-800/60 px-6 py-8 sm:px-10">
      <div class="absolute inset-y-0 left-0 w-1.5 hazard-strip"></div>
      <p class="panel-label">Field Finance // Resource Accounting</p>
      <h1 class="mt-2 text-3xl font-bold uppercase tracking-[0.18em] text-bone-100 sm:text-5xl">Finance Ledger</h1>
      <p class="mt-3 max-w-xl text-sm leading-relaxed text-bone-500">
        Accounts, transactions, budgets, and loans tracked in one command node. Monitor cash flow, enforce spending limits, and keep debts accounted for.
      </p>
    </header>

    <section class="mt-6 grid grid-cols-2 gap-3 lg:grid-cols-4" aria-label="Finance overview">
      <div class="panel px-4 py-4"><p class="panel-label">Total Balance</p><p class="mt-2 text-2xl font-semibold text-signal-400">{{ formatMoney(store.stats.totalBalance) }}</p></div>
      <div class="panel px-4 py-4"><p class="panel-label">Active Accounts</p><p class="mt-2 text-2xl font-semibold text-bone-100">{{ store.stats.activeAccounts }}<span class="mx-1 text-bone-500">/</span>{{ store.stats.accounts }}</p></div>
      <div class="panel px-4 py-4"><p class="panel-label">Overspent Budgets</p><p class="mt-2 text-2xl font-semibold text-rust-400">{{ store.stats.overspentBudgets }}</p></div>
      <div class="panel px-4 py-4"><p class="panel-label">Loans I Owe / Owed</p><p class="mt-2 text-lg font-semibold text-bone-100"><span class="text-rust-400">{{ formatMoney(store.stats.iOwe) }}</span><span class="mx-1 text-bone-500">/</span><span class="text-moss-500">{{ formatMoney(store.stats.owedToMe) }}</span></p></div>
    </section>

    <section class="mt-8">
      <div class="flex flex-col gap-4 border-b border-waste-600/60 pb-4 sm:flex-row sm:items-center sm:justify-between">
        <div class="flex flex-wrap gap-2">
          <button v-for="tab in FINANCE_TABS" :key="tab" type="button" class="border px-2.5 py-1.5 text-[10px] font-semibold uppercase tracking-[0.14em] transition-colors" :class="activeTab === tab ? 'border-signal-500 bg-signal-500/15 text-signal-400' : 'border-waste-600 text-bone-500 hover:border-bone-500 hover:text-bone-300'" @click="activeTab = tab">{{ tab }}</button>
        </div>
        <div class="flex flex-wrap gap-2">
          <button v-if="activeTab === 'ACCOUNTS'" type="button" class="btn-signal" @click="openCreateAccount">+ New Account</button>
          <button v-if="activeTab === 'TRANSACTIONS'" type="button" class="btn-ghost" @click="openCreateCategory">+ Category</button>
          <button v-if="activeTab === 'TRANSACTIONS'" type="button" class="btn-signal" @click="openCreateTx">+ New Transaction</button>
          <button v-if="activeTab === 'BUDGETS'" type="button" class="btn-signal" @click="openCreateBudget">+ New Budget</button>
          <button v-if="activeTab === 'LOANS'" type="button" class="btn-signal" @click="openCreateLoan">+ New Loan</button>
        </div>
      </div>

      <div v-if="store.error" class="mt-5 flex flex-col gap-3 border border-rust-500/50 bg-rust-500/10 px-4 py-3 sm:flex-row sm:items-center sm:justify-between" role="alert">
        <p class="text-sm text-rust-400">! {{ store.error }}</p>
        <button type="button" class="btn-ghost" @click="store.loadAll()">Retry</button>
      </div>

      <div v-if="store.loading" class="mt-10 text-center text-xs uppercase tracking-[0.3em] text-bone-500">Scanning ledger...</div>

      <template v-else>
        <div v-if="activeTab === 'ACCOUNTS'">
          <div v-if="store.accounts.length === 0" class="panel mt-10 flex flex-col items-center gap-3 px-6 py-16 text-center">
            <p class="text-lg font-semibold uppercase tracking-[0.2em] text-bone-300">No Accounts Registered</p>
            <p class="max-w-sm text-sm text-bone-500">Add a bank account, digital wallet, or cash account to start tracking finances.</p>
            <button type="button" class="btn-signal mt-2" @click="openCreateAccount">+ New Account</button>
          </div>
          <div v-else class="mt-6 grid gap-4 md:grid-cols-2 xl:grid-cols-3">
            <AccountCard v-for="account in store.accounts" :key="account.id" :account="account" @edit="openEditAccount" @delete="deletingAccount = $event" />
          </div>
        </div>

        <div v-else-if="activeTab === 'TRANSACTIONS'" class="mt-6 space-y-4">
          <div v-if="store.categories.length" class="panel px-4 py-3">
            <p class="panel-label mb-2">Categories</p>
            <div class="flex flex-wrap gap-2">
              <button v-for="c in store.categories" :key="c.id" type="button" class="border border-waste-600 bg-waste-900/60 px-2 py-1 text-[10px] uppercase tracking-[0.14em] text-bone-300 hover:border-signal-500/40" @click="openEditCategory(c)">
                {{ c.name }} <span class="text-bone-500">// {{ CATEGORY_KIND_LABELS[c.kind] ?? c.kind }}</span>
                <span v-if="c.archived" class="text-rust-400"> // ARCHIVED</span>
              </button>
            </div>
          </div>

          <div v-if="sortedTransactions.length === 0" class="panel flex flex-col items-center gap-3 px-6 py-16 text-center">
            <p class="text-lg font-semibold uppercase tracking-[0.2em] text-bone-300">No Transactions Logged</p>
            <p class="max-w-sm text-sm text-bone-500">Record income, expenses, and transfers between accounts.</p>
            <button type="button" class="btn-signal mt-2" @click="openCreateTx">+ New Transaction</button>
          </div>
          <div v-else class="panel overflow-x-auto">
            <table class="w-full min-w-[760px] text-left text-xs">
              <thead class="border-b border-waste-600/70 text-[10px] uppercase tracking-[0.18em] text-bone-500">
                <tr>
                  <th class="px-4 py-3">Date</th><th class="px-4 py-3">Type</th><th class="px-4 py-3">Details</th><th class="px-4 py-3">Amount</th><th class="px-4 py-3">Actions</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="tx in sortedTransactions" :key="tx.id" class="border-b border-waste-600/40 text-bone-300">
                  <td class="px-4 py-3 whitespace-nowrap">{{ tx.date }}</td>
                  <td class="px-4 py-3"><span class="border border-waste-600 px-2 py-0.5 text-[9px] uppercase tracking-[0.14em]">{{ TRANSACTION_TYPE_LABELS[tx.type] ?? tx.type }}</span></td>
                  <td class="px-4 py-3">
                    <div class="font-semibold text-bone-100">{{ tx.accountName }}<span v-if="tx.type === 'TRANSFER'"> → {{ tx.toAccountName }}</span></div>
                    <div class="text-bone-500">{{ tx.categoryName || (tx.type === 'TRANSFER' ? 'Transfer' : '—') }}<span v-if="tx.note"> // {{ tx.note }}</span></div>
                  </td>
                  <td class="px-4 py-3 whitespace-nowrap font-semibold" :class="txAmountClass(tx)">{{ txSign(tx) }}{{ formatMoney(tx.amount) }}</td>
                  <td class="px-4 py-3"><div class="flex gap-2"><button type="button" class="btn-ghost px-2 py-1" @click="openEditTx(tx)">Edit</button><button type="button" class="btn-rust px-2 py-1" @click="deletingTx = tx">Purge</button></div></td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <div v-else-if="activeTab === 'BUDGETS'">
          <div class="panel mt-6 flex flex-col gap-3 px-4 py-4 sm:flex-row sm:items-end sm:justify-between">
            <div>
              <p class="panel-label">Inspect Period</p>
              <p class="mt-1 text-xs text-bone-500">Budgets recur every period and count all expense transactions within that period.</p>
            </div>
            <div class="w-full sm:w-56">
              <label class="field-label" for="budget-date">Date Within Month / Week</label>
              <input id="budget-date" v-model="store.budgetDate" class="field" type="date" @change="store.loadBudgets()" />
            </div>
          </div>

          <div v-if="store.budgets.length === 0" class="panel mt-6 flex flex-col items-center gap-3 px-6 py-16 text-center">
            <p class="text-lg font-semibold uppercase tracking-[0.2em] text-bone-300">No Budgets Set</p>
            <p class="max-w-sm text-sm text-bone-500">Create a monthly or weekly overall expense budget. It will automatically apply to every expense in each period.</p>
            <button type="button" class="btn-signal mt-2" @click="openCreateBudget">+ New Budget</button>
          </div>
          <div v-else class="mt-6 grid gap-4 md:grid-cols-2 xl:grid-cols-3">
            <BudgetCard v-for="b in store.budgets" :key="b.id" :budget="b" @edit="openEditBudget" @delete="deletingBudget = $event" @carry-forward="carryForwardBudget = $event" />
          </div>
        </div>

        <div v-else-if="activeTab === 'LOANS'">
          <div v-if="store.loans.length === 0" class="panel mt-10 flex flex-col items-center gap-3 px-6 py-16 text-center">
            <p class="text-lg font-semibold uppercase tracking-[0.2em] text-bone-300">No Loan Records</p>
            <p class="max-w-sm text-sm text-bone-500">Track what you owe and what others owe you, including payment history.</p>
            <button type="button" class="btn-signal mt-2" @click="openCreateLoan">+ New Loan</button>
          </div>
          <div v-else class="mt-6 grid gap-4 md:grid-cols-2 xl:grid-cols-3">
            <LoanCard v-for="l in store.loans" :key="l.id" :loan="l" @edit="openEditLoan" @delete="deletingLoan = $event" @payments="openPayments" />
          </div>
        </div>
      </template>
    </section>

    <footer class="mt-12 border-t border-waste-600/60 pt-4 text-[10px] uppercase tracking-[0.2em] text-bone-500">Finance terminal // End of transmission</footer>

    <AccountFormModal :open="accountFormOpen" :account="editingAccount" @close="accountFormOpen = false" @save="saveAccount" />
    <ConfirmModal :open="Boolean(deletingAccount)" title="Purge Account" subtitle="DESTRUCTIVE ACTION // CONFIRMATION REQUIRED" :target="deletingAccount?.name ?? '—'" warning="This account will be permanently erased. Accounts with transaction history should be archived instead." @close="deletingAccount = null" @confirm="confirmDeleteAccount" />

    <CategoryFormModal :open="categoryFormOpen" :category="editingCategory" @close="categoryFormOpen = false" @save="saveCategory" />
    <ConfirmModal :open="Boolean(deletingCategory)" title="Purge Category" subtitle="DESTRUCTIVE ACTION // CONFIRMATION REQUIRED" :target="deletingCategory?.name ?? '—'" warning="Categories used by transactions cannot be deleted." @close="deletingCategory = null" @confirm="confirmDeleteCategory" />

    <TransactionFormModal :open="txFormOpen" :transaction="editingTx" :accounts="store.accounts" :categories="store.categories" @close="txFormOpen = false" @save="saveTx" />
    <ConfirmModal :open="Boolean(deletingTx)" title="Purge Transaction" subtitle="DESTRUCTIVE ACTION // CONFIRMATION REQUIRED" :target="deletingTx ? `${deletingTx.date} // ${TRANSACTION_TYPE_LABELS[deletingTx.type] ?? deletingTx.type}` : '—'" @close="deletingTx = null" @confirm="confirmDeleteTx" />

    <BudgetFormModal :open="budgetFormOpen" :budget="editingBudget" @close="budgetFormOpen = false" @save="saveBudget" />
    <ConfirmModal :open="Boolean(deletingBudget)" title="Purge Budget" subtitle="DESTRUCTIVE ACTION // CONFIRMATION REQUIRED" :target="deletingBudget?.name ?? '—'" warning="This budget and its carry-forward adjustments will be permanently erased." @close="deletingBudget = null" @confirm="confirmDeleteBudget" />
    <ConfirmModal :open="Boolean(carryForwardBudget)" title="Balance Next Month" subtitle="BUDGET ACTION // CONFIRMATION REQUIRED" :target="carryForwardBudget?.name ?? '—'" confirm-label="Apply Carry-Forward" warning="This applies the selected month's overspend as a negative adjustment to the same budget's next month. It can only be applied once per month." @close="carryForwardBudget = null" @confirm="confirmCarryForward" />

    <LoanFormModal :open="loanFormOpen" :loan="editingLoan" @close="loanFormOpen = false" @save="saveLoan" />
    <ConfirmModal :open="Boolean(deletingLoan)" title="Purge Loan" subtitle="DESTRUCTIVE ACTION // CONFIRMATION REQUIRED" :target="deletingLoan?.counterparty ?? '—'" warning="Deleting this loan will also remove its payment history." @close="deletingLoan = null" @confirm="confirmDeleteLoan" />
    <LoanPaymentsModal :open="Boolean(paymentsLoan)" :loan="paymentsLoan" :payments="payments" :loading="paymentsLoading" @close="paymentsLoan = null; payments = []" @add="addPayment" @delete="deletingPayment = $event" />
    <ConfirmModal :open="Boolean(deletingPayment)" title="Delete Payment" subtitle="DESTRUCTIVE ACTION // CONFIRMATION REQUIRED" :target="deletingPayment ? formatMoney(deletingPayment.amount) : '—'" warning="Deleting this payment will restore the loan remaining amount." @close="deletingPayment = null" @confirm="confirmDeletePayment" />
  </main>
</template>
