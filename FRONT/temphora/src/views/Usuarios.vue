<template>
  <div class="max-w-4xl mx-auto mt-10 p-6 bg-white rounded-2xl shadow">
    <!-- Header -->
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-xl font-semibold">{{ t('employees') }}</h2>
      <button
        v-if="userRole === 'SUPER'"
        @click="irANuevoUsuario"
        class="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition"
      >
        + {{ t('new_user') }}
      </button>
    </div>

    <!-- 🔍 Campo de búsqueda -->
    <div class="mb-4">
      <input
        v-model="busqueda"
        type="text"
        :placeholder="t('filter') + ' ' + t('employees').toLowerCase() + '...'"
        class="w-full border rounded-lg px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
      />
    </div>

    <!-- Tabla con altura fija -->
    <div class="border border-gray-300 rounded-lg overflow-y-auto">
      <table class="w-full border-collapse">
        <thead class="bg-gray-100">
          <tr>
            <th class="py-2 px-3 text-left border-b">ID</th>
            <th class="py-2 px-3 text-left border-b">{{ t('user') }}</th>
            <th class="py-2 px-3 text-left border-b">{{ t('email') }}</th>
            <th class="py-2 px-3 text-left border-b">{{ t('role') }}</th>
            <th class="py-2 px-3 text-left border-b">{{ t('language') }}</th>
            <th class="py-2 px-3 text-left border-b">{{ t('status') }}</th>
            <th class="py-2 px-3 text-left border-b"></th>
          </tr>
        </thead>
        <tbody>
          <!-- Filas filtradas y paginadas -->
          <tr
            v-for="usuario in usuariosPaginados"
            :key="usuario.id"
            class="hover:bg-gray-50 h-12"
          >
            <td class="py-2 px-3 border-b">{{ usuario.id }}</td>
            <td class="py-2 px-3 border-b">{{ usuario.username }}</td>
            <td class="py-2 px-3 border-b">{{ usuario.email }}</td>
            <td class="py-2 px-3 border-b">{{ usuario.role }}</td>
            <td class="py-2 px-3 border-b text-xs font-bold">{{ (usuario.language || 'es').toUpperCase() }}</td>
            <td class="py-2 px-3 border-b">
              <span :class="usuario.isNotActive ? 'text-red-600 font-bold' : 'text-green-600 font-bold'">
                {{ usuario.isNotActive ? t('inactive_status') : t('active_status') }}
              </span>
            </td>
            <td class="py-2 px-3 border-b flex justify-end">
              <button
                @click="editarUsuario(usuario)"
                class="px-2 py-1 bg-yellow-400 text-white rounded hover:bg-yellow-500 transition"
              >
                Editar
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
            <td class="py-2 px-3">&nbsp;</td>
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
      v-if="usuarioSeleccionado"
      class="fixed inset-0 bg-black/60 backdrop-blur-sm flex justify-center items-center z-50 p-4"
    >
      <div class="bg-white rounded-3xl w-full max-w-4xl overflow-hidden shadow-2xl flex flex-col max-h-[90vh]">
        <!-- Header del Modal -->
        <div class="px-8 py-6 border-b bg-gray-50 flex justify-between items-center">
          <h3 class="text-2xl font-bold text-gray-800">{{ t('edit_user') }}: {{ usuarioSeleccionado.username }}</h3>
          <button @click="usuarioSeleccionado = null" class="text-gray-400 hover:text-gray-600 transition-colors">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        <!-- Cuerpo del Modal (2 Columnas) -->
        <div class="p-8 overflow-y-auto">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-10">
            
            <!-- Columna Izquierda: Información del Usuario -->
            <div class="space-y-6">
              <h4 class="text-xs font-black text-gray-400 uppercase tracking-widest border-b pb-2 mb-4">Información Personal</h4>
              
              <div class="space-y-4">
                <div>
                  <label class="block text-sm font-semibold text-gray-700 mb-1">{{ t('user') }}:</label>
                  <input
                    v-model="usuarioSeleccionado.username"
                    type="text"
                    disabled
                    class="w-full border border-gray-200 bg-gray-50 rounded-lg px-3 py-2 text-sm text-gray-500 cursor-not-allowed"
                  />
                </div>
                <div>
                  <label class="block text-sm font-semibold text-gray-700 mb-1">{{ t('email') }}:</label>
                  <input
                    v-model="usuarioSeleccionado.email"
                    type="email"
                    class="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm focus:ring-1 focus:ring-blue-500 outline-none"
                  />
                </div>
                <div>
                  <label class="block text-sm font-semibold text-gray-700 mb-1">{{ t('role') }}:</label>
                  <select
                    v-model="usuarioSeleccionado.role"
                    class="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm"
                  >
                    <option value="ADMIN">ADMIN</option>
                    <option value="USER">USER</option>
                    <option value="SUPER">SUPER</option>
                  </select>
                </div>
                <div>
                  <label class="block text-sm font-semibold text-gray-700 mb-1">{{ t('language') }}:</label>
                  <select
                    v-model="usuarioSeleccionado.language"
                    class="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm font-bold"
                  >
                    <option value="es">ESPAÑOL</option>
                    <option value="ca">CATALÀ</option>
                    <option value="en">ENGLISH</option>
                    <option value="fr">FRANÇAIS</option>
                    <option value="it">ITALIANO</option>
                    <option value="gl">GALEGO</option>
                    <option value="eu">EUSKARA</option>
                  </select>
                </div>
              </div>

              <!-- Estado y PIN -->
              <div class="grid grid-cols-2 gap-4 pt-4">
                <div>
                  <label class="block text-sm font-semibold text-gray-700 mb-1">{{ t('pin') }}:</label>
                  <input
                    v-model="nuevoPin"
                    type="text"
                    class="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm focus:ring-1 focus:ring-blue-500 outline-none font-mono"
                    placeholder="Cambiar PIN"
                  />
                </div>
                <div class="flex items-end">
                   <div class="flex items-center space-x-2 bg-gray-50 border border-gray-100 px-4 py-2 rounded-xl w-full">
                     <input id="active-check" v-model="usuarioSeleccionado.isNotActive" type="checkbox" class="w-4 h-4 text-blue-600 border-gray-300 rounded focus:ring-blue-500" />
                     <label for="active-check" class="text-xs font-bold text-red-600 cursor-pointer uppercase">{{ t('inactive_status') }}</label>
                   </div>
                </div>
              </div>

              <div class="pt-2">
                <label class="block text-sm font-semibold text-gray-700 mb-1">{{ t('password') }}:</label>
                <input
                  v-model="nuevaPassword"
                  type="text"
                  class="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm focus:ring-1 focus:ring-blue-500 outline-none"
                  placeholder="Introducir para cambiar"
                />
              </div>
            </div>

            <!-- Columna Derecha: Jornada y Horas Anuales -->
            <div class="space-y-8">
              
              <!-- Jornada Laboral -->
              <div class="bg-blue-50/50 p-6 rounded-2xl border border-blue-100 border-dashed">
                <h4 class="text-sm font-bold text-blue-900 mb-4 uppercase tracking-tight flex items-center gap-2">
                  <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                  </svg>
                  {{ t('work_schedule') }}
                </h4>
                
                <div class="mb-5">
                  <label class="block text-[10px] text-gray-500 uppercase font-black mb-1.5">{{ t('work_schedule') }} (Predefinida)</label>
                  <select v-model="usuarioSeleccionado.jornadaLaboralId" class="w-full border border-gray-200 bg-slate-50 rounded-lg px-3 py-2 text-sm focus:bg-white shadow-sm transition-all focus:ring-1 focus:ring-blue-500/30">
                    <option :value="null">-- {{ t('manual_entry') || 'Entrada Manual' }} --</option>
                    <option v-for="j in jornadas" :key="j.id" :value="j.id">{{ j.nombre }}</option>
                  </select>
                </div>

                <div v-if="!usuarioSeleccionado.jornadaLaboralId" class="grid grid-cols-2 gap-4 mb-5">
                  <div>
                    <label class="block text-[10px] text-gray-500 uppercase font-black mb-1.5">{{ t('schedule_type') }}</label>
                    <select v-model="usuarioSeleccionado.jornada_Type" class="w-full border border-gray-200 bg-slate-50 rounded-lg px-3 py-2 text-sm focus:bg-white shadow-sm transition-all focus:ring-1 focus:ring-blue-500/30">
                      <option value="COMPLETA">Completa</option>
                      <option value="PARCIAL">Parcial</option>
                      <option value="REDUCIDA">Reducida</option>
                    </select>
                  </div>
                </div>

                <div v-if="!usuarioSeleccionado.jornadaLaboralId" class="space-y-3">
                  <label class="block text-[10px] text-gray-500 font-black uppercase tracking-wider">Horas diarias estimadas</label>
                  <div class="grid grid-cols-4 gap-2 border-b border-gray-100 pb-3">
                    <div v-for="day in ['lunes', 'martes', 'miercoles', 'jueves', 'viernes', 'sabado', 'domingo']" :key="day">
                      <label class="block text-[8px] text-center text-gray-400 font-bold uppercase mb-1">{{ t(day.substring(0,3)) }}</label>
                      <input v-model.number="usuarioSeleccionado[day + 'Horas']" type="number" step="0.5" class="w-full border border-gray-100 bg-slate-50 rounded-lg px-1 py-1.5 text-xs text-center focus:border-blue-400 focus:bg-white outline-none shadow-inner" />
                    </div>
                    <div class="bg-blue-600 flex flex-col justify-center items-center rounded-lg shadow-md transition-transform hover:scale-105 cursor-default">
                       <span class="text-[7px] font-black text-blue-100">SUMA</span>
                       <span class="text-xs font-black text-white">{{ (usuarioSeleccionado.lunesHoras||0)+(usuarioSeleccionado.martesHoras||0)+(usuarioSeleccionado.miercolesHoras||0)+(usuarioSeleccionado.juevesHoras||0)+(usuarioSeleccionado.viernesHoras||0)+(usuarioSeleccionado.sabadoHoras||0)+(usuarioSeleccionado.domingoHoras||0) }}h</span>
                    </div>
                  </div>
                </div>
                <div v-else class="bg-blue-600/10 p-3 rounded-xl border border-blue-400 text-blue-800 text-xs font-bold text-center italic mt-2">
                   Horario vinculado a la jornada predefinida.
                </div>
              </div>

              <!-- Horas Anuales -->
              <div class="bg-gray-50 p-6 rounded-2xl border border-gray-200 shadow-inner">
                <h4 class="text-sm font-bold text-gray-800 mb-4 uppercase tracking-widest flex items-center gap-2">
                  <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-teal-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" />
                  </svg>
                  {{ t('annual_hours') }}
                </h4>
                
                <!-- Lista de horas ya configuradas -->
                <div v-if="horasAnuales.length > 0" class="mb-4 space-y-2 max-h-40 overflow-y-auto pr-1">
                  <div v-for="h in horasAnuales" :key="h.id" class="flex justify-between items-center transition-all bg-white p-3 rounded-xl border border-gray-100 shadow-sm hover:border-teal-200 group">
                    <div class="flex items-center gap-3">
                      <div class="w-8 h-8 rounded-full bg-teal-50 flex items-center justify-center text-teal-700 font-bold text-[10px]">{{ h.year }}</div>
                      <span class="font-black text-gray-700 text-sm">{{ h.totalHours }}h</span>
                    </div>
                    <button @click="eliminarHorasAnuales(h.year)" class="text-gray-300 hover:text-red-500 transition-colors p-1 opacity-0 group-hover:opacity-100">
                      <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                      </svg>
                    </button>
                  </div>
                </div>
                <div v-else class="text-xs text-gray-400 italic mb-4 bg-white/50 py-4 text-center rounded-xl border border-dashed border-gray-200">
                  {{ t('no_hours_configured') }}.
                </div>

                <!-- Formulario rápido para añadir/actualizar -->
                <div class="flex gap-2 items-end pt-2">
                  <div class="w-1/3">
                    <label class="block text-[8px] text-gray-400 uppercase font-black mb-1">{{ t('year') }}</label>
                    <input v-model="nuevoAño" type="number" class="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm focus:ring-1 focus:ring-teal-500 outline-none" placeholder="2026" />
                  </div>
                  <div class="flex-1">
                    <label class="block text-[8px] text-gray-400 uppercase font-black mb-1">{{ t('hours') }}</label>
                    <input v-model="nuevasHoras" type="number" class="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm focus:ring-1 focus:ring-teal-500 outline-none" placeholder="1800" />
                  </div>
                  <button @click="guardarHorasAnuales" class="bg-teal-600 text-white px-4 py-2 rounded-lg hover:bg-teal-700 transition shadow-lg shadow-teal-600/20 active:scale-95">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
                    </svg>
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Barra Inferior con Botones -->
        <div class="px-8 py-6 border-t bg-gray-50 flex justify-end items-center space-x-4">
          <button
            @click="usuarioSeleccionado = null"
            class="px-6 py-3 rounded-xl text-sm font-bold text-gray-600 hover:bg-gray-200 transition-colors"
          >
            {{ t('cancel') }}
          </button>
          <button
            @click="guardarUsuario"
            class="px-8 py-3 rounded-xl text-sm font-black text-white bg-blue-600 shadow-xl shadow-blue-600/30 hover:bg-blue-700 active:scale-95 transition-all"
          >
            <span v-if="!cargando">{{ t('save') }}</span>
            <span v-else class="flex items-center gap-2">
              <svg class="animate-spin h-4 w-4 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
              </svg>
              {{ t('saving') }}
            </span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, onBeforeUnmount } from 'vue'
