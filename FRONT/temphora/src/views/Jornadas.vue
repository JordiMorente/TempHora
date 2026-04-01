<template>
  <div class="p-6 bg-slate-50 min-h-screen">
    <div class="max-w-7xl mx-auto">
      <div class="flex justify-between items-center mb-6">
        <h1 class="text-3xl font-black text-blue-900 uppercase tracking-tight flex items-center gap-3">
          <svg xmlns="http://www.w3.org/2000/svg" class="h-10 w-10 text-blue-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
          </svg>
          {{ t('work_schedules') }}
        </h1>
        <button 
          @click="abrirNueva" 
          class="bg-blue-600 hover:bg-blue-700 text-white px-6 py-2.5 rounded-full font-bold shadow-lg transition-all transform hover:scale-105 flex items-center gap-2"
        >
          <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
            <path fill-rule="evenodd" d="M10 3a1 1 0 011 1v5h5a1 1 0 110 2h-5v5a1 1 0 11-2 0v-5H4a1 1 0 110-2h5V4a1 1 0 011-1z" clip-rule="evenodd" />
          </svg>
          {{ t('new_schedule') || 'Nueva Jornada' }}
        </button>
      </div>

      <!-- 📁 LISTADO DE JORNADAS -->
      <div v-if="!mostrandoEdicion" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div 
          v-for="j in jornadas" 
          :key="j.id" 
          class="bg-white rounded-2xl shadow-sm hover:shadow-xl transition-all border border-slate-100 overflow-hidden group cursor-pointer"
          @click="editar(j)"
        >
          <div class="bg-gradient-to-r from-blue-600 to-blue-800 p-4 text-white">
            <div class="flex justify-between items-start">
              <span class="text-xs font-bold uppercase opacity-80 tracking-widest">ID: {{ j.id }}</span>
              <div @click.stop="eliminar(j.id)" class="bg-white/10 hover:bg-red-500 p-1.5 rounded transition-colors">
                 <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                   <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                 </svg>
              </div>
            </div>
            <h3 class="text-xl font-black mt-1">{{ j.nombre }}</h3>
          </div>
          <div class="p-4 bg-slate-50/50 flex justify-between items-center text-slate-500 font-semibold text-sm">
            <span>{{ j.detalles?.length || 0 }} {{ t('months') || 'meses definidos' }}</span>
            <span class="text-blue-600 group-hover:translate-x-1 transition-transform">→</span>
          </div>
        </div>
      </div>

      <!-- ✏️ EDITOR DE JORNADA -->
      <div v-else class="bg-white rounded-3xl shadow-2xl p-8 border border-slate-100 animate-in fade-in zoom-in duration-300">
        <div class="flex justify-between items-center mb-8 border-b pb-6">
          <div>
            <span class="text-blue-600 font-bold uppercase tracking-widest text-xs">{{ editandoId ? t('editing_schedule') : t('creating_schedule') }}</span>
            <h2 class="text-4xl font-black text-slate-800">{{ editandoId ? tempNombre : t('new_configuration') }}</h2>
          </div>
          <button @click="mostrandoEdicion = false" class="p-3 hover:bg-slate-100 rounded-full transition-colors text-slate-400">
             <svg xmlns="http://www.w3.org/2000/svg" class="h-8 w-8" fill="none" viewBox="0 0 24 24" stroke="currentColor">
               <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
             </svg>
          </button>
        </div>

        <div class="grid grid-cols-1 lg:grid-cols-4 gap-8">
          <div class="lg:col-span-1 space-y-6">
            <div class="space-y-1">
              <label class="text-sm font-bold text-slate-500 uppercase tracking-tight">{{ t('name') }}</label>
              <input 
                v-model="tempNombre" 
                class="w-full bg-slate-50 border-2 border-slate-200 rounded-xl px-4 py-3 focus:border-blue-500 focus:outline-none transition-all font-bold text-lg"
                :placeholder="t('name_placeholder')"
              />
            </div>
            <div class="bg-blue-50/50 p-4 rounded-2xl border border-blue-100">
              <p class="text-xs text-blue-700 leading-relaxed italic">
                {{ t('schedule_help_text') }}
              </p>
            </div>
          </div>

          <div class="lg:col-span-3">
             <div class="overflow-x-auto rounded-2xl border border-slate-200 shadow-sm">
               <table class="w-full text-left">
                 <thead class="bg-slate-800 text-white text-[10px] uppercase tracking-widest font-black">
                   <tr>
                     <th class="px-3 py-3 w-32">{{ t('month') || 'Mes' }}</th>
                     <th class="px-2 py-3">Lun</th>
                     <th class="px-2 py-3">Mar</th>
                     <th class="px-2 py-3">Mié</th>
                     <th class="px-2 py-3">Jue</th>
                     <th class="px-2 py-3">Vie</th>
                     <th class="px-2 py-3 bg-slate-700">Sáb</th>
                     <th class="px-2 py-3 bg-slate-700">Dom</th>
                   </tr>
                 </thead>
                 <tbody class="divide-y divide-slate-100">
                   <tr v-for="d in tempDetalles" :key="d.mes" class="hover:bg-blue-50/30 transition-colors">
                     <td class="px-3 py-3 font-bold text-slate-600 bg-slate-50/50">{{ getMesNombre(d.mes) }}</td>
                     <td class="px-1 py-3"><input type="number" step="0.25" v-model="d.lunesHoras" class="field-hour" /></td>
                     <td class="px-1 py-3"><input type="number" step="0.25" v-model="d.martesHoras" class="field-hour" /></td>
                     <td class="px-1 py-3"><input type="number" step="0.25" v-model="d.miercolesHoras" class="field-hour" /></td>
                     <td class="px-1 py-3"><input type="number" step="0.25" v-model="d.juevesHoras" class="field-hour" /></td>
                     <td class="px-1 py-3"><input type="number" step="0.25" v-model="d.viernesHoras" class="field-hour" /></td>
                     <td class="px-1 py-3 bg-slate-50/30"><input type="number" step="0.25" v-model="d.sabadoHoras" class="field-hour !bg-slate-200/50" /></td>
                     <td class="px-1 py-3 bg-slate-50/30"><input type="number" step="0.25" v-model="d.domingoHoras" class="field-hour !bg-slate-200/50" /></td>
                   </tr>
                 </tbody>
               </table>
             </div>

            <div class="mt-10 pt-10 border-t border-slate-100">
               <h3 class="text-2xl font-black text-slate-800 mb-6 flex items-center gap-3">
                 <svg xmlns="http://www.w3.org/2000/svg" class="h-8 w-8 text-amber-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                   <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
                 </svg>
                 {{ t('exceptions') || 'Excepciones (Días Especiales)' }}
               </h3>
               
               <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6 bg-slate-50 p-6 rounded-2xl border border-slate-200">
                 <div>
                   <label class="block text-xs font-bold text-slate-500 uppercase mb-1">{{ t('date') }}</label>
                   <input type="date" v-model="nuevaExcFecha" class="w-full bg-white border border-slate-200 rounded-xl px-4 py-2.5 focus:border-amber-500 outline-none" />
                 </div>
                 <div>
                   <label class="block text-xs font-bold text-slate-500 uppercase mb-1">{{ t('hours') }}</label>
                   <input type="number" step="0.25" v-model="nuevaExcHoras" class="w-full bg-white border border-slate-200 rounded-xl px-4 py-2.5 focus:border-amber-500 outline-none" placeholder="0.0" />
                 </div>
                 <div class="flex gap-2 items-end">
                   <div class="flex-1">
                     <label class="block text-xs font-bold text-slate-500 uppercase mb-1">{{ t('reason') }}</label>
                     <input v-model="nuevaExcMotivo" class="w-full bg-white border border-slate-200 rounded-xl px-4 py-2.5 focus:border-amber-500 outline-none" :placeholder="t('reason_placeholder')" />
                   </div>
                   <button @click="agregarExcepcion" class="bg-amber-500 hover:bg-amber-600 text-white p-2.5 rounded-xl transition-all shadow-md">
                     <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                       <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
                     </svg>
                   </button>
                 </div>
               </div>

               <div v-if="tempExcepciones.length > 0" class="space-y-3">
                 <div v-for="(exc, idx) in tempExcepciones" :key="idx" class="flex justify-between items-center bg-white p-4 rounded-xl border border-slate-100 shadow-sm hover:border-amber-200 transition-all">
                    <div class="flex items-center gap-4">
                      <div class="bg-amber-100 text-amber-700 px-3 py-1 rounded-lg font-black text-sm">{{ formatearFecha(exc.fecha) }}</div>
                      <div class="font-bold text-slate-700">{{ exc.horas }} {{ t('hours') }}</div>
                      <div class="text-slate-400 text-sm italic">{{ exc.motivo }}</div>
                    </div>
                    <button @click="quitarExcepcion(idx)" class="text-red-400 hover:text-red-700 p-1">
                      <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                      </svg>
                    </button>
                 </div>
               </div>
               <div v-else class="text-center py-8 bg-slate-50/50 rounded-2xl border border-dashed border-slate-200 text-slate-400 font-medium">
                 {{ t('no_exceptions') || 'No hay excepciones configuradas para esta jornada' }}
               </div>
            </div>

             <div class="mt-12 flex justify-end gap-3">
               <button 
                 @click="mostrandoEdicion = false"
                 class="px-8 py-3 bg-slate-200 hover:bg-slate-300 text-slate-700 font-bold rounded-xl transition-all"
               >
                 {{ t('cancel') }}
               </button>
               <button 
                 @click="guardar"
                 class="px-10 py-3 bg-green-600 hover:bg-green-700 text-white font-bold rounded-xl shadow-lg transition-all transform hover:-translate-y-1 active:scale-95"
               >
                 {{ t('save') }}
               </button>
             </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axiosClient from '../axiosClient'
