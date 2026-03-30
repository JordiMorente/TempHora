<template>
  <div class="crear-empresa">

    <form @submit.prevent="crearEmpresa">
      <div>
        <label for="nombre">{{ t('companies') }}:</label>
        <input
          type="text"
          id="nombre"
          v-model="nombre"
          :placeholder="t('name')"
          required
        />
      </div>

      <div class="mt-4">
        <label for="language">{{ t('language') }}:</label>
        <select id="language" v-model="language" class="form-select">
          <option value="es">Español</option>
          <option value="ca">Català</option>
          <option value="en">English</option>
          <option value="fr">Français</option>
          <option value="it">Italiano</option>
          <option value="gl">Galego</option>
          <option value="eu">Euskara</option>
        </select>
      </div>

      <div class="botones">
        <button type="submit" :disabled="loading">
          {{ loading ? t('saving') : t('save') }}
        </button>

        <button type="button" class="cancelar" @click="cancelar">
          {{ t('cancel') }}
        </button>
      </div>
    </form>

    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="success" class="success">{{ t('company_created_success') }}</p>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import axiosClient from '../axiosClient'
import { useI18n } from '../i18n'

const { t } = useI18n()

// Estado
const nombre = ref('')
const language = ref('es')
const loading = ref(false)
const error = ref('')
const success = ref(false)

// Router
const router = useRouter()

// Token
const token = localStorage.getItem('token')

// Función para crear empresa
const crearEmpresa = async () => {
  loading.value = true
  error.value = ''
  success.value = false

  try {
    await axiosClient.post(
      '/api/Empresa/NewEmpresa',
      { name: nombre.value, language: language.value },
      {
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      }
    )

    success.value = true
    nombre.value = ''

    // Espera un momento y vuelve a la pantalla anterior
    setTimeout(() => {
      router.back()
    }, 1000)
  } catch (err) {
    if (err.response?.data?.message) {
      error.value = err.response.data.message
    } else {
      error.value = t('error_creating_company')
    }
  } finally {
    loading.value = false
  }
}

// Función para cancelar y volver atrás
const cancelar = () => {
  router.back()
}
</script>

<style scoped>
.crear-empresa {
  max-width: 400px;
  margin: 20px auto;
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 10px;
  background-color: #ffffff;
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
}

label {
  display: block;
  margin-bottom: 5px;
}

input, select {
  width: 100%;
  padding: 8px;
  margin-bottom: 15px;
  border-radius: 5px;
  border: 1px solid #ccc;
}

.botones {
  display: flex;
  justify-content: space-between;
  gap: 10px;
}

button {
  flex: 1;
  padding: 10px 15px;
  border: none;
  border-radius: 5px;
  cursor: pointer;
}

button[type="submit"] {
  background-color: #2b6cb0;
  color: white;
}

button.cancelar {
  background-color: #aaa;
  color: white;
}

button:disabled {
  background-color: #999;
  cursor: not-allowed;
}

.error {
  color: red;
}

.success {
  color: green;
}
</style>
