<script setup lang="ts">
import FormField from '@/components/FormField.vue'
import { computed, ref } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import PageHeader from '@/components/PageHeader.vue'
import AuthLayout from '@/layouts/AuthLayout.vue'
import { apiError } from '@/api/client'
import type { ApiError } from '@/types/common'
import { useAuthStore } from '@/stores/auth'

const props = defineProps<{ mode: 'login' | 'register' }>()
const registering = computed(() => props.mode === 'register')
const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const name = ref('')
const email = ref('')
const password = ref('')
const pending = ref(false)
const error = ref<ApiError | null>(null)
const fields = computed(() => error.value?.fieldErrors ?? {})
const destination = computed(() => {
  const redirect = route.query.redirect
  const home = '/workspaces'
  if (typeof redirect !== 'string') return home
  if (!redirect.startsWith('/') || redirect.startsWith('//')) return home

  const page = router.resolve(redirect)
  if (page.meta.requiresAuth) return redirect
  return home
})

async function submit() {
  if (pending.value) return
  auth.startupError = ''
  error.value = null
  pending.value = true
  try {
    const credentials = {
      email: email.value.trim(),
      password: password.value,
    }
    if (registering.value) {
      await auth.register({ ...credentials, name: name.value.trim() })
    } else {
      await auth.login(credentials)
    }
    await router.replace(destination.value)
  } catch (failure) {
    error.value = apiError(failure)
  } finally {
    pending.value = false
  }
}
</script>

<template>
  <AuthLayout artwork>
    <PageHeader
      :title="registering ? 'Create your account' : 'Log in to TicketFlow'"
      :subtitle="
        registering ? 'Use your work email to get started.' : 'Sign in to access your workspaces.'
      "
    />
    <form class="grid gap-4" @submit.prevent="submit">
      <Message v-if="auth.startupError" severity="error">
        {{ auth.startupError }} <a href="" class="underline">Try again</a>
      </Message>
      <Message v-if="error && !Object.keys(fields).length" severity="error">
        {{ error.message }}
      </Message>
      <FormField v-if="registering" id="name" label="Name" :error="fields.name">
        <InputText
          id="name"
          v-model="name"
          autocomplete="name"
          required
          maxlength="100"
          :invalid="!!fields.name"
        />
      </FormField>
      <FormField id="email" label="Email" :error="fields.email">
        <InputText
          id="email"
          v-model="email"
          type="email"
          autocomplete="email"
          required
          maxlength="255"
          :invalid="!!fields.email"
        />
      </FormField>
      <FormField id="password" label="Password" :error="fields.password" :hint="registering ? 'Use 8–72 characters.' : undefined">
        <InputText
          id="password"
          v-model="password"
          type="password"
          :autocomplete="registering ? 'new-password' : 'current-password'"
          required
          :minlength="registering ? 8 : undefined"
          maxlength="72"
          :invalid="!!fields.password"
        />
      </FormField>
      <Button
        type="submit"
        class="mt-1"
        :label="registering ? 'Create account' : 'Log in'"
        :loading="pending"
        :disabled="pending"
      />
    </form>
    <p class="mt-5 text-center text-muted-copy">
      {{ registering ? 'Already have an account?' : 'New to TicketFlow?' }}
      <RouterLink
        :replace="destination.startsWith('/invite/')"
        class="font-medium text-accent hover:text-accent-hover hover:underline focus-visible:outline-accent"
        :to="{
          path: registering ? '/login' : '/register',
          query: { redirect: route.query.redirect },
        }"
      >
        {{ registering ? 'Log in' : 'Create an account' }}
      </RouterLink>
    </p>
  </AuthLayout>
</template>
