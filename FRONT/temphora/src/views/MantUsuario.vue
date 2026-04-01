<template>
  <div class="crear-usuario">
    <form @submit.prevent="crearUsuario">
      <div class="form-grid">
        <!-- Columna Izquierda: Información básica -->
        <div class="column-left">
          <div class="form-group">
            <label for="username">{{ t('user') }}:</label>
            <input
              type="text"
              id="username"
              v-model="username"
              :placeholder="t('user')"
              required
            />
          </div>

          <div class="form-group">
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
          <div class="form-group password-field">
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
          <div class="form-group password-field">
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

          <div class="form-group">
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

          <div class="form-group">
            <label for="role">{{ t('role') }}:</label>
            <select id="role" v-model="role" required>
              <option disabled value="">{{ t('select_role') }}</option>
              <option value="ADMIN">ADMIN</option>
              <option value="USER">USER</option>
              <option value="SUPER">SUPER</option>
            </select>
          </div>

          <div class="form-group">
            <label for="empresa">{{ t('id_company') }}:</label>
            <input
              type="text"
              id="empresa"
              v-model="idempresa"
              :placeholder="t('id_company')"
              required
            />
          </div>
        </div>

        <!-- Columna Derecha: Jornada y Horas -->
        <div class="column-right">
          <!-- Sección de Jornada Laboral -->
          <div class="jornada-section" style="border: 1px dashed #2b6cb0; padding: 12px; border-radius: 8px; margin-bottom: 12px; background-color: #f0f7ff;">
            <h4 style="margin-top: 0; color: #2b6cb0; border-bottom: 1px solid #2b6cb0; padding-bottom: 4px; margin-bottom: 8px; display: flex; align-items: center; gap: 8px; font-size: 0.9em;">
              <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" fill="currentColor" viewBox="0 0 16 16">
                <path d="M8 3.5a.5.5 0 0 0-1 0V9a.5.5 0 0 0 .252.434l3.5 2a.5.5 0 0 0 .496-.868L8 8.71V3.5z"/>
                <path d="M8 16A8 8 0 1 0 8 0a8 8 0 0 0 0 16zm7-8A7 7 0 1 1 1 8a7 7 0 0 1 14 0z"/>
              </svg>
              {{ t('work_schedule') }}
            </h4>
            
            <div style="grid-column: span 2;">
              <label style="font-size: 0.75em; font-weight: bold;">{{ t('work_schedule') }} (Predefinida)</label>
              <select v-model="jornadaLaboralId" style="margin-bottom: 8px; padding: 6px;" class="form-select">
                <option :value="null">-- {{ t('manual_entry') || 'Entrada Manual' }} --</option>
                <option v-for="j in jornadas" :key="j.id" :value="j.id">{{ j.nombre }}</option>
              </select>
            </div>

            <div v-if="!jornadaLaboralId">
              <label style="font-size: 0.75em; font-weight: bold;">{{ t('schedule_type') }}</label>
              <select v-model="jornada_Type" style="margin-bottom: 8px; padding: 6px;">
                <option value="COMPLETA">Completa</option>
                <option value="PARCIAL">Parcial</option>
                <option value="REDUCIDA">Reducida</option>
              </select>
            </div>
            
            <div v-if="!jornadaLaboralId">
              <label style="font-size: 0.75em; font-weight: bold;">{{ t('start_day') }} - {{ t('end_day') }}</label>
              <div style="display: flex; gap: 4px;">
                <select v-model="jornada_Start_Week" style="margin-bottom: 8px; padding: 6px;">
                  <option :value="1">{{ t('mon') }}</option>
                  <option :value="2">{{ t('tue') }}</option>
                  <option :value="3">{{ t('wed') }}</option>
                  <option :value="4">{{ t('thu') }}</option>
                  <option :value="5">{{ t('fri') }}</option>
                  <option :value="6">{{ t('sat') }}</option>
                  <option :value="7">{{ t('sun') }}</option>
                </select>
                <select v-model="jornada_End_Week" style="margin-bottom: 8px; padding: 6px;">
                  <option :value="1">{{ t('mon') }}</option>
                  <option :value="2">{{ t('tue') }}</option>
                  <option :value="3">{{ t('wed') }}</option>
                  <option :value="4">{{ t('thu') }}</option>
                  <option :value="5">{{ t('fri') }}</option>
                  <option :value="6">{{ t('sat') }}</option>
                  <option :value="7">{{ t('sun') }}</option>
                </select>
              </div>
            </div>

            <div v-if="!jornadaLaboralId">
              <label style="font-size: 0.75em; font-weight: bold; margin-bottom: 4px; display: block;">Horas diarias (Lunes-Domingo)</label>
              <div style="display: grid; grid-template-columns: repeat(4, 1fr); gap: 4px;">
                <input v-model.number="lunesHoras" type="number" step="0.5" :placeholder="t('mon')" style="padding: 4px; margin-bottom: 0;" />
                <input v-model.number="martesHoras" type="number" step="0.5" :placeholder="t('tue')" style="padding: 4px; margin-bottom: 0;" />
                <input v-model.number="miercolesHoras" type="number" step="0.5" :placeholder="t('wed')" style="padding: 4px; margin-bottom: 0;" />
                <input v-model.number="juevesHoras" type="number" step="0.5" :placeholder="t('thu')" style="padding: 4px; margin-bottom: 0;" />
                <input v-model.number="viernesHoras" type="number" step="0.5" :placeholder="t('fri')" style="padding: 4px; margin-bottom: 0;" />
                <input v-model.number="sabadoHoras" type="number" step="0.5" :placeholder="t('sat')" style="padding: 4px; margin-bottom: 0;" />
                <input v-model.number="domingoHoras" type="number" step="0.5" :placeholder="t('sun')" style="padding: 4px; margin-bottom: 0;" />
                <div style="background-color: #2b6cb0; color: white; display: flex; align-items: center; justify-content: center; font-weight: bold; border-radius: 5px; font-size: 0.75em;">
                  {{ (lunesHoras||0)+(martesHoras||0)+(miercolesHoras||0)+(juevesHoras||0)+(viernesHoras||0)+(sabadoHoras||0)+(domingoHoras||0) }}h
                </div>
              </div>
            </div>
            
            <div v-else class="bg-blue-600/10 p-3 rounded-lg border border-blue-400 text-blue-800 text-xs font-bold text-center italic mt-2">
               Se utilizarán las horas definidas en la jornada seleccionada.
            </div>
          </div>

          <!-- Sección de Horas Anuales -->
          <div class="annual-hours-info" style="border: 1px solid #e2e8f0; padding: 10px; border-radius: 8px; background-color: #f8fafc; margin-bottom: 12px;">
            <h4 style="margin-top: 0; color: #4a5568; border-bottom: 1px solid #e2e8f0; padding-bottom: 4px; margin-bottom: 6px; font-size: 0.9em;">{{ t('annual_hours') }}</h4>
            <p style="font-size: 0.8em; color: #718096; line-height: 1.3;">
              Configurable tras la creación desde la pantalla de edición.
            </p>
          </div>

          <!-- PIN y Estado -->
          <div class="extra-fields" style="border-top: 1px solid #eee; padding-top: 12px;">
            <div class="form-group" style="margin-bottom: 10px;">
              <label for="pin">{{ t('pin') }} (Opcional):</label>
              <input
                type="text"
                id="pin"
                v-model="pin"
                :placeholder="t('pin')"
                maxlength="10"
                style="padding: 6px 10px;"
              />
            </div>

            <div class="status-group" style="display: flex; align-items: center; background-color: #fff5f5; padding: 8px 12px; border-radius: 8px; border: 1px solid #fed7d7;">
              <input
                type="checkbox"
                id="isNotActive"
                v-model="isNotActive"
                style="width: 16px; height: 16px; margin-right: 10px; margin-bottom: 0; cursor: pointer;"
              />
              <label for="isNotActive" style="color: #c53030; font-weight: 800; margin-bottom: 0; cursor: pointer; font-size: 0.8em; text-transform: uppercase;">{{ t('inactive_status') }}</label>
            </div>
          </div>
        </div>
      </div>

      <!-- Botones -->
      <div class="botones" style="margin-top: 30px; border-top: 1px solid #eee; padding-top: 20px;">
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
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import axiosClient from '../axiosClient'
import { useI18n } from '../i18n'