import axiosClient from '../axiosClient'
import { useRouter } from 'vue-router'
import { eventBus } from '../components/eventBus'
import { useI18n } from '../i18n'

const { t } = useI18n()

const usuarios = ref([])
const cargando = ref(false)
const busqueda = ref('')
const nuevoPin = ref('')
const nuevaPassword = ref('')
const jornadas = ref([])
const router = useRouter()
const token = localStorage.getItem('token')
const miEmpresaId = ref(parseInt(localStorage.getItem('EmpresaId') || '0'))
const userRole = localStorage.getItem('UserRole')

// Gestión de horas anuales
const horasAnuales = ref([])
const nuevoAño = ref(new Date().getFullYear())
const nuevasHoras = ref('')

// Paginación
const paginaActual = ref(1)
const elementosPorPagina = 10

// Filtrado de usuarios por username o mail
const usuariosFiltrados = computed(() => {
  if (!busqueda.value) return usuarios.value
  return usuarios.value.filter(u =>
    u.username.toLowerCase().includes(busqueda.value.toLowerCase()) ||
    u.email.toLowerCase().includes(busqueda.value.toLowerCase())
  )
})

// Resetear página al filtrar
watch(busqueda, () => {
  paginaActual.value = 1
})

// Usuarios paginados
const usuariosPaginados = computed(() => {
  const inicio = (paginaActual.value - 1) * elementosPorPagina
  const fin = inicio + elementosPorPagina
  return usuariosFiltrados.value.slice(inicio, fin)
})

