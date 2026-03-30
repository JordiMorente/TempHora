<template>
  <div class="min-h-screen p-6 bg-gray-100">
    <!-- Panel superior: Filtro de fechas -->
    <div class="mb-6 bg-white p-4 rounded shadow flex items-end justify-end gap-4">
      <div>
        <label class="block text-gray-700 mb-1">Desde:</label>
        <input type="date" v-model="fechaDesde" class="border rounded p-2" />
      </div>
      <div>
        <label class="block text-gray-700 mb-1">Hasta:</label>
        <input type="date" v-model="fechaHasta" class="border rounded p-2" />
      </div>
      <button
        @click="filtrar"
        class="hidden md:block bg-blue-500 text-white px-6 py-2 rounded hover:bg-blue-600 h-[42px]"
      >
        Filtrar
      </button>
    </div>

    <!-- Paneles inferiores -->
    <div class="grid grid-cols-1 md:grid-cols-[16cm_1fr] gap-6">
      <!-- Panel lateral izquierdo -->
      <div class="bg-white p-4 rounded shadow flex flex-col gap-4">
        <label class="block text-gray-700">Fecha y Hora Actual:</label>
        <div
          class="border rounded p-2 bg-gray-200 font-bold"
        >
          {{ fechaHoraActual }}
        </div>

        <!-- Botones ocupando todo el ancho -->
        <div class="flex gap-2">
          <button
            @click="marcarEntrada"
            class="flex-1 bg-green-500 text-white text-xl font-semibold rounded hover:bg-green-600 h-[2cm]"
          >
            Entrada
          </button>
          <button
            @click="marcarSalida"
            class="flex-1 bg-red-500 text-white text-xl font-semibold rounded hover:bg-red-600 h-[2cm]"
          >
            Salida
          </button>
        </div>
      </div>

      <!-- Panel derecho: tabla -->
      <div class="bg-white p-4 rounded shadow overflow-x-auto">
        <h2 class="text-xl font-bold mb-4">Registros</h2>
        <table class="min-w-full border border-gray-300">
          <thead class="bg-gray-200">
            <tr>
              <th class="border px-4 py-2">Usuario</th>
              <th class="border px-4 py-2">Fecha Entrada</th>
              <th class="border px-4 py-2">Fecha Salida</th>
              <th class="border px-4 py-2">Acciones</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(item, index) in registros" :key="index">
              <td class="border px-4 py-2">{{ item.usuario }}</td>
              <td class="border px-4 py-2">{{ item.fechaEntrada }}</td>
              <td class="border px-4 py-2">{{ item.fechaSalida }}</td>
              <td class="border px-4 py-2">
                <button
                  @click="editarRegistro(index)"
                  class="bg-yellow-400 text-white px-3 py-1 rounded hover:bg-yellow-500"
                >
                  Editar
                </button>
              </td>
            </tr>
            <tr v-if="registros.length === 0">
              <td colspan="4" class="text-center py-4 text-gray-500">
                No hay registros
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

// Filtro de fechas
const fechaDesde = ref('')
const fechaHasta = ref('')

// Fecha y hora actual
const fechaHoraActual = ref('')

// Lista de registros
const registros = ref([
  { usuario: 'Jordi Morente Ochoa', fechaEntrada: '13/10/2025, 08:00:00', fechaSalida: '13/10/2025, 17:00:00' }
])

// Actualiza la fecha y hora actual
function actualizarFechaHora() {
  const ahora = new Date()
  fechaHoraActual.value = ahora.toLocaleString()
}

// Marcar Entrada
function marcarEntrada() {
  const usuario = localStorage.getItem('username') || 'Usuario'
  const ahora = new Date().toLocaleString()
  registros.value.push({
    usuario,
    fechaEntrada: ahora,
    fechaSalida: ''
  })
}

// Marcar Salida
function marcarSalida() {
  const usuario = localStorage.getItem('username') || 'Usuario'
  const ultimo = [...registros.value].reverse().find(r => r.usuario === usuario && !r.fechaSalida)
  if (ultimo) {
    ultimo.fechaSalida = new Date().toLocaleString()
  } else {
    alert('No hay registro de entrada sin salida para este usuario.')
  }
}

// Filtrar por fechas (solo ejemplo)
function filtrar() {
  alert(`Filtrando desde ${fechaDesde.value} hasta ${fechaHasta.value}`)
}

// Editar registro
function editarRegistro(index) {
  const nuevoUsuario = prompt('Editar nombre de usuario:', registros.value[index].usuario)
  if (nuevoUsuario) {
    registros.value[index].usuario = nuevoUsuario
  }
}

onMounted(() => {
  actualizarFechaHora()
  setInterval(actualizarFechaHora, 1000)
  const hoy = new Date()
  const primerDia = new Date(hoy.getFullYear(), hoy.getMonth(), 2)
  const ultimoDia = new Date(hoy.getFullYear(), hoy.getMonth() + 1, 0)

  // Convertir a formato YYYY-MM-DD
  const formatear = (fecha) => fecha.toISOString().split('T')[0]
  fechaDesde.value = formatear(primerDia)
  fechaHasta.value = formatear(ultimoDia)
})
</script>

<style scoped>
table {
  border-collapse: collapse;
}
th,
td {
  text-align: left;
}
</style>


