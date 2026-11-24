import { shoppingApi } from '@/api/shopping'
import { SHOPPING_PRIORITIES } from '@/constants/shopping'
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

export const useShoppingStore = defineStore('shopping', () => {
  const items = ref([])
  const loading = ref(false)
  const error = ref(null)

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
    if (result.ok) await fetchItems()
    return result.ok
  }

  async function fetchItems() {
    const result = await run(async () => {
      items.value = (await shoppingApi.list()) ?? []
    })
    return result.ok
  }

  const createItem = (item) => mutate(() => shoppingApi.create(item))
  const updateItem = (id, item) => mutate(() => shoppingApi.update(id, item))
  const deleteItem = (id) => mutate(() => shoppingApi.remove(id))

  function setSavedAmount(id, savedAmount) {
    const item = items.value.find((entry) => entry.id === id)
    if (!item) return Promise.resolve(false)
    return updateItem(id, { ...item, savedAmount })
  }

  function setBought(id, bought) {
    const item = items.value.find((entry) => entry.id === id)
    if (!item) return Promise.resolve(false)
    return updateItem(id, { ...item, bought })
  }

  const stats = computed(() => {
    const unbought = items.value.filter((item) => !item.bought)

    return {
      total: items.value.length,
      unbought: unbought.length,
      bought: items.value.length - unbought.length,
      cleared: unbought.filter((item) => isCleared(item)).length,
      outstanding: unbought.reduce((sum, item) => sum + (Number(item.cost) || 0), 0),
      byPriority: Object.fromEntries(
        SHOPPING_PRIORITIES.map((priority) => [
          priority,
          unbought.filter((item) => item.priority === priority).length,
        ]),
      ),
    }
  })

  return {
    items,
    loading,
    error,
    stats,
    fetchItems,
    createItem,
    updateItem,
    deleteItem,
    setSavedAmount,
    setBought,
  }
})

export function isCleared(item) {
  const eligibility = Number(item?.eligibility) || 0
  const saved = Number(item?.savedAmount) || 0
  return eligibility > 0 && saved >= eligibility
}