// Filas vacías para mantener siempre 10 filas
const filasVacias = computed(() => {
  const count = usuariosPaginados.value.length
  return count < elementosPorPagina ? elementosPorPagina - count : 0
})

// Número total de páginas
const totalPaginas = computed(() => Math.ceil(usuariosFiltrados.value.length / elementosPorPagina))

watch(paginaActual, (nueva) => {
  if (nueva < 1) paginaActual.value = 1
  if (nueva > totalPaginas.value) paginaActual.value = totalPaginas.value
})

// Modal de edición
const usuarioSeleccionado = ref(null)

const editarUsuario = async (usuario) => {
  usuarioSeleccionado.value = { ...usuario }
  nuevoPin.value = ''
  nuevaPassword.value = ''
  await obtenerHorasAnuales(usuario.id)
}

async function obtenerHorasAnuales(userId) {
  try {
    const res = await axiosClient.get(`/api/Usuario/${userId}/AnnualHours`, {
      headers: { Authorization: `Bearer ${token}` }
    })
    horasAnuales.value = res.data
  } catch (e) {
    console.error("Error cargando horas:", e)
  }
}

async function guardarHorasAnuales() {
  if (!nuevoAño.value || !nuevasHoras.value) return
  if (!usuarioSeleccionado.value) return

  try {
    await axiosClient.post(`/api/Usuario/${usuarioSeleccionado.value.id}/AnnualHours`, {
      year: nuevoAño.value,
      totalHours: nuevasHoras.value
    }, {
      headers: { Authorization: `Bearer ${token}` }
    })
    await obtenerHorasAnuales(usuarioSeleccionado.value.id)
    nuevasHoras.value = ''
  } catch (e) {
    alert("Error al guardar horas anuales")
  }
}

