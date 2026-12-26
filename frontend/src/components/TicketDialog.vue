<script setup lang="ts">
import FormField from '@/components/FormField.vue'
import EmptyState from '@/components/EmptyState.vue'
import { computed, reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import Button from 'primevue/button'
import DatePicker from 'primevue/datepicker'
import Dialog from 'primevue/dialog'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Select from 'primevue/select'
import Textarea from 'primevue/textarea'
import { listCategories } from '@/api/categories'
import { apiError } from '@/api/client'
import { createTicket, editTicket } from '@/api/tickets'
import type { Category } from '@/types/category'
import type { ApiError } from '@/types/common'
import type { TicketDetail, TicketInput } from '@/types/ticket'
import type { Workspace } from '@/types/workspace'
import { priorityOptions } from '@/statusUi'
import { useWorkspaceList } from '@/composables/useWorkspaceList'

const props = defineProps<{ workspace: Workspace; ticket?: TicketDetail }>()
const emit = defineEmits<{ close: []; saved: [ticket: TicketDetail] }>()
const original = props.ticket
const form = reactive({
  title: original?.title ?? '',
  description: original?.description ?? '',
  priority: original?.priority ?? 'MEDIUM',
  categoryId: original?.category.id,
  customerName: original?.customerName ?? '',
  customerEmail: original?.customerEmail ?? '',
  due: original?.dueAt ? new Date(original.dueAt) : null,
})
const {
  rows,
  loading,
  error: loadError,
  load,
} = useWorkspaceList(props.workspace.id, (id) => listCategories(id, true))
const categories = computed(() => {
  // purani category inactive bhi ho toh edit karte waqt naam dikhna chahiye
  const oldCategoryId = original?.category.id
  return rows.value.filter((category) => category.active || category.id === oldCategoryId)
})
const saving = ref(false)
const error = ref<ApiError | null>(null)
const fields = computed(()=> error.value?.fieldErrors ?? {})

function startOfToday() {
  const date = new Date()
  date.setHours(0, 0, 0, 0)
  return date
}

const today = ref(startOfToday())
const originalDue = original?.dueAt ?? null
// purani due date nikal gayi ho tab bhi title edit kar sakte hain
const unchangedDue = computed(
  () => originalDue !== null && form.due?.getTime() === Date.parse(originalDue),
)
const pastDate = computed(() => form.due && form.due < today.value && !unchangedDue.value)

async function save() {
  if (saving.value || !form.categoryId) return
  today.value = startOfToday()
  if (pastDate.value) return
  saving.value = true
  error.value = null
  try {
    const input: TicketInput = {
      title: form.title.trim(),
      description: form.description.trim(),
      categoryId: form.categoryId,
      priority: form.priority,
      customerName: form.customerName.trim(),
      customerEmail: form.customerEmail.trim() || null,
      dueAt: unchangedDue.value ? originalDue : (form.due?.toISOString() ?? null),
    }

    const result = original
      ? await editTicket(props.workspace.id, original.id, input)
      : await createTicket(props.workspace.id, input)
    emit('saved', result)
  } catch (failure) {
    error.value = apiError(failure)
  } finally {
    saving.value = false
  }
}

void load()
</script>

<template>
  <Dialog
    visible
    modal
    :header="original ? `Edit ticket #${original.id}` : 'Create ticket'"
    :draggable="false"
    :closable="!saving"
    :close-on-escape="!saving"
    class="mx-4 w-full max-w-xl rounded-md shadow-sm"
    @update:visible="emit('close')"
  >
    <p v-if="loading" class="text-sm text-muted-copy">Loading...</p>
    <div v-else-if="loadError" class="grid justify-items-start gap-3">
      <Message severity="error">{{ loadError }}</Message>
      <Button label="Try again" @click="load" />
    </div>
    <EmptyState
      v-else-if="!categories.length"
      icon="pi-tag"
      title="No active categories"
      description="Add or reactivate a category before creating a ticket."
    >
      <RouterLink
        :to="`/w/${workspace.slug}/categories`"
        class="font-medium text-accent hover:text-accent-hover hover:underline"
      >
        Manage categories
      </RouterLink>
    </EmptyState>
    <form v-else class="grid min-w-0 gap-4 text-sm sm:grid-cols-2" @submit.prevent="save">
      <Message v-if="error" severity="error" class="sm:col-span-2">{{ error.message }}</Message>
      <FormField id="ticket-title" label="Title" :error="fields.title" class="sm:col-span-2">
        <InputText
          id="ticket-title"
          v-model="form.title"
          class="min-w-0"
          maxlength="150"
          required
          autofocus
          :invalid="!!fields.title"
        />
      </FormField>
      <FormField id="ticket-description" label="Description" :error="fields.description" hint="Describe the issue and what the customer needs." class="sm:col-span-2">
        <Textarea
          id="ticket-description"
          v-model="form.description"
          class="min-w-0 resize-y"
          rows="4"
          maxlength="10000"
          required
          :invalid="!!fields.description"
        />
      </FormField>
      <FormField id="ticket-category" label="Category" :error="fields.categoryId">
        <Select
          input-id="ticket-category"
          v-model="form.categoryId"
          :options="categories"
          option-value="id"
          :option-label="
            (category: Category) =>
              category.active ? category.name : category.name + ' (inactive)'
          "
          :option-disabled="(category: Category) => !category.active"
          placeholder="Select category"
          :invalid="!!fields.categoryId"
          class="min-w-0"
        />
      </FormField>
      <FormField id="ticket-priority" label="Priority" :error="fields.priority">
        <Select
          input-id="ticket-priority"
          v-model="form.priority"
          :options="priorityOptions"
          option-label="label"
          option-value="value"
          :invalid="!!fields.priority"
        />
      </FormField>
      <FormField id="customer-name" label="Customer name" :error="fields.customerName">
        <InputText
          id="customer-name"
          v-model="form.customerName"
          maxlength="100"
          required
          :invalid="!!fields.customerName"
          class="min-w-0"
        />
      </FormField>
      <FormField id="customer-email" label="Customer email" optional :error="fields.customerEmail">
        <InputText
          id="customer-email"
          v-model="form.customerEmail"
          type="email"
          maxlength="255"
          :invalid="!!fields.customerEmail"
          class="min-w-0"
        />
      </FormField>
      <FormField id="ticket-due" label="Due date and time" optional :error="pastDate ? 'Choose today or a future date.' : fields.dueAt" hint="Enter the deadline in your local time." class="sm:col-span-2">
        <DatePicker
          input-id="ticket-due"
          v-model="form.due"
          show-time
          hour-format="12"
          show-clear
          show-icon
          :min-date="today"
          @show="today = startOfToday()"
          date-format="dd M yy"
          :manual-input="false"
          placeholder="No due date"
          :invalid="!!pastDate || !!fields.dueAt"
          class="min-w-0"
          input-class="min-w-0"
        />
      </FormField>
      <div class="flex justify-end gap-2 sm:col-span-2">
        <Button
          label="Cancel"
          severity="secondary"
          outlined
          :disabled="saving"
          @click="emit('close')"
        />
        <Button
          type="submit"
          :label="original ? 'Save changes' : 'Create ticket'"
          :disabled="
            saving ||
            !form.categoryId ||
            !form.title.trim() ||
            !form.description.trim() ||
            !form.customerName.trim()
          "
          :loading="saving"
        />
      </div>
    </form>
  </Dialog>
</template>
