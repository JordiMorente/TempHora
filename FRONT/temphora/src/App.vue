<template>
 <router-view />
</template>

<script setup>
import { onMounted } from 'vue'
import { useI18n } from './i18n'

const { setLanguage } = useI18n()

onMounted(() => {
  const saved = localStorage.getItem('Language')
  if (saved) {
    setLanguage(saved)
  }
})
</script>

<style scoped>
.main-content {
  min-height: 100vh;
  background: url('src/assets/fondo.jpg') center/cover no-repeat;
}

</style>

