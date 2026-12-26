import { computed, ref, watch } from 'vue'
import { useToast } from 'primevue/usetoast'
import { apiError } from '@/api/client'
import { myMembership } from '@/api/members'
import type { CurrentTicket } from '@/types/ticket'
import { useWorkspaceStore } from '@/stores/workspace'

export function useAssignmentWatcher() {
  const store = useWorkspaceStore()
  const toast = useToast()
  const pollError = ref('')

  const agentWorkspace = computed(() => {
    if(store.loading || store.error) return
    if (store.current?.role === 'AGENT') return store.current.id
  })

  const awaitingAcceptance = computed(() => {
    if (agentWorkspace.value === undefined) return false
    return store.membership?.currentTicket?.status === 'ASSIGNED'
  })

  watch(awaitingAcceptance, (waiting, _, onCleanup) => {
    if (!waiting) return
    const title = document.title
    document.title = `(1) ${title}`
    onCleanup(() => {
      document.title = title
    })
  })

  function notifyChange(previous: CurrentTicket | undefined, ticket: CurrentTicket) {
    // pehli baar page khola hai, purana ticket bhi naya lag jayega
    if(previous === undefined) return
    if (previous?.id === ticket?.id) return

    toast.removeGroup('assignments')
    const toastOptions = { group: 'assignments', severity: 'info', life: 10000 } as const
    if (ticket) {
      toast.add({
        ...toastOptions,
        summary: `Ticket #${ticket.id} was assigned to you: ${ticket.title}`,
        detail: ticket.id,
      })
    } else if (previous && ['ASSIGNED','ACCEPTED','IN_PROGRESS','ON_HOLD'].includes(previous.status)) {
      toast.add({ ...toastOptions, summary: `Ticket #${previous.id} was taken off you` })
    }
  }

  async function poll(id: number) {
    const previous = store.membership?.currentTicket
    try {
      const me = await myMembership(id)
      if (agentWorkspace.value !== id) return
      if (!me.active || me.role !== 'AGENT') {
        void store.load(store.current?.slug)
        return
      }
      // beech me agent ne accept kar liya toh purane response se status wapas ASSIGNED ho jayega
      if (store.membership?.currentTicket !== previous) return
      store.membership = me
      pollError.value = ''
      notifyChange(previous, me.currentTicket)
    } catch (failure) {
      if (agentWorkspace.value !== id) return
      const problem = apiError(failure)
      if (problem.code === 'WORKSPACE_NOT_FOUND') void store.load(store.current?.slug)
      else if (!store.membership) pollError.value = problem.message
    }
  }

  watch(
    agentWorkspace,
    (id, _, onCleanup) => {
      if (id === undefined) return

      function refresh(){
        if (!document.hidden) void poll(id!)
      }

      void poll(id)
      const timer = window.setInterval(() => poll(id), 15000)
      document.addEventListener('visibilitychange', refresh)
      onCleanup(() => {
        window.clearInterval(timer)
        document.removeEventListener('visibilitychange', refresh)
        store.membership = undefined
        pollError.value = ''
      })
    },
    { immediate: true },
  )

  return { awaitingAcceptance, pollError }
}
