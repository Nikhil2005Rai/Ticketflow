<script setup lang="ts">
import FormField from '@/components/FormField.vue'
import PageHeader from '@/components/PageHeader.vue'
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import Button from 'primevue/button'
import ConfirmDialog from 'primevue/confirmdialog'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Textarea from 'primevue/textarea'
import { useConfirm } from 'primevue/useconfirm'
import { apiError, errorMessage } from '@/api/client'
import { deleteWorkspace, roleLabels, updateWorkspace } from '@/api/workspaces'
import type { ApiError } from '@/types/common'
import type { Workspace } from '@/types/workspace'
import { useWorkspaceStore } from '@/stores/workspace'

const props = defineProps<{ workspace: Workspace }>()
const store = useWorkspaceStore()
const router = useRouter()
const confirm = useConfirm()
const deleting = ref(false)
const deleteError = ref('')
const name = ref(props.workspace.name)
const description = ref(props.workspace.description ?? '')
const saving = ref(false)
const saved = ref(false)
const error = ref<ApiError>()
const changed = computed(() => {
  if (name.value.trim() !== props.workspace.name) return true
  const oldDescription = props.workspace.description ?? ''
  return description.value.trim() !== oldDescription
})

const workspacePath = computed(() => '/w/' + props.workspace.slug)
const copyMessage = ref('')

async function copyUrl() {
  try {
    const url = window.location.origin + workspacePath.value
    await navigator.clipboard.writeText(url)
    copyMessage.value = 'URL copied.'
  } catch {
    copyMessage.value = 'Could not copy. Select the URL to copy it manually.'
  }
}

async function save() {
  if (saving.value || deleting.value || !changed.value || !name.value.trim()) return
  const id = props.workspace.id
  saving.value = true
  saved.value = false
  error.value = undefined
  try {
    const updated = await updateWorkspace(id, name.value.trim(), description.value.trim())
    const item = store.items.find((workspace) => workspace.id === id)
    if (item) Object.assign(item, { name: updated.name, description: updated.description })
    name.value = updated.name
    description.value = updated.description ?? ''
    saved.value = true
  } catch (failure) {
    error.value = apiError(failure)
  } finally {
    saving.value = false
  }
}

function confirmDelete() {
  const { id, name } = props.workspace
  confirm.require({
    header: 'Delete workspace?',
    message: `Permanently delete “${name}” for everyone? All tickets, activity history, categories, invitations and memberships will be lost. This cannot be undone.`,
    defaultFocus: 'reject',
    rejectLabel: 'Cancel',
    rejectProps: { severity: 'secondary', outlined: true },
    acceptLabel: 'Delete workspace',
    acceptProps: { severity: 'danger' },
    accept: async () => {
      deleting.value = true
      deleteError.value = ''
      try {
        await deleteWorkspace(id)
        if (store.current?.id === id) await router.replace('/workspaces')
      } catch (failure) {
        deleteError.value = errorMessage(failure)
      } finally {
        deleting.value = false
      }
    },
  })
}
</script>

<template>
  <div class="grid">
    <PageHeader
      title="Workspace settings"
      subtitle="Update the name and description your team sees."
    />
    <form
      class="grid min-w-0 gap-4 rounded-md border border-border bg-surface p-5"
      @submit.prevent="save"
      @input="saved = false"
    >
      <Message v-if="error && !Object.keys(error.fieldErrors).length" severity="error">{{
        error.message
      }}</Message>
      <FormField id="name" label="Workspace name" :error="error?.fieldErrors.name" hint="Renaming keeps your workspace links unchanged." class="max-w-xl">
        <InputText
          id="name"
          v-model="name"
          required
          maxlength="100"
          class="min-w-0"
          :disabled="saving"
          :invalid="!!error?.fieldErrors.name"
        />
      </FormField>
      <FormField id="description" label="Description" optional :error="error?.fieldErrors.description" class="max-w-xl">
        <Textarea
          id="description"
          v-model="description"
          rows="4"
          maxlength="500"
          class="min-w-0 resize-y"
          :disabled="saving"
          :invalid="!!error?.fieldErrors.description"
        />
      </FormField>
      <div class="flex flex-wrap items-center gap-3">
        <Button
          type="submit"
          label="Save changes"
          :loading="saving"
          :disabled="saving || deleting || !changed || !name.trim()"
        />
        <span role="status" class="text-muted-copy">{{ saved ? 'Changes saved.' : '' }}</span>
      </div>
    </form>
    <section class="mt-5 min-w-0 rounded-md border border-border bg-surface p-5">
      <h2 class="text-sm font-semibold">Workspace details</h2>
      <dl class="mt-3 grid grid-cols-[auto_minmax(0,1fr)] items-center gap-x-6 gap-y-3">
        <dt class="text-muted-copy">Workspace URL</dt>
        <dd class="flex flex-wrap items-center gap-2">
          <span class="select-all wrap-anywhere">{{ workspacePath }}</span>
          <Button
            icon="pi pi-copy"
            severity="secondary"
            text
            title="Copy workspace URL"
            @click="copyUrl"
          />
          <span role="status" class="text-xs text-muted-copy">{{ copyMessage }}</span>
        </dd>
        <dt class="text-muted-copy">Your role</dt>
        <dd>{{ roleLabels[workspace.role] }}</dd>
      </dl>
    </section>
    <section
      class="mt-5 grid justify-items-start gap-3 rounded-md border border-border bg-surface p-5"
    >
      <h2 class="text-sm font-semibold">Delete workspace</h2>
      <p class="text-muted-copy">
        Permanently remove this workspace and its tickets for everyone. User accounts will stay
        intact.
      </p>
      <Message v-if="deleteError" severity="error">{{ deleteError }}</Message>
      <Button
        label="Delete workspace"
        severity="danger"
        outlined
        :loading="deleting"
        :disabled="saving || deleting"
        @click="confirmDelete"
      />
      <ConfirmDialog class="mx-4 max-w-md rounded-md shadow-sm" />
    </section>
  </div>
</template>