async function eliminarHorasAnuales(year) {
  if (!confirm(t('confirm_delete_hours'))) return
  try {
    await axiosClient.delete(`/api/Usuario/${usuarioSeleccionado.value.id}/AnnualHours/${year}`, {
      headers: { Authorization: `Bearer ${token}` }
    })
    await obtenerHorasAnuales(usuarioSeleccionado.value.id)
  } catch (e) {
    alert(t('delete_error'))
  }
}

// Guardar usuario con PUT
const guardarUsuario = async () => {
  if (!usuarioSeleccionado.value) return

  try {
    cargando.value = true
    await axiosClient.put(
      `/api/Usuario/${usuarioSeleccionado.value.id}`,
      {
        ...usuarioSeleccionado.value,
        pin: nuevoPin.value || null,
        password: nuevaPassword.value || null
      },
      { headers: { Authorization: `Bearer ${token}` } }
    )

    // Actualizar lista local
    const index = usuarios.value.findIndex(u => u.id === usuarioSeleccionado.value.id)
    if (index !== -1) {
      usuarios.value[index] = { ...usuarioSeleccionado.value }
    }

    usuarioSeleccionado.value = null
    alert(t('update_success'))
  } catch (error) {
    console.error('Error al guardar usuario', error)
    alert(t('update_error'))
  } finally {
    cargando.value = false
  }
}

