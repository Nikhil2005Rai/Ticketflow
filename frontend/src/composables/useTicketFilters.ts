import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { useRoute, useRouter, type LocationQueryRaw } from 'vue-router'
import type { Priority, SortField, Status, TicketQuery } from '@/types/ticket'

export function useTicketFilters() {
  const route = useRoute()
  const router = useRouter()

  // a query param can be missing, a single string or an array
  function list(key: string) {
    return [route.query[key] ?? []].flat() as string[]
  }

  function first(key: string) {
    return list(key)[0]
  }

  const filters = computed<TicketQuery>(() => ({
    q: first('q'),
    status: list('status') as Status[],
    priority: list('priority') as Priority[],
    categoryId: list('categoryId').map(Number),
    overdue: first('overdue') ? first('overdue') === 'true' : undefined,
    createdFrom: first('createdFrom'),
    createdTo: first('createdTo'),
    sort: (first('sort') ?? 'createdAt') as SortField,
    dir: first('dir') === 'asc' ? 'asc' : 'desc',
    page: Number(first('page') ?? 0),
    size: Number(first('size') ?? 20),
  }))

  // any filter change goes back to the first page
  function change(params: LocationQueryRaw) {
    void router.replace({ query: { ...route.query, page: undefined, ...params } })
  }

  const search = ref(filters.value.q ?? '')
  let timer: number | undefined

  watch(
    () => filters.value.q,
    (value) => (search.value = value ?? ''),
  )

  function searchFor(value: string | undefined) {
    search.value = value ?? ''
    clearTimeout(timer)
    timer = window.setTimeout(() => change({ q: search.value.trim() || undefined }), 300)
  }

  onBeforeUnmount(() => clearTimeout(timer))

  function reset() {
    clearTimeout(timer)
    search.value = ''
    void router.replace({ query: {} })
  }

  function sortBy(field: unknown, order: number | null | undefined) {
    change({ sort: String(field), dir: order === 1 ? 'asc' : 'desc' })
  }

  // 25 tak ke tickets chahiye toh API ko 26 ki midnight bhejte hain
  const fromDate = computed(() =>
    filters.value.createdFrom ? new Date(filters.value.createdFrom) : null,
  )
  const throughDate = computed(() =>
    filters.value.createdTo ? new Date(Date.parse(filters.value.createdTo) - 1) : null,
  )

  function setDate(key: 'createdFrom' | 'createdTo', value: unknown) {
    if(!(value instanceof Date)){
      change({ [key]: undefined })
      return
    }
    const date = new Date(value)
    date.setHours(0,0,0,0)
    if (key === 'createdTo') date.setDate(date.getDate() + 1)
    change({ [key]: date.toISOString() })
  }

  return { filters, change, search, searchFor, reset, sortBy, fromDate, throughDate, setDate }
}
