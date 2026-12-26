<script setup lang="ts">
import Message from 'primevue/message'

defineProps<{ id: string; label: string; optional?: boolean;  error?: string; hint?: string }>()
</script>

<template>
  <div class="grid min-w-0 content-start gap-1.5">
    <label :for="id" class="font-medium">
      {{ label }}
      <span v-if="optional" class="font-normal text-muted-copy">(optional)</span>
    </label>
    <slot />
    <Message v-if="error" severity="error" variant="simple">{{ error }}</Message>
    <p v-else-if="hint" class="text-xs text-muted-copy">{{ hint }}</p>
  </div>
</template>
