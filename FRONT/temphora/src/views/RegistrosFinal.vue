<template>
  <div class="flex flex-col bg-gray-100 p-4 h-screen overflow-hidden">
    <!-- Panel superior: Filtro -->
    <div class="bg-white p-4 rounded shadow flex flex-wrap items-end justify-between gap-4 mb-4">
      <div class="flex items-end gap-3 flex-wrap">
        <div v-if="userRole !== 'USER' && !isMobile">
          <label class="block text-gray-700 mb-1 text-sm font-semibold">{{ t('employees') }}:</label>
          <select v-model="usuarioFiltro" @change="filtrar" class="border rounded p-1.5 text-sm bg-white min-w-[150px] w-full md:w-auto">
            <option :value="0">-- {{ t('all_users') }} --</option>
            <option v-for="u in usuariosEmpresa" :key="u.id" :value="u.id">
              {{ u.username }}
            </option>
          </select>
        </div>
        <div>
          <label class="block text-gray-700 mb-1 text-sm font-semibold">{{ t('from') }}:</label>
          <input type="date" v-model="fechaDesde" @change="filtrar" class="border rounded p-1.5 text-sm w-full md:w-auto" />
        </div>
        <div>
          <label class="block text-gray-700 mb-1 text-sm font-semibold">{{ t('to') }}:</label>
          <input type="date" v-model="fechaHasta" @change="filtrar" class="border rounded p-1.5 text-sm w-full md:w-auto" />
        </div>
        <button @click="filtrar" class="hidden md:block bg-blue-500 text-white px-6 py-2 rounded hover:bg-blue-600 h-[38px] text-sm">
          {{ t('filter') }}
        </button>
      </div>
    </div>

    <!-- Zona de listado: Tabla en Desktop, Cards en Móvil -->
    <div class="bg-gray-100 md:bg-white p-0 md:p-4 rounded shadow-none md:shadow flex flex-col flex-grow overflow-hidden">
      <div class="flex justify-between items-center mb-4 px-2 md:px-0">
        <h2 class="text-lg md:text-xl font-bold">{{ t('records_list') }}</h2>
        <div class="flex items-center gap-3">
          <button 
            v-if="userRole !== 'USER' && !isMobile"
            @click="verificarTodos" 
            class="bg-red-600 text-white px-4 py-1.5 rounded hover:bg-red-700 text-sm font-semibold"
          >
            {{ t('verifiedAndAccepted') }}
          </button>
          <div v-if="!isMobile" class="text-xs font-semibold text-gray-500 bg-gray-200 px-2 py-1 rounded uppercase">
            {{ empresaNombre }}
          </div>
          <button 
            v-if="!isMobile"
            @click="exportarExcel" 
            class="bg-green-600 text-white px-4 py-1.5 rounded hover:bg-green-700 text-sm font-semibold"
          >
            {{ t('export') }}
          </button>
        </div>
      </div>
      
      <!-- Listado Móvil (Cards) -->
      <div v-if="isMobile" class="flex-1 overflow-y-auto space-y-3 px-2 pb-4">
        <div 
          v-for="(item, index) in registrosPaginados" 
          :key="index"
          class="bg-white p-4 rounded-xl shadow-sm border border-gray-200 flex justify-between items-center"
        >
          <div class="flex items-center gap-3">
            <div class="space-y-1">
            <div class="flex items-center gap-2">
              <span 
                class="px-2 py-0.5 rounded-full text-[10px] uppercase font-bold tracking-wider"
                :class="item.tipo === 'entrada' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'"
              >
                {{ item.tipo === 'entrada' ? t('entry') : t('exit') }}
              </span>
              <span class="text-xs text-teal-600 font-semibold italic">{{ item.motivoTexto }}</span>
            </div>
            <div class="text-xs font-bold text-gray-500" v-if="userRole !== 'USER'">{{ item.UsuarioNombre }}</div>
            <div class="text-sm font-medium text-gray-800">{{ item.fechaHora }}</div>
          </div>
        </div>
          
          <button 
            v-if="!item.isNotUpdated && !item.IsNotUpdated"
            @click="editarRegistro(index)" 
            class="w-10 h-10 bg-yellow-400 text-white rounded-full shadow-md flex items-center justify-center hover:bg-yellow-500 active:scale-95 transition-all"
          >
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15.232 5.232l3.536 3.536m-2.036-5.036a2.5 2.5 0 113.536 3.536L6.5 21.036H3v-3.572L16.732 3.732z" />
            </svg>
          </button>
          <div v-else class="w-10 h-10 bg-green-100 text-green-600 rounded-full flex items-center justify-center border border-green-300 shadow-sm" title="Aceptado">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" viewBox="0 0 20 20" fill="currentColor">
              <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clip-rule="evenodd" />
            </svg>
          </div>
        </div>
        <div v-if="registros.length === 0" class="text-center py-10 text-gray-500 italic">{{ t('no_records') }}</div>
      </div>

      <!-- Listado Escritorio (Tabla) -->
      <div v-else class="flex-1 overflow-y-auto hidden md:block">
        <table class="min-w-full border border-gray-300 text-sm">
          <thead class="bg-gray-200 sticky top-0">
            <tr>
              <th v-if="userRole !== 'USER' && !isMobile" class="border px-4 py-2 text-center w-[40px]">
                <input type="checkbox" @change="toggleSeleccionarTodos" :checked="todosSeleccionados" class="w-4 h-4" />
              </th>
              <th class="border px-4 py-2 text-left">{{ t('type') }}</th>
              <th v-if="userRole === 'SUPER' && !isMobile" class="border px-4 py-2 text-left">{{ t('companies') }}</th>
              <th v-if="userRole !== 'USER' && !isMobile" class="border px-4 py-2 text-left">{{ t('user') }}</th>
              <th class="border px-4 py-2 text-left">{{ t('reason') }}</th>
              <th class="border px-4 py-2 text-left">{{ t('date_time') }}</th>
              <th class="border px-4 py-2 text-center w-[50px]">{{ t('action') }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(item, index) in registrosPaginados" :key="index" :class="{'bg-blue-50': registrosSeleccionados.includes(item.id)}" class="hover:bg-gray-50">
              <td v-if="userRole !== 'USER' && !isMobile" class="border px-4 py-2 text-center">
                <input 
                  type="checkbox" 
                  v-if="!item.isNotUpdated && !item.IsNotUpdated"
                  :value="item.id" 
                  v-model="registrosSeleccionados" 
                  class="w-4 h-4" 
                />
              </td>
              <td class="border px-4 py-2">
                <span :class="{'text-green-600 font-semibold': item.tipo === 'entrada', 'text-red-600 font-semibold': item.tipo === 'salida'}">
                  {{ item.tipo === 'entrada' ? t('entry') : t('exit') }}
                </span>
              </td>
              <td v-if="userRole === 'SUPER' && !isMobile" class="border px-4 py-2 text-xs">
                {{ item.EmpresaNombre }}
              </td>
              <td v-if="userRole !== 'USER' && !isMobile" class="border px-4 py-2 font-semibold text-xs">
                {{ item.UsuarioNombre }}
              </td>
              <td class="border px-4 py-2">
                <span class="text-teal-600 font-medium">{{ item.motivoTexto }}</span>
              </td>
              <td class="border px-4 py-2">{{ item.fechaHora }}</td>
              <td class="border px-2 py-2 text-center">
                <button 
                  v-if="!item.isNotUpdated && !item.IsNotUpdated"
                  @click="editarRegistro(index)" 
                  class="bg-yellow-400 text-white px-3 py-1 rounded hover:bg-yellow-500 text-sm flex items-center gap-1 mx-auto"
                >
                  <span>{{ t('edit') }}</span>
                </button>
                <div v-else class="text-green-600 flex items-center justify-center gap-1 font-bold text-xs bg-green-50 px-3 py-1 rounded border border-green-200 w-fit mx-auto">
                   <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" viewBox="0 0 20 20" fill="currentColor">
                      <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clip-rule="evenodd" />
                    </svg>
                   <span>{{ t('accepted') }}</span>
                </div>
              </td>
            </tr>
            <tr v-if="registros.length === 0">
              <td colspan="4" class="text-center py-4 text-gray-500">{{ t('no_records') }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Paginación -->
      <div v-if="totalPaginas > 1" class="flex justify-center items-center gap-2 mt-4">
        <button @click="paginaActual--" :disabled="paginaActual === 1" class="px-3 py-1 bg-gray-300 rounded disabled:opacity-50">◀</button>
        <span class="font-semibold">{{ t('page') }} {{ paginaActual }} {{ t('of') }} {{ totalPaginas }}</span>
        <button @click="paginaActual++" :disabled="paginaActual === totalPaginas" class="px-3 py-1 bg-gray-300 rounded disabled:opacity-50">▶</button>
      </div>
    </div>

    <!-- Modal para Editar Registro (Copiado de Homelogged) -->
    <div v-if="mostrarModalEditar" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
      <div class="bg-white p-6 rounded-lg shadow-xl w-full max-w-sm">
        <h3 class="text-xl font-bold mb-4">{{ t('edit_record') }}</h3>
        <div class="mb-4">
          <label class="block text-gray-700 font-semibold mb-1">{{ t('date_time') }} (D):</label>
          <input type="date" v-model="nuevaFechaEdit" class="w-full border rounded p-2" />
        </div>
        <div class="mb-4">
          <label class="block text-gray-700 font-semibold mb-1">{{ t('date_time') }} (T):</label>
          <input type="time" step="1" v-model="nuevaHoraEdit" class="w-full border rounded p-2" />
        </div>
        <div class="mb-6">
          <label class="block text-gray-700 font-semibold mb-1">{{ t('reason') }}:</label>
          <select v-model="motivoEdit" class="w-full border rounded p-2">
            <option :value="null">-- {{ t('not_specified') }} --</option>
            <option v-for="m in motivos" :key="m.id" :value="m.id">{{ m.texto }}</option>
          </select>
        </div>
        <div class="mb-6">
          <label class="block text-gray-700 font-semibold mb-1">{{ t('type') }}:</label>
          <select v-model="tipoEdit" class="w-full border rounded p-2">
            <option value="entrada">{{ t('entry') }}</option>
            <option value="salida">{{ t('exit') }}</option>
          </select>
        </div>

        <!-- 🔹 Bloqueo de edición (Solo ADMIN/SUPER y NO Móvil) -->
        <div v-if="userRole !== 'USER' && !isMobile" class="mb-6 flex items-center gap-2">
          <input type="checkbox" id="lockRecord" v-model="isNotUpdatedEdit" class="w-4 h-4" />
          <label for="lockRecord" class="text-sm font-semibold text-red-600">{{ t('verifiedAndAccepted') }}</label>
        </div>
        
        <div class="flex justify-end gap-2">
          <button @click="mostrarModalEditar = false" class="px-4 py-2 bg-gray-300 rounded hover:bg-gray-400">{{ t('cancel') }}</button>
          <button @click="guardarEdicion" class="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700">{{ t('save') }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import axiosClient from '../axiosClient'
import axios from 'axios'
import { eventBus } from '../components/eventBus'
import { useI18n } from '../i18n'
import * as XLSX from 'xlsx'

const { t } = useI18n()

const isMobile = ref(window.innerWidth <= 768)
const fechaDesde = ref('')
const fechaHasta = ref('')
const registros = ref([])
const motivos = ref([])
const paginaActual = ref(1)
const registrosPorPagina = 15
const empresaNombre = ref(localStorage.getItem('EmpresaName') || '')
const usuariosEmpresa = ref([])
const userRole = localStorage.getItem('UserRole')
const usuarioFiltro = ref((userRole !== 'USER' && !isMobile.value) ? 0 : parseInt(localStorage.getItem('UserId') || '0'))
const token = localStorage.getItem('token')

function handleResize() {
  isMobile.value = window.innerWidth <= 768
}

const mostrarModalEditar = ref(false)
const registroAEditar = ref(null)
const nuevaFechaEdit = ref('')
const nuevaHoraEdit = ref('')
const motivoEdit = ref(null)
const tipoEdit = ref('')
const isNotUpdatedEdit = ref(false)

const currentUsuarioId = parseInt(localStorage.getItem('UserId') || '0')
const registrosSeleccionados = ref([])

async function cargarUsuariosPorEmpresa() {
  if (userRole === 'USER') return;
  try {
    const res = await axiosClient.get('/api/Usuario', {
      headers: { Authorization: `Bearer ${token}` }
    })
    const rawUsers = res.data;
    const currentEmpId = parseInt(localStorage.getItem('EmpresaId') || '0')

    if (userRole === 'ADMIN' || (userRole === 'SUPER' && currentEmpId > 0)) {
       usuariosEmpresa.value = rawUsers.filter(u => {
         const uId = parseInt(u.idEmpresa || u.empresaID || u.empresaId || u.idempresa || '0')
         return uId === currentEmpId
       })
    } else {
       usuariosEmpresa.value = rawUsers
    }
  } catch (e) {}
}

async function cargarMotivos() {
  try {
    const lang = localStorage.getItem('Language') || 'es'
    const response = await axiosClient.get(`/api/Motivos?lang=${lang}`)
    motivos.value = response.data
  } catch (e) {}
}

async function cargarRegistros() {
  const currentRole = localStorage.getItem('UserRole')
  const currentEmpId = parseInt(localStorage.getItem('EmpresaId') || '0')
  const lang = localStorage.getItem('Language') || 'es'

  // Determinar endpoint
  let endpoint = `/api/Registros/${currentUsuarioId}?lang=${lang}`

  // Solo permitimos ver otros usuarios o toda la empresa si el rol no es USER y NO estamos en móvil
  if (userRole !== 'USER' && !isMobile.value) {
    if (usuarioFiltro.value === 0) {
      if (userRole === 'ADMIN' || (userRole === 'SUPER' && currentEmpId > 0)) {
        endpoint = `/api/Registros/Empresa/${currentEmpId}?lang=${lang}`
      } else if (userRole === 'SUPER') {
        endpoint = `/api/Registros/All?lang=${lang}`
      }
    } else {
      endpoint = `/api/Registros/${usuarioFiltro.value}?lang=${lang}`
    }
  }

  try {
    // Añadimos filtros de fecha a la URL si existen
    if (fechaDesde.value) endpoint += `&from=${fechaDesde.value}`
    if (fechaHasta.value) endpoint += `&to=${fechaHasta.value}`

    const response = await axiosClient.get(endpoint)
    
    // Mapear resultados
    registros.value = response.data.map(r => {
      const fString = r.FechaHora || r.fechaHora || ''
      return {
        ...r,
        fechaHora: formatearFechaHora(new Date(fString + (fString.endsWith('Z') ? '' : 'Z'))),
        motivoTexto: r.MotivoTexto || r.motivoTexto || '',
        isNotUpdated: r.IsNotUpdated === true || r.isNotUpdated === true
      }
    })
  } catch (e) {}
}

function formatearFechaHora(d) {
  return `${String(d.getDate()).padStart(2, '0')}/${String(d.getMonth() + 1).padStart(2, '0')}/${d.getFullYear()} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:${String(d.getSeconds()).padStart(2, '0')}`
}

function parsearFecha(fechaStr) {
  const [fecha, hora] = fechaStr.split(' ')
  const [dia, mes, anio] = fecha.split('/')
  const [hh, mm, ss] = hora.split(':')
  return new Date(Number(anio), Number(mes) - 1, Number(dia), Number(hh), Number(mm), Number(ss))
}

const registrosFiltrados = computed(() => {
  let filtrados = registros.value

  // Filtro por Usuario (API .NET usa UsuarioId con mayúscula)
  if (usuarioFiltro.value !== 0) {
    filtrados = filtrados.filter(r => {
      const rUid = parseInt(r.UsuarioId || r.usuarioId || r.idUsuario || r.userId || r.idusuario || '0')
      return rUid === parseInt(usuarioFiltro.value)
    })
  }

  // Filtro por Fecha
  if (!fechaDesde.value || !fechaHasta.value) return filtrados

  const [y1, m1, d1] = fechaDesde.value.split('-').map(Number)
  const [y2, m2, d2] = fechaHasta.value.split('-').map(Number)
  const fDesde = new Date(y1, m1 - 1, d1, 0, 0, 0)
  const fHasta = new Date(y2, m2 - 1, d2, 23, 59, 59)
  return filtrados.filter(r => {
    const f = parsearFecha(r.fechaHora)
    return f >= fDesde && f <= fHasta
  })
})

const registrosOrdenados = computed(() => {
  return [...registrosFiltrados.value].sort((a, b) => {
    return parsearFecha(b.fechaHora) - parsearFecha(a.fechaHora)
  })
})
const totalPaginas = computed(() => Math.ceil(registrosOrdenados.value.length / registrosPorPagina))
const registrosPaginados = computed(() => {
  const start = (paginaActual.value - 1) * registrosPorPagina
  return registrosOrdenados.value.slice(start, start + registrosPorPagina)
})

const todosSeleccionados = computed(() => {
  const verificables = registrosFiltrados.value.filter(r => !r.isNotUpdated && !r.IsNotUpdated)
  return verificables.length > 0 && registrosSeleccionados.value.length === verificables.length
})

function toggleSeleccionarTodos() {
  if (todosSeleccionados.value) {
    registrosSeleccionados.value = []
  } else {
    registrosSeleccionados.value = registrosFiltrados.value
      .filter(r => !r.isNotUpdated && !r.IsNotUpdated)
      .map(r => r.id)
  }
}

async function verificarTodos() {
  if (registrosSeleccionados.value.length === 0) {
    alert(t('select_record_verify'))
    return
  }

  if (!confirm(t('confirm_bulk_verify'))) return

  try {
    await axiosClient.post('/api/Registros/BulkVerify', registrosSeleccionados.value)
    registrosSeleccionados.value = []
    await cargarRegistros()
    alert(t('bulk_verify_success'))
  } catch (error) {
    console.error("Error en bulk verify:", error)
    alert(t('bulk_verify_error'))
  }
}

async function filtrar() {
  await cargarRegistros()
  paginaActual.value = 1
}

function editarRegistro(index) {
  const reg = registrosOrdenados.value[index]
  registroAEditar.value = reg
  const d = parsearFecha(reg.fechaHora)
  nuevaFechaEdit.value = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
  nuevaHoraEdit.value = `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:${String(d.getSeconds()).padStart(2, '0')}`
  motivoEdit.value = reg.motivoId
  tipoEdit.value = reg.tipo
  isNotUpdatedEdit.value = reg.isNotUpdated || false
  mostrarModalEditar.value = true
}

async function guardarEdicion() {
  try {
    const [y, m, d] = nuevaFechaEdit.value.split('-').map(Number)
    const [hh, mm, ss] = nuevaHoraEdit.value.split(':').map(Number)
    const fechaLocal = new Date(y, m - 1, d, hh, mm, ss || 0)
    await axiosClient.put(`/api/Registros/${registroAEditar.value.id}`, {
      fechaHora: fechaLocal.toISOString(),
      latitud: registroAEditar.value.latitud,
      longitud: registroAEditar.value.longitud,
      motivoId: motivoEdit.value,
      isNotUpdated: isNotUpdatedEdit.value,
      tipo: tipoEdit.value
    })
    mostrarModalEditar.value = false
    await cargarRegistros()
  } catch (e) {
    alert(t('update_error'))
  }
}

function exportarExcel() {
  const lista = [...registrosFiltrados.value]

  if (lista.length === 0) {
    alert(t('no_data_export'))
    return
  }

  const data = lista.map(r => ({
    [t('type')]: r.tipo === 'entrada' ? t('entry') : t('exit'),
    [t('companies')]: r.EmpresaNombre,
    [t('user')]: r.UsuarioNombre,
    [t('reason')]: r.motivoTexto,
    [t('date_time')]: r.fechaHora,
    'Latitud': r.LatitudOriginal || r.latitud || '',
    'Longitud': r.LongitudOriginal || r.longitud || ''
  }))

  const ws = XLSX.utils.json_to_sheet(data)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, t('records'))
  XLSX.writeFile(wb, `Registros_${fechaDesde.value}_a_${fechaHasta.value}.xlsx`)
}

onMounted(async () => {
  window.addEventListener('resize', handleResize)
  
  // Rerescar contexto actual
  const currentRole = localStorage.getItem('UserRole')
  const currentEmpId = parseInt(localStorage.getItem('EmpresaId') || '0')
  const currentUid = parseInt(localStorage.getItem('UserId') || '0')

  // Reiniciar filtro basado en contexto fresco
  if (currentRole !== 'USER' && !isMobile.value) {
    usuarioFiltro.value = 0 // Todos por defecto en PC para admins
  } else {
    usuarioFiltro.value = currentUid
  }

  const hoy = new Date()
  const aYMD = (f) => `${f.getFullYear()}-${String(f.getMonth() + 1).padStart(2, '0')}-${String(f.getDate()).padStart(2, '0')}`
  fechaDesde.value = aYMD(hoy)
  fechaHasta.value = aYMD(hoy)

  await cargarMotivos()
  await cargarUsuariosPorEmpresa()
  await cargarRegistros()

  // Listener para cambios en caliente
  eventBus.on('empresa-changed', async (newName) => {
    empresaNombre.value = newName
    if (localStorage.getItem('UserRole') !== 'USER' && !isMobile.value) {
      usuarioFiltro.value = 0
    }
    await cargarUsuariosPorEmpresa()
    await cargarRegistros()
  })
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  eventBus.off('empresa-changed')
})
</script>
