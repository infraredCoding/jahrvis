import { financeAccountsApi } from '@/api/financeAccounts'
import { financeBudgetsApi } from '@/api/financeBudgets'
import { financeCategoriesApi } from '@/api/financeCategories'
import { financeLoansApi } from '@/api/financeLoans'
import { financeTransactionsApi } from '@/api/financeTransactions'
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

export const useFinanceStore = defineStore('finance', () => {
  const accounts = ref([])
  const categories = ref([])
  const transactions = ref([])
  const budgets = ref([])
  const loans = ref([])
  const budgetDate = ref(todayIso())
  const loading = ref(false)
  const error = ref(null)

  function todayIso() {
    const d = new Date()
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
  }

  async function run(action) {
    loading.value = true
    error.value = null
    try {
      return { ok: true, data: await action() }
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'Unknown archive fault.'
      return { ok: false, data: null }
    } finally {
      loading.value = false
    }
  }

  async function mutate(action) {
    const result = await run(action)
    if (result.ok) await loadAll()
    return result.ok
  }

  async function loadAll() {
    const result = await run(async () => {
      const [a, c, t, b, l] = await Promise.all([
        financeAccountsApi.list(),
        financeCategoriesApi.list(),
        financeTransactionsApi.list(),
        financeBudgetsApi.list({ date: budgetDate.value }),
        financeLoansApi.list(),
      ])
      accounts.value = a ?? []
      categories.value = c ?? []
      transactions.value = t ?? []
      budgets.value = b ?? []
      loans.value = l ?? []
    })
    return result.ok
  }

  async function loadBudgets() {
    const result = await run(() => financeBudgetsApi.list({ date: budgetDate.value }))
    if (result.ok) budgets.value = result.data ?? []
    return result.ok
  }

  const createAccount = (payload) => mutate(() => financeAccountsApi.create(payload))
  const updateAccount = (id, payload) => mutate(() => financeAccountsApi.update(id, payload))
  const deleteAccount = (id) => mutate(() => financeAccountsApi.remove(id))

  const createCategory = (payload) => mutate(() => financeCategoriesApi.create(payload))
  const updateCategory = (id, payload) => mutate(() => financeCategoriesApi.update(id, payload))
  const deleteCategory = (id) => mutate(() => financeCategoriesApi.remove(id))

  const createTransaction = (payload) => mutate(() => financeTransactionsApi.create(payload))
  const updateTransaction = (id, payload) => mutate(() => financeTransactionsApi.update(id, payload))
  const deleteTransaction = (id) => mutate(() => financeTransactionsApi.remove(id))

  const createBudget = (payload) => mutate(() => financeBudgetsApi.create(payload))
  const updateBudget = (id, payload) => mutate(() => financeBudgetsApi.update(id, payload))
  const deleteBudget = (id) => mutate(() => financeBudgetsApi.remove(id))
  const carryForwardBudget = (id, periodStart) => mutate(() => financeBudgetsApi.carryForward(id, periodStart))

  const createLoan = (payload) => mutate(() => financeLoansApi.create(payload))
  const updateLoan = (id, payload) => mutate(() => financeLoansApi.update(id, payload))
  const deleteLoan = (id) => mutate(() => financeLoansApi.remove(id))
  const addLoanPayment = (loanId, payload) => mutate(() => financeLoansApi.addPayment(loanId, payload))
  const deleteLoanPayment = (loanId, paymentId) =>
    mutate(() => financeLoansApi.removePayment(loanId, paymentId))
  const listLoanPayments = (loanId) => run(() => financeLoansApi.listPayments(loanId))

  const stats = computed(() => {
    const activeAccounts = accounts.value.filter((a) => !a.archived)
    const totalBalance = activeAccounts.reduce((sum, a) => sum + (Number(a.currentBalance) || 0), 0)
    const activeLoans = loans.value.filter((l) => l.status === 'ACTIVE')
    return {
      totalBalance,
      activeAccounts: activeAccounts.length,
      accounts: accounts.value.length,
      transactions: transactions.value.length,
      overspentBudgets: budgets.value.filter((b) => (Number(b.overspent) || 0) > 0).length,
      iOwe: activeLoans
        .filter((l) => l.direction === 'I_OWE')
        .reduce((sum, l) => sum + (Number(l.remainingAmount) || 0), 0),
      owedToMe: activeLoans
        .filter((l) => l.direction === 'OWED_TO_ME')
        .reduce((sum, l) => sum + (Number(l.remainingAmount) || 0), 0),
    }
  })

  return {
    accounts,
    categories,
    transactions,
    budgets,
    loans,
    budgetDate,
    loading,
    error,
    stats,
    loadAll,
    loadBudgets,
    createAccount,
    updateAccount,
    deleteAccount,
    createCategory,
    updateCategory,
    deleteCategory,
    createTransaction,
    updateTransaction,
    deleteTransaction,
    createBudget,
    updateBudget,
    deleteBudget,
    carryForwardBudget,
    createLoan,
    updateLoan,
    deleteLoan,
    addLoanPayment,
    deleteLoanPayment,
    listLoanPayments,
  }
})
