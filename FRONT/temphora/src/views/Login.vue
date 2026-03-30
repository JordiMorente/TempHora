<template>
  <div class="login">
    <form action class="form" @submit.prevent="login">
      <!-- Cabecera de pestañas -->
      <div class="tabs flex justify-center mb-6 border-b border-gray-600">
        <button type="button" 
          @click="loginMode = 'user'" 
          :class="['px-4 py-2 text-lg font-semibold', loginMode === 'user' ? 'text-blue-400 border-b-2 border-blue-400' : 'text-gray-400']"
        >
          {{ t('loginWithUser') }}
        </button>
        <button type="button" 
          @click="loginMode = 'pin'" 
          :class="['px-4 py-2 text-lg font-semibold', loginMode === 'pin' ? 'text-blue-400 border-b-2 border-blue-400' : 'text-gray-400']"
        >
          {{ t('loginWithPin') }}
        </button>
      </div>

      <!-- Campo de Email -->
      <div class="mb-2">
        <label class="form-label" for="email">Email:</label>
        <input
          v-model="email"
          class="form-input"
          type="email"
          id="email"
          :placeholder="t('email')"
        >
      </div>

      <!-- Contraseña -->
      <div v-if="loginMode === 'user'" class="mt-4">
        <label class="form-label" for="password">{{ t('password') }}:</label>
        <input
          v-model="password"
          class="form-input"
          type="password"
          id="password"
          :placeholder="t('password')"
        >
      </div>

      <div v-else class="mt-4">
        <label class="form-label" for="pin">{{ t('pinPlaceholder') }}:</label>
        <input
          v-model="pin"
          class="form-input"
          type="password"
          id="pin"
          inputmode="numeric"
          maxlength="10"
          :placeholder="t('pinPlaceholder')"
          @keyup.enter="login"
        >
      </div>

      <p v-if="error" class="error">{{ t('loginError') }}</p>
      <input class="form-submit" type="submit" :value="t('enterButton')">

      <!-- Botón Biometría -->
      <div v-if="isBiometricAvailable" class="biometric-container">
        <button type="button" @click="biometricLogin" class="biometric-btn">
          <i class="fa fa-face-smile-o" style="font-size: 24px;"></i>
          {{ t('identityVerification') }}
        </button>
      </div>
    </form>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { eventBus } from '../components/eventBus'
import { NativeBiometric } from 'capacitor-native-biometric'
import { Capacitor } from '@capacitor/core'
import { useI18n } from '../i18n'
import axiosClient from '../axiosClient'

const { t, setLanguage } = useI18n()
const router = useRouter()

// Estado
const email = ref('')
const password = ref('')
const pin = ref('')
const loginMode = ref('user') // 'user' o 'pin'
const error = ref(false)
const isBiometricAvailable = ref(false)

const currentPlatform = ref(Capacitor.getPlatform())

// Inicialización al cargar el login
onMounted(async () => {
  localStorage.removeItem('token')
  
  // Recuperar email y modo guardados
  const savedEmail = localStorage.getItem('SavedEmail')
  if (savedEmail) {
    email.value = savedEmail
  }
  
  const lastMode = localStorage.getItem('LastLoginMode')
  if (lastMode) {
    loginMode.value = lastMode
  }

  // Cargar el idioma del último usuario logueado
  const lastLang = localStorage.getItem('Language') || 'es'
  setLanguage(lastLang)

  eventBus.emit('user-changed', "")
  eventBus.emit('empresa-changed', "")
  eventBus.emit('role-changed', "USER")
  eventBus.emit('auth-changed', false)

  await checkBiometrics()
})

async function checkBiometrics() {
  if (currentPlatform.value === 'web') {
    isBiometricAvailable.value = false
    return
  }
  try {
    const result = await NativeBiometric.isAvailable()
    isBiometricAvailable.value = result.isAvailable
  } catch (e) {
    console.error("Excepción en checkBiometrics:", e)
    isBiometricAvailable.value = false
  }
}

// Login
async function login() {
  error.value = false
  
  const cleanPassword = password.value ? password.value.trim() : ''
  const cleanPin = pin.value ? pin.value.trim() : ''
  
  const isPasswordEmpty = (loginMode.value === 'user' && !cleanPassword)
  const isPinEmpty = (loginMode.value === 'pin' && !cleanPin)

  if (isBiometricAvailable.value && (isPasswordEmpty || isPinEmpty)) {
    await biometricLogin()
    return
  }

  await executeLogin()
}

