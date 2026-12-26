<script setup lang="ts">
import { computed } from 'vue'
import { tones } from '@/statusUi'

const props = defineProps<{ name: string; workspace?: boolean }>()
const palette = [tones.teal, tones.amber, tones.sky, tones.violet, tones.rose, tones.lime]

// same name always gets the same colour
const tint = computed(() => {
  let hash = 0
  for (const char of props.name.trim().toLowerCase()) {
    hash = (Math.imul(hash, 31) ^ char.charCodeAt(0)) >>> 0
  }
  return palette[hash % palette.length]
})

const initials = computed(() => {
  const words = props.name.trim().split(/\s+/)
  const first = words[0]?.charAt(0) ?? ''
  const last = words.length > 1 ? (words.at(-1)?.charAt(0) ?? '') : ''
  return (first + last).toUpperCase()
})
</script>

<template>
  <span aria-hidden="true" class="inline-grid shrink-0 place-items-center font-semibold"
    :class="[tint, workspace ? 'size-10 rounded-md text-sm' : 'size-7 rounded-full text-xs']">
    {{ initials }}
  </span>
</template>