const { t } = useI18n()

// Listado de jornadas predefinidas
const jornadas = ref([])
const jornadaLaboralId = ref(null)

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

// Jornada
const jornada_Type = ref('COMPLETA')
const jornada_Start_Week = ref(1)
const jornada_End_Week = ref(5)
const lunesHoras = ref(8)
const martesHoras = ref(8)
const miercolesHoras = ref(8)
const juevesHoras = ref(8)
const viernesHoras = ref(8)
const sabadoHoras = ref(0)
const domingoHoras = ref(0)

const router = useRouter()
const token = localStorage.getItem('token')

async function cargarJornadas() {
  const empId = idempresa.value ? parseInt(idempresa.value) : 0
  try {
    const res = await axiosClient.get(`/api/JornadaLaboral?empresaId=${empId}`)
    jornadas.value = res.data
  } catch (e) {
    console.error("Error cargando jornadas", e)
  }
}

onMounted(() => {
  cargarJornadas()
})

watch(idempresa, () => {
  cargarJornadas()
})

const passwordMismatch = computed(() =>
  password.value && confirmPassword.value && password.value !== confirmPassword.value
)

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
      '/api/Usuario/NewUsuario',
      {
        username: username.value,
        email: email.value,
        password: password.value,
        role: role.value,
        idEmpresa: idempresa.value,
        pin: pin.value,
        isNotActive: isNotActive.value,
        language: language.value || null,
        jornadaLaboralId: jornadaLaboralId.value,
        jornada_Type: jornada_Type.value,
        jornada_Start_Week: jornada_Start_Week.value,
        jornada_End_Week: jornada_End_Week.value,
        lunesHoras: lunesHoras.value,
        martesHoras: martesHoras.value,
        miercolesHoras: miercolesHoras.value,
        juevesHoras: juevesHoras.value,
        viernesHoras: viernesHoras.value,
        sabadoHoras: sabadoHoras.value,
        domingoHoras: domingoHoras.value
      },
      {
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      }
    )

    success.value = true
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

