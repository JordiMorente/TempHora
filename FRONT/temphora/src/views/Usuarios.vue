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
      class="fixed inset-0 bg-black bg-opacity-50 flex justify-center items-center"
    >
      <div class="bg-white p-6 rounded-2xl w-96">
        <h3 class="text-lg font-semibold mb-4">{{ t('edit_user') }}</h3>

        <input
          v-model="usuarioSeleccionado.username"
          class="w-full border rounded px-3 py-2 mb-2"
          :placeholder="t('user')"
        />

        <input
          v-model="usuarioSeleccionado.email"
          type="email"
          class="w-full border rounded px-3 py-2 mb-2"
          :placeholder="t('email')"
        />

        <select
          v-model="usuarioSeleccionado.role"
          class="w-full border rounded px-3 py-2 mb-4"
        >
          <option value="USER">USER</option>
          <option value="ADMIN">ADMIN</option>
          <option value="SUPER">SUPER</option>
        </select>

        <label class="block text-sm font-medium mb-1">{{ t('language') }}:</label>
        <select v-model="usuarioSeleccionado.language" class="w-full border rounded px-3 py-2 mb-4">
          <option value="es">Español</option>
          <option value="ca">Català</option>
          <option value="en">English</option>
          <option value="fr">Français</option>
          <option value="it">Italiano</option>
          <option value="gl">Galego</option>
          <option value="eu">Euskara</option>
        </select>

        <label class="block text-sm font-medium mb-1">{{ t('change_pin') }} ({{ t('optional') }}):</label>
        <input
          v-model="nuevoPin"
          type="text"
          class="w-full border rounded px-3 py-2 mb-4"
          :placeholder="t('pin')"
          maxlength="10"
        />

        <label class="block text-sm font-medium mb-1">{{ t('new_password') }} ({{ t('optional') }}):</label>
        <input
          v-model="nuevaPassword"
          type="password"
          class="w-full border rounded px-3 py-2 mb-4"
          :placeholder="t('password')"
        />

        <div class="flex items-center mb-6">
          <input
            v-model="usuarioSeleccionado.isNotActive"
            type="checkbox"
            id="isNotActive"
            class="mr-2"
          />
          <label for="isNotActive" class="text-sm font-semibold text-red-600">{{ t('inactive_status') }}</label>
        </div>

        <!-- 🕒 Sección de Horas Anuales -->
        <div class="border-t pt-4 mt-4">
          <h4 class="text-sm font-bold text-gray-700 mb-2 uppercase tracking-tight">{{ t('annual_hours') }}</h4>
          
          <!-- Lista de horas ya configuradas -->
          <div v-if="horasAnuales.length > 0" class="mb-3 space-y-1 max-h-32 overflow-y-auto border rounded p-2 bg-gray-50">
            <div v-for="h in horasAnuales" :key="h.id" class="flex justify-between items-center text-xs bg-white p-1.5 rounded border shadow-sm">
              <span class="font-bold">{{ t('year') }} {{ h.year }}:</span>
              <div class="flex items-center gap-2">
                <span>{{ h.totalHours }}h</span>
                <button @click="eliminarHorasAnuales(h.year)" class="text-red-500 hover:text-red-700">
                  <svg xmlns="http://www.w3.org/2000/svg" class="h-3 w-3" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                  </svg>
                </button>
              </div>
            </div>
          </div>
          <div v-else class="text-[10px] text-gray-500 italic mb-2 px-1">{{ t('no_hours_configured') }}.</div>

          <!-- Formulario rápido para añadir/actualizar -->
          <div class="flex gap-2 items-end">
            <div class="flex-1">
              <label class="block text-[10px] text-gray-500 uppercase font-semibold">{{ t('year') }}</label>
              <input v-model="nuevoAño" type="number" class="w-full border rounded px-2 py-1 text-sm" placeholder="2025" />
            </div>
            <div class="flex-1">
              <label class="block text-[10px] text-gray-500 uppercase font-semibold">{{ t('hours') }}</label>
              <input v-model="nuevasHoras" type="number" class="w-full border rounded px-2 py-1 text-sm" placeholder="1800" />
            </div>
            <button @click="guardarHorasAnuales" class="bg-teal-600 text-white px-3 py-1 rounded hover:bg-teal-700 transition h-[30px] flex items-center justify-center">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
              </svg>
            </button>
          </div>
        </div>

        <div class="flex justify-end space-x-2 mt-6 border-t pt-4">
          <button
            @click="usuarioSeleccionado = null"
            class="px-3 py-1 rounded bg-gray-200 hover:bg-gray-300"
          >
            {{ t('cancel') }}
          </button>
          <button
            @click="guardarUsuario"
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
    const res = await axiosClient.get('/api/Usuario', {
      headers: { Authorization: `Bearer ${token}` }
    })
    
    let rawData = res.data
    
    // Filtrado inteligente:
    // Si es ADMIN -> Siempre filtra por su empresa
    // Si es SUPER -> Solo filtra si hay una empresa seleccionada (valor > 0)
    if (currentRole === 'ADMIN' || (currentRole === 'SUPER' && currentEmpId > 0)) {
      usuarios.value = rawData.filter(u => {
        // Intentamos obtener el ID de empresa de cualquier campo posible
        const uId = parseInt(u.idEmpresa || u.empresaID || u.empresaId || u.idempresa || '0')
        return uId === currentEmpId
      })
    } else {
      // SUPER sin filtro (o ADMIN sin empresa, aunque raro)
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
  
  // Si el SUPER cambia de empresa en el menu/navbar, refrescamos automáticamente
  eventBus.on('empresa-changed', () => {
    miEmpresaId.value = parseInt(localStorage.getItem('EmpresaId') || '0')
    obtenerUsuarios()
  })
})

onBeforeUnmount(() => {
  eventBus.off('empresa-changed')
})
</script>
