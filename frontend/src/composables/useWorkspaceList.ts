import { ref, shallowRef } from 'vue'
import { errorMessage } from '@/api/client'

export function useWorkspaceList<T>(workspaceId: number, fetchRows: (id: number) => Promise<T[]>) {
  const rows = shallowRef<T[]>([])
  const loading=ref(false)
  const error = ref('')

  async function load() {
    loading.value = true
    error.value = ''
    try {
      rows.value = await fetchRows(workspaceId)
    } catch (failure) {
      error.value = errorMessage(failure)
    } finally {
      loading.value = false
    }
  }
  return { rows, loading, error, load }
}
