<template>
  <div class="crear-usuario">

    <form @submit.prevent="crearUsuario">
      <div>
        <label for="username">{{ t('user') }}:</label>
        <input
          type="text"
          id="username"
          v-model="username"
          :placeholder="t('user')"
          required
        />
      </div>

      <div>
        <label for="email">{{ t('email') }}:</label>
        <input
          type="email"
          id="email"
          v-model="email"
          :placeholder="t('email')"
          required
        />
      </div>

      <!-- Contraseña -->
      <div class="password-field">
        <label for="password">{{ t('password') }}:</label>
        <div class="input-with-icon">
          <input
            :type="showPassword ? 'text' : 'password'"
            id="password"
            v-model="password"
            :placeholder="t('password')"
            required
          />
          <span class="toggle-visibility" @click="showPassword = !showPassword">
            {{ showPassword ? '🔒' : '👁️' }}
          </span>
        </div>
      </div>

      <!-- Confirmar Contraseña -->
      <div class="password-field">
        <label for="confirmPassword">{{ t('password') }}:</label>
        <div class="input-with-icon">
          <input
            :type="showConfirmPassword ? 'text' : 'password'"
            id="confirmPassword"
            v-model="confirmPassword"
            :placeholder="t('password')"
            required
          />
          <span class="toggle-visibility" @click="showConfirmPassword = !showConfirmPassword">
            {{ showConfirmPassword ? '🔒' : '👁️' }}
          </span>
        </div>
        <p v-if="passwordMismatch" class="error">{{ t('passwords_mismatch') }}</p>
      </div>

      <div class="mt-4">
        <label for="language">{{ t('language') }}:</label>
        <select id="language" v-model="language" class="form-select">
          <option value="">({{ t('default_company') }})</option>
          <option value="es">Español</option>
          <option value="ca">Català</option>
          <option value="en">English</option>
          <option value="fr">Français</option>
          <option value="it">Italiano</option>
          <option value="gl">Galego</option>
          <option value="eu">Euskara</option>
        </select>
      </div>

      <div>
        <label for="role">{{ t('role') }}:</label>
        <select id="role" v-model="role" required>
          <option disabled value="">{{ t('select_role') }}</option>
          <option value="ADMIN">ADMIN</option>
          <option value="USER">USER</option>
          <option value="SUPER">SUPER</option>
        </select>
      </div>

      <div>
        <label for="empresa">{{ t('id_company') }}:</label>
        <input
          type="text"
          id="empresa"
          v-model="idempresa"
          :placeholder="t('id_company')"
          required
        />
      </div>

      <div>
        <label for="pin">{{ t('pin') }} (Opcional):</label>
        <input
          type="text"
          id="pin"
          v-model="pin"
          :placeholder="t('pin')"
          maxlength="10"
        />
      </div>

      <div style="display: flex; align-items: center; margin-bottom: 20px;">
        <input
          type="checkbox"
          id="isNotActive"
          v-model="isNotActive"
          style="width: auto; margin-right: 10px; margin-bottom: 0;"
        />
        <label for="isNotActive" style="color: red; font-weight: bold; margin-bottom: 0;">{{ t('inactive_status') }}</label>
      </div>

      <!-- Botones -->
      <div class="botones">
        <button type="submit" :disabled="loading || passwordMismatch">
          {{ loading ? t('saving') : t('create_user') }}
        </button>

        <button type="button" class="cancelar" @click="cancelar">
          {{ t('cancel') }}
        </button>
      </div>
    </form>

    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="success" class="success">{{ t('user_created_success') }}</p>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import axiosClient from '../axiosClient'
import { useI18n } from '../i18n'

const { t } = useI18n()

// Estado
const username = ref('')
const email = ref('')
const password = ref('')
const confirmPassword = ref('')
const role = ref('USER')
const idempresa = ref(localStorage.getItem('EmpresaId') || '')
const pin = ref('')
const language = ref('')
const isNotActive = ref(false)
const showPassword = ref(false)
const showConfirmPassword = ref(false)
const loading = ref(false)
const error = ref('')
const success = ref(false)

// Router
const router = useRouter()

// Token
const token = localStorage.getItem('token')

// Validación: contraseñas iguales
const passwordMismatch = computed(() =>
  password.value && confirmPassword.value && password.value !== confirmPassword.value
)

// Función para crear usuario
const crearUsuario = async () => {
  if (passwordMismatch.value) {
    error.value = 'Las contraseñas no coinciden'
    return
  }

  loading.value = true
  error.value = ''
  success.value = false

  try {
    await axiosClient.post(
      '/api/Usuario/NewUsuario', // Ajusta a tu API
      {
        username: username.value,
        email: email.value,
        password: password.value,
        role: role.value,
        idEmpresa: idempresa.value,
        pin: pin.value,
        isNotActive: isNotActive.value,
        language: language.value || null
      },
      {
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      }
    )

    success.value = true

    // Limpiar inputs
    username.value = ''
    email.value = ''
    password.value = ''
    confirmPassword.value = ''
    role.value = ''
    idempresa.value = ''
    pin.value = ''
    isNotActive.value = false

    // Volver a la pantalla anterior tras 1 segundo
    setTimeout(() => {
      router.back()
    }, 1000)
  } catch (err) {
    if (err.response?.data?.message) {
      error.value = err.response.data.message
    } else {
      error.value = t('error_creating_user')
    }
  } finally {
    loading.value = false
  }
}

// Función para cancelar
const cancelar = () => {
  router.back()
}
</script>

<style scoped>
.crear-usuario {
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

.password-field {
  position: relative;
}

.input-with-icon {
  position: relative;
  display: flex;
  align-items: center;
}

.input-with-icon input {
  flex: 1;
}

.toggle-visibility {
  position: absolute;
  right: 10px;
  cursor: pointer;
  user-select: none;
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
  font-size: 0.9em;
}

.success {
  color: green;
}
</style>