const cancelar = () => {
  router.back()
}
</script>

<style scoped>
.crear-usuario {
  max-width: 750px;
  margin: 10px auto;
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 12px;
  background-color: #ffffff;
  box-shadow: 0 10px 15px -3px rgba(0,0,0,0.1);
}
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}
@media (max-width: 768px) {
  .form-grid {
    grid-template-columns: 1fr;
    gap: 15px;
  }
}
.form-group {
  margin-bottom: 12px;
}
.column-left, .column-right {
  background-color: #fcfdfe;
  padding: 15px;
  border-radius: 12px;
  border: 1px solid #f1f5f9;
}
label {
  display: block;
  margin-bottom: 5px;
  font-weight: 700;
  color: #2d3748;
  font-size: 0.85em;
}
input, select {
  width: 100%;
  padding: 8px 12px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  background-color: #f8fafc;
  transition: all 0.2s ease-in-out;
  color: #4a5568;
  font-size: 0.9em;
}
input:focus, select:focus {
  outline: none;
  border-color: #3182ce;
  background-color: #ffffff;
  box-shadow: 0 0 0 3px rgba(49, 130, 206, 0.15);
  transform: translateY(-1px);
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
  right: 12px;
  cursor: pointer;
  user-select: none;
  font-size: 1.1em;
}
.botones {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 15px;
}
button {
  padding: 8px 20px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.2s;
  font-size: 0.9em;
}
button[type="submit"] {
  background-color: #2b6cb0;
  color: white;
}
button[type="submit"]:hover {
  background-color: #2c5282;
}
button.cancelar {
  background-color: #edf2f7;
  color: #4a5568;
}
button.cancelar:hover {
  background-color: #e2e8f0;
}
button:disabled {
  background-color: #cbd5e0;
  cursor: not-allowed;
}
.error {
  color: #e53e3e;
  font-size: 0.85em;
  margin-top: 5px;
}
.success {
  color: #38a169;
  text-align: center;
  font-weight: bold;
  margin-top: 20px;
}
</style>
