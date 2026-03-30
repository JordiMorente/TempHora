<template>
  <div class="max-w-3xl mx-auto mt-10 p-6 bg-white rounded-2xl shadow">
    <!-- Header -->
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-xl font-semibold">{{ t('companies') }}</h2>
      <button
        v-if="userRole === 'SUPER'"
        @click="irANuevaEmpresa"
        class="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition"
      >
        + {{ t('new_company') }}
      </button>
    </div>

    <!-- 🔍 Campo de búsqueda -->
    <div class="mb-4">
      <input
        v-model="busqueda"
        type="text"
        :placeholder="t('filter') + ' ' + t('companies').toLowerCase() + '...'"
        class="w-full border rounded-lg px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
      />
    </div>

    <!-- Tabla con altura fija -->
    <div class="border border-gray-300 rounded-lg overflow-y-auto">
      <table class="w-full border-collapse">
        <thead class="bg-gray-100">
          <tr>
            <th class="py-2 px-3 text-left border-b">ID</th>
            <th class="py-2 px-3 text-left border-b">{{ t('name') }}</th>
            <th class="py-2 px-3 text-left border-b">{{ t('language') }}</th>
            <th class="py-2 px-3 text-left border-b"></th>
          </tr>
        </thead>
        <tbody>
          <!-- Filas filtradas y paginadas -->
            <tr
              v-for="empresa in empresasPaginadas"
              :key="empresa.id"
              class="hover:bg-gray-50 h-12"
              :class="{'bg-blue-50 border-l-4 border-l-blue-500': parseInt(miEmpresaId) === empresa.id}"
            >
              <td class="py-2 px-3 border-b">{{ empresa.id }}</td>
              <td class="py-2 px-3 border-b font-medium">{{ empresa.name }}</td>
              <td class="py-2 px-3 border-b text-sm">{{ (empresa.language || 'es').toUpperCase() }}</td>
              <td class="py-2 px-3 border-b flex justify-end gap-2">
                <button
                  v-if="userRole === 'SUPER'"
                  @click="gestionarEmpresa(empresa)"
                  class="px-3 py-1 bg-green-500 text-white rounded hover:bg-green-600 transition text-sm"
                  :class="{'opacity-50 cursor-default': parseInt(miEmpresaId) === empresa.id}"
                  :disabled="parseInt(miEmpresaId) === empresa.id"
                >
                  {{ parseInt(miEmpresaId) === empresa.id ? t('managing_company') : t('manage') }}
                </button>
                <button
                  @click="editarEmpresa(empresa)"
                  class="px-2 py-1 bg-yellow-400 text-white rounded hover:bg-yellow-500 transition text-sm"
                >
                  {{ t('edit') }}
                </button>
              </td>
            </tr>

          <!-- Filas vacías para mantener siempre 10 filas -->
          <tr
            v-for="n in filasVacias"
            :key="'vacia-' + n"
            class="h-12 border-b"
          >
            <td class="py-2 px-3">&nbsp;</td>
            <td class="py-2 px-3">&nbsp;</td>
            <td class="py-2 px-3">&nbsp;</td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Cargando -->
    <div v-if="cargando" class="mt-4 text-center text-gray-500">
      {{ t('loading') }}
    </div>

    <!-- Paginador -->
    <div
      v-if="!cargando && totalPaginas > 1"
      class="flex justify-center items-center mt-6 space-x-2 flex-wrap"
    >
      <button
        @click="paginaActual--"
        :disabled="paginaActual === 1"
        class="px-3 py-1 rounded bg-gray-200 hover:bg-gray-300 disabled:opacity-50"
      >
        ←
      </button>

      <button
        v-for="n in totalPaginas"
        :key="n"
        @click="paginaActual = n"
        :class="{
          'bg-blue-600 text-white': paginaActual === n,
          'bg-gray-200 hover:bg-gray-300': paginaActual !== n
        }"
        class="px-3 py-1 rounded"
      >
        {{ n }}
      </button>

      <button
        @click="paginaActual++"
        :disabled="paginaActual === totalPaginas"
        class="px-3 py-1 rounded bg-gray-200 hover:bg-gray-300 disabled:opacity-50"
      >
        →
      </button>
    </div>

    <!-- Modal de edición -->
    <div
      v-if="empresaSeleccionada"
      class="fixed inset-0 bg-black bg-opacity-50 flex justify-center items-center"
    >
      <div class="bg-white p-6 rounded-2xl w-96">
        <h3 class="text-lg font-semibold mb-4">{{ t('edit_company') }}</h3>

        <input
          v-model="empresaSeleccionada.name"
          @input="empresaSeleccionada.name = empresaSeleccionada.name.toUpperCase()"
          class="w-full border rounded px-3 py-2 mb-4"
          :placeholder="t('name')"
        />

        <label class="block text-sm mb-1">{{ t('language') }}:</label>
        <select v-model="empresaSeleccionada.language" class="w-full border rounded px-3 py-2 mb-4">
          <option value="es">Español</option>
          <option value="ca">Català</option>
          <option value="en">English</option>
          <option value="fr">Français</option>
          <option value="it">Italiano</option>
          <option value="gl">Galego</option>
          <option value="eu">Euskara</option>
        </select>

        <div class="flex justify-end space-x-2">
          <button
            @click="empresaSeleccionada = null"
            class="px-3 py-1 rounded bg-gray-200 hover:bg-gray-300"
          >
            {{ t('cancel') }}
          </button>
          <button
            @click="guardarEmpresa"
            class="px-3 py-1 rounded bg-blue-600 text-white hover:bg-blue-700"
          >
            {{ t('save') }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import axiosClient from '../axiosClient'
import { useRouter } from 'vue-router'
import { eventBus } from '../components/eventBus'
import { useI18n } from '../i18n'

const { t } = useI18n()

const empresas = ref([])
const cargando = ref(false)
const busqueda = ref('')
const router = useRouter()
const token = localStorage.getItem('token')
const userRole = localStorage.getItem('UserRole')
const miEmpresaId = ref(parseInt(localStorage.getItem('EmpresaId') || '0'))

// Paginación
const paginaActual = ref(1)
const elementosPorPagina = 10

// Filtrado de empresas
const empresasFiltradas = computed(() => {
  if (!busqueda.value) return empresas.value
  return empresas.value.filter(e =>
    e.name.toLowerCase().includes(busqueda.value.toLowerCase())
  )
})

// Resetear página al filtrar
watch(busqueda, () => {
  paginaActual.value = 1
})

// Empresas paginadas
const empresasPaginadas = computed(() => {
  const inicio = (paginaActual.value - 1) * elementosPorPagina
  const fin = inicio + elementosPorPagina
  return empresasFiltradas.value.slice(inicio, fin)
})

// Filas vacías para mantener siempre 10 filas
const filasVacias = computed(() => {
  const count = empresasPaginadas.value.length
  return count < elementosPorPagina ? elementosPorPagina - count : 0
})

// Número total de páginas
const totalPaginas = computed(() => Math.ceil(empresasFiltradas.value.length / elementosPorPagina))

watch(paginaActual, (nueva) => {
  if (nueva < 1) paginaActual.value = 1
  if (nueva > totalPaginas.value) paginaActual.value = totalPaginas.value
})

const gestionarEmpresa = (empresa) => {
  localStorage.setItem('EmpresaId', empresa.id)
  localStorage.setItem('EmpresaName', empresa.name)
  miEmpresaId.value = empresa.id
  
  eventBus.emit('empresa-changed', empresa.name)
  eventBus.emit('auth-changed', true) // Refrescar UI (Navbar)
  
  alert(`${t('managing_company_success')}: ${empresa.name}`)
}

// Modal de edición
const empresaSeleccionada = ref(null)

const editarEmpresa = (empresa) => {
  empresaSeleccionada.value = { ...empresa, name: empresa.name.toUpperCase() }
}

// 🔹 Guardar empresa con PUT a backend
const guardarEmpresa = async () => {
  if (!empresaSeleccionada.value || !empresaSeleccionada.value.name) return

  try {
    cargando.value = true
    await axiosClient.put(
      `/api/Empresa/${empresaSeleccionada.value.id}`,
      { name: empresaSeleccionada.value.name.toUpperCase(), language: empresaSeleccionada.value.language },
      { headers: { Authorization: `Bearer ${token}` } }
    )

    const index = empresas.value.findIndex(e => e.id === empresaSeleccionada.value.id)
    if (index !== -1) {
      empresas.value[index].name = empresaSeleccionada.value.name.toUpperCase()
      empresas.value[index].language = empresaSeleccionada.value.language
    }

    empresaSeleccionada.value = null
  } catch (error) {
    console.error('Error al guardar empresa', error)
    alert(t('update_error'))
  } finally {
    cargando.value = false
  }
}

// Obtener empresas desde la API y convertir nombres a mayúsculas
const obtenerEmpresas = async () => {
  cargando.value = true
  try {
    const res = await axiosClient.get('/api/Empresa', {
      headers: { Authorization: `Bearer ${token}` }
    })
    
    let rawData = res.data.map(e => ({ ...e, name: e.name.toUpperCase() }))
    
    // Si es ADMIN, solo ve SU empresa
    if (userRole === 'ADMIN') {
      empresas.value = rawData.filter(e => e.id === miEmpresaId.value)
    } else {
      empresas.value = rawData
    }
  } catch (error) {
    console.error('Error al obtener empresas', error)
  } finally {
    cargando.value = false
  }
}

const irANuevaEmpresa = () => {
  router.push('/MantEmpresa')
}

onMounted(obtenerEmpresas)
</script>