import { useI18n } from '../i18n'

const { t } = useI18n()
const jornadas = ref([])
const mostrandoEdicion = ref(false)
const editandoId = ref(null)

const tempNombre = ref('')
const tempDetalles = ref([])
const tempExcepciones = ref([])

const nuevaExcFecha = ref('')
const nuevaExcHoras = ref(0)
const nuevaExcMotivo = ref('')

function agregarExcepcion() {
  if (!nuevaExcFecha.value) return
  tempExcepciones.value.push({
    fecha: nuevaExcFecha.value,
    horas: parseFloat(nuevaExcHoras.value || 0),
    motivo: nuevaExcMotivo.value
  })
  nuevaExcFecha.value = ''; nuevaExcHoras.value = 0; nuevaExcMotivo.value = ''
}

function quitarExcepcion(index) {
  tempExcepciones.value.splice(index, 1)
}

onMounted(async () => {
  await cargarJornadas()
})

const cargarJornadas = async () => {
  try {
    const empId = parseInt(localStorage.getItem('EmpresaId') || '0')
    const res = await axiosClient.get(`/api/JornadaLaboral?empresaId=${empId}`)
    jornadas.value = res.data
  } catch (e) {
    console.error("Error al cargar jornadas", e)
  }
}

const abrirNueva = () => {
  editandoId.value = null
  tempNombre.value = ''
  tempExcepciones.value = []
  tempDetalles.value = Array.from({ length: 12 }, (_, i) => ({
    mes: i + 1,
    lunesHoras: 8,
    martesHoras: 8,
    miercolesHoras: 8,
    juevesHoras: 8,
    viernesHoras: 8,
    sabadoHoras: 0,
    domingoHoras: 0
  }))
  mostrandoEdicion.value = true
}

