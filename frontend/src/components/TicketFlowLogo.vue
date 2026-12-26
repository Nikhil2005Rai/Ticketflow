<script setup lang="ts">
import { useTheme } from '@/composables/useTheme'

const { isDark } = useTheme()
</script>

<template>
  <img
    :src="isDark ? '/ticketflow-dark.svg' : '/ticketflow-light.svg'"
    alt=""
    width="28"
    height="28"
    class="shrink-0"
  />
</template>