async function executeLogin() {
  try {
    const coords = await obtenerCoordenadas()
    let ipPublica = null
    try {
      const ipRes = await fetch('https://api.ipify.org?format=json')
      const ipData = await ipRes.json()
      ipPublica = ipData.ip
    } catch (e) {
      console.warn("No se pudo obtener la IP pública:", e)
    }

    const requestData = loginMode.value === 'pin' 
      ? { email: email.value, pin: pin.value, latitud: coords?.lat, longitud: coords?.lng, ipPublica } 
      : { email: email.value, password: password.value, latitud: coords?.lat, longitud: coords?.lng, ipPublica }

    const response = await axiosClient.post('/api/Auth/Login', requestData)

    const { token, userId, username, empresaID, empresaName, role: userRole, language } = response.data

    if (!token) throw new Error('Token no recibido')

    localStorage.setItem('token', token)
    localStorage.setItem('UserId', userId)
    localStorage.setItem('username', username)
    localStorage.setItem('EmpresaId', empresaID)
    localStorage.setItem('EmpresaName', empresaName)
    localStorage.setItem('UserRole', userRole)
    localStorage.setItem('Language', language || 'es')
    
    setLanguage(language || 'es')

    localStorage.setItem('SavedEmail', email.value)
    localStorage.setItem('LastLoginMode', loginMode.value)
  
    eventBus.emit('auth-changed', true)
    eventBus.emit('user-changed', username)
    eventBus.emit('role-changed', userRole)
    eventBus.emit('empresa-changed', empresaName)

    if (isBiometricAvailable.value) {
      try {
        await NativeBiometric.setCredentials({
          username: email.value,
          password: loginMode.value === 'pin' ? pin.value : password.value,
          server: "temphora.app"
        })
        localStorage.setItem('BiometricMode', loginMode.value)
      } catch (bioErr) {
        console.warn("No se pudieron guardar las credenciales biométricas:", bioErr)
      }
    }

    router.push({ name: 'homelogged' })

  } catch (err) {
    error.value = true
    const msg = err.response?.data?.message || err.response?.data || err.message
    alert('Error en Login: ' + (typeof msg === 'object' ? JSON.stringify(msg) : msg))
  }
}

async function biometricLogin() {
  try {
    const credentials = await NativeBiometric.getCredentials({
      server: "temphora.app",
      title: t('identityVerification'),
      description: t('identityVerification')
    })
    
    if (credentials && credentials.username && credentials.password) {
      email.value = credentials.username
      const savedMode = localStorage.getItem('BiometricMode') || 'user'
      loginMode.value = savedMode
      
      if (savedMode === 'pin') {
        pin.value = credentials.password
      } else {
        password.value = credentials.password
      }
      
      await executeLogin()
    }
  } catch (err) {
    console.error("Error en biometricLogin:", err)
  }
}

async function obtenerCoordenadas() {
  return new Promise(async (resolve) => {
    if (!navigator.geolocation) return resolve(null)

    navigator.geolocation.getCurrentPosition(
      (pos) => {
        resolve({
          lat: pos.coords.latitude.toFixed(6),
          lng: pos.coords.longitude.toFixed(6)
        })
      },
      async (err) => {
        try {
          const res = await fetch('https://ipapi.co/json/')
          const data = await res.json()
          if (data.latitude && data.longitude) {
            resolve({
              lat: data.latitude.toFixed(6).toString(),
              lng: data.longitude.toFixed(6).toString()
            })
          } else {
            resolve(null)
          }
        } catch (ipErr) {
          resolve(null)
        }
      },
      { enableHighAccuracy: true, timeout: 5000, maximumAge: 0 }
    )
  })
}
</script>

<style lang="scss" scoped>
.login {
  padding: 2rem;
}
.form {
  margin: 3rem auto;
  display: flex;
  flex-direction: column;
  justify-content: center;
  width: 10%;
  min-width: 315px;
  max-width: 100%;
  background: rgba(10, 25, 37, 1);
  border-radius: 5px;
  padding: 40px;
  box-shadow: 0 4px 10px 4px rgba(0, 0, 0, 0.3);
}
.form-label {
  margin-top: 2rem;
  color: white;
  margin-bottom: 0.5rem;
  &:first-of-type {
    margin-top: 0rem;
  }
}
.form-input {
  width: 100%;
  box-sizing: border-box;
  padding: 10px 15px;
  background: none;
  border: 1px solid white;
  color: white;
  &:focus {
    outline: 0;
    border-color: #1ab188;
  }
}
.form-submit {
  width: 100%;
  box-sizing: border-box;
  background: #3c55a7;
  border: none;
  color: white;
  font-weight: bold;
  margin-top: 3rem;
  padding: 1rem 0;
  cursor: pointer;
  transition: background 0.2s;
  &:hover {
    background: #0b9185;
  }
}
.error {
  margin: 1rem 0 0;
  color: #ff4a96;
}
.biometric-container {
  margin-top: 2rem;
}
.biometric-btn {
  background: none;
  border: 1px solid #1ab188;
  color: #1ab188;
  padding: 10px 20px;
  border-radius: 5px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 auto;
}
</style>