// Obtener usuarios desde la API
const obtenerUsuarios = async () => {
  const currentRole = localStorage.getItem('UserRole')
  const currentEmpId = parseInt(localStorage.getItem('EmpresaId') || '0')
  miEmpresaId.value = currentEmpId

  cargando.value = true
  try {
    // Cargar jornadas también
    try {
      const resJ = await axiosClient.get(`/api/JornadaLaboral?empresaId=${currentEmpId}`)
      jornadas.value = resJ.data
    } catch(e) { console.error("Error cargando jornadas", e) }

    const res = await axiosClient.get('/api/Usuario', {
      headers: { Authorization: `Bearer ${token}` }
    })
    
    let rawData = res.data
    
    // Filtrado inteligente
    if (currentRole === 'ADMIN' || (currentRole === 'SUPER' && currentEmpId > 0)) {
      usuarios.value = rawData.filter(u => {
        const uId = parseInt(u.idEmpresa || u.empresaID || u.empresaId || u.idempresa || '0')
        return uId === currentEmpId
      })
    } else {
      usuarios.value = rawData
    }
  } catch (error) {
    console.error('Error al obtener usuarios', error)
  } finally {
    cargando.value = false
  }
}

const irANuevoUsuario = () => {
  router.push('/MantUsuario')
}

onMounted(() => {
  obtenerUsuarios()
  
  eventBus.on('empresa-changed', () => {
    miEmpresaId.value = parseInt(localStorage.getItem('EmpresaId') || '0')
    obtenerUsuarios()
  })
})

onBeforeUnmount(() => {
  eventBus.off('empresa-changed')
})
</script>