const editar = (j) => {
  editandoId.value = j.id
  tempNombre.value = j.nombre
  tempExcepciones.value = j.excepciones ? j.excepciones.map(e => ({ ...e })) : []
  // Mapear detalles o crear los que falten
  tempDetalles.value = Array.from({ length: 12 }, (_, i) => {
    const mesActual = i + 1
    const d = j.detalles?.find(det => det.mes === mesActual)
    return d ? { ...d } : {
      mes: mesActual,
      lunesHoras: 0,
      martesHoras: 0,
      miercolesHoras: 0,
      juevesHoras: 0,
      viernesHoras: 0,
      sabadoHoras: 0,
      domingoHoras: 0
    }
  })
  mostrandoEdicion.value = true
}

const guardar = async () => {
  if (!tempNombre.value) {
    alert("Indica un nombre para la jornada")
    return
  }

  const payload = {
    nombre: tempNombre.value,
    detalles: tempDetalles.value,
    excepciones: tempExcepciones.value,
    empresaId: parseInt(localStorage.getItem('EmpresaId') || '0')
  }

  try {
    if (editandoId.value) {
      await axiosClient.put(`/api/JornadaLaboral/${editandoId.value}`, { ...payload, id: editandoId.value })
    } else {
      await axiosClient.post('/api/JornadaLaboral', payload)
    }
    mostrandoEdicion.value = false
    await cargarJornadas()
  } catch (e) {
    alert("Error al guardar la jornada")
  }
}

const eliminar = async (id) => {
  if (!confirm("¿Seguro que quieres eliminar esta jornada?")) return
  try {
    await axiosClient.delete(`/api/JornadaLaboral/${id}`)
    await cargarJornadas()
  } catch (e) {
    alert("Error al eliminar. Puede que esté asignada a algún usuario.")
  }
}

const getMesNombre = (m) => {
  const meses = [
    t('jan') || 'Enero', t('feb') || 'Febrero', t('mar') || 'Marzo', t('apr') || 'Abril', 
    t('may') || 'Mayo', t('jun') || 'Junio', t('jul') || 'Julio', t('aug') || 'Agosto', 
    t('sep') || 'Septiembre', t('oct') || 'Octubre', t('nov') || 'Noviembre', t('dec') || 'Diciembre'
  ]
  return meses[m - 1]
}

const formatearFecha = (f) => {
  if (!f) return ''
  const d = new Date(f)
  if (isNaN(d)) return f.split('T')[0].split('-').reverse().join('/')
  return d.toLocaleDateString()
}
</script>

<style scoped>
.field-hour {
  width: 100%;
  background-color: #f1f5f9;
  border: none;
  border-radius: 0.5rem;
  padding: 0.375rem 0.5rem;
  text-align: center;
  font-weight: 700;
  color: #334155;
  transition: all 0.2s;
}
.field-hour:focus {
  background-color: #dbeafe;
  outline: 2px solid #60a5fa;
  outline-offset: -1px;
}
/* Chrome, Safari, Edge, Opera */
input::-webkit-outer-spin-button,
input::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}
/* Firefox */
input[type=number] {
  -moz-appearance: textfield;
}
</style>
