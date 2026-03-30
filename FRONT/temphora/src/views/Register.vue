<template>
  <div class="form-page">
    <div class="form-container">
      <div class="login">
        <form action class="form" @submit.prevent="register">
          <h2 class="title text-4xl font-bold mb-4 text-blue-500">Register</h2>            

          <label class="form-label" for="#name">Name:</label>
          <input
            v-model="name"
            class="form-input"
            type="text"
            id="name"
            required
            placeholder="Name"
          >

          <label class="form-label" for="#email">Email:</label>
          <input
            v-model="email"
            class="form-input"
            type="email"
            id="email"
            required
            placeholder="Email"
          >

          <label class="form-label" for="#password">Password:</label>
          <input
            v-model="password"
            class="form-input"
            type="password"
            id="password"
            placeholder="Password"
          >

          <!-- Fechas desde / hasta -->
          <div class="flex justify-between gap-4 mt-6">
            <div class="flex flex-col w-1/2">
              <label class="form-label">Desde:</label>
              <input
                v-model="fechaDesde"
                class="form-input"
                type="date"
              >
            </div>

            <div class="flex flex-col w-1/2">
              <label class="form-label">Hasta:</label>
              <input
                v-model="fechaHasta"
                class="form-input"
                type="date"
              >
            </div>
          </div>

          <p v-if="error" class="error">You have entered the wrong email or password.</p>
          <input class="form-submit" type="submit" value="Register">
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

// Campos
const name = ref('')
const email = ref('')
const password = ref('')
const error = ref(false)

// Fechas
const fechaDesde = ref('')
const fechaHasta = ref('')

// Al montar, inicializar fechas con el primer y último día del mes actual
onMounted(() => {
  const hoy = new Date()
  const primerDia = new Date(hoy.getFullYear(), hoy.getMonth(), 1)
  const ultimoDia = new Date(hoy.getFullYear(), hoy.getMonth() + 1, 0)

  // Convertir a formato YYYY-MM-DD
  const formatear = (fecha) => fecha.toISOString().split('T')[0]
  fechaDesde.value = formatear(primerDia)
  fechaHasta.value = formatear(ultimoDia)
})

function register() {
  alert(`Registrando usuario desde ${fechaDesde.value} hasta ${fechaHasta.value}`)
}
</script>

<style lang="scss" scoped>
.login {
  padding: 2rem;
}
.title {
  text-align: center;
}
.form {
  margin: 3rem auto;
  display: flex;
  flex-direction: column;
  justify-content: center;
  width: 20%;
  min-width: 350px;
  max-width: 100%;
  background: rgba(10, 25, 37, 0.9);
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
  padding: 10px 15px;
  background: none;
  background-image: none;
  border: 1px solid white;
  color: white;
  &:focus {
    outline: 0;
    border-color: #1ab188;
  }
}
.form-submit {
  background: #3c55a7;
  border: none;
  color: white;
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
.form-page {
  background-image: url('@/assets/fondo.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  min-height: calc(100vh - var(--alto-menu) - var(--alto-footer));
  display: flex;
  align-items: center;
  justify-content: center;
}
.form-container {
  background-color: rgba(255, 255, 255, 0.8);
  padding: 2rem;
  border-radius: 8px;
}
</style>
