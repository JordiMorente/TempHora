<template>
  <div
    ref="contenedor"
    class="flex flex-col bg-gray-100 p-4 overflow-hidden"
    :style="{ height: (contenedorAltura - 3) + 'px' }"
  >
    <!-- 🔹 Panel superior: Total + Filtro -->
    <div
      class="bg-white p-4 rounded shadow flex flex-wrap items-end justify-between gap-4 mb-4"
    >
      <!-- Bloque IZQUIERDO: Total Horas o Empresa -->
      <div class="flex items-end gap-8">
        <!-- Total horas (Solo si un usuario está seleccionado o es un usuario normal) -->
        <div v-if="usuarioFiltro !== 0" class="flex items-end gap-4 overflow-hidden">
          <div class="flex flex-col leading-tight border-r pr-4 border-gray-200">
            <label class="block text-gray-700 mb-0.5 font-bold text-[9px] uppercase tracking-wider text-gray-400">{{ t('selected') }}</label>
            <div class="text-2xl font-bold text-blue-600 tracking-tight">{{ totalHoras }}</div>
          </div>

          <!-- Resumen Anual Equilibrio (Compacto pero Legible) -->
          <div v-if="resumenAnual" class="flex items-center gap-3 bg-gray-50 p-1.5 px-3 rounded-lg border border-gray-100 shadow-sm min-w-[180px]">
             <div class="flex flex-col">
                <div class="flex items-center gap-2">
                   <select v-model="añoResumen" @change="cargarResumenAnual" class="bg-transparent border-0 text-[11px] font-bold text-gray-400 p-0 focus:ring-0 cursor-pointer hover:text-gray-600 transition-colors uppercase">
                      <option v-for="y in [2024, 2025, 2026, 2027]" :key="y" :value="y">{{ y }}</option>
                   </select>
                   <div class="flex flex-col leading-none">
                      <div class="flex items-baseline gap-1.5">
                        <span class="text-base font-black text-teal-600 leading-tight">{{ resumenAnual.totalHoursRealized }}h</span>
                        <span class="text-[10px] text-gray-400 font-semibold italic">/ {{ resumenAnual.totalHoursGoal || 0 }}h</span>
                      </div>
                      <!-- Barra de progreso equilibrada -->
                      <div class="w-24 bg-gray-200 rounded-full h-1.5 mt-1 overflow-hidden" v-if="resumenAnual.totalHoursGoal > 0">
                        <div 
                          class="h-full bg-teal-500 rounded-full transition-all duration-500 shadow-sm" 
                          :style="{ width: Math.min((resumenAnual.totalHoursRealized / resumenAnual.totalHoursGoal) * 100, 100) + '%' }"
                        ></div>
                      </div>
                   </div>
                </div>
             </div>
             
             <!-- Badge de % (Visible en la mayoría de pantallas) -->
             <div v-if="resumenAnual.totalHoursGoal > 0" class="hidden sm:flex flex-col items-center justify-center bg-teal-100 text-teal-800 rounded px-1.5 py-0.5 ml-1">
                <span class="text-[9px] font-black">{{ Math.round((resumenAnual.totalHoursRealized / resumenAnual.totalHoursGoal) * 100) }}%</span>
             </div>
          </div>
        </div>

        <!-- Empresa (Solo ADMIN/SUPER y NO ES MOVIL) -->
        <div v-if="userRole !== 'USER' && !isMobile" class="flex flex-col gap-0.5">
          <label class="block text-gray-700 font-semibold text-[10px] uppercase tracking-wider text-gray-500">{{ t('managing_company') }}</label>
          <div class="text-sm font-bold text-gray-800">
            {{ empresa.nombre }}
          </div>
        </div>
      </div>

      <!-- Filtros -->
      <div class="flex items-end gap-3 flex-wrap">
        <div v-if="userRole !== 'USER' && !isMobile">
          <label class="block text-gray-700 mb-1 text-sm font-semibold">{{ t('employees') }}:</label>
          <select v-model="usuarioFiltro" @change="filtrar" class="border rounded p-1.5 text-sm bg-white min-w-[220px] w-full md:w-auto">
            <option :value="0">-- {{ t('all_users') }} --</option>
            <option v-for="u in usuariosEmpresa" :key="u.id" :value="u.id">
              {{ u.username }}
            </option>
          </select>
        </div>
        <div>
          <label class="block text-gray-700 mb-1 text-sm font-semibold">{{ t('from') }}:</label>
          <input type="date" v-model="fechaDesde" @change="filtrar" class="border rounded p-2 text-sm" />
        </div>
        <div>
          <label class="block text-gray-700 mb-1 text-sm font-semibold">{{ t('to') }}:</label>
          <input type="date" v-model="fechaHasta" @change="filtrar" class="border rounded p-2 text-sm" />
        </div>
        <button
          @click="filtrar"
          class="hidden md:block bg-blue-500 text-white px-6 py-2 rounded hover:bg-blue-600 h-[38px] text-sm"
        >
          {{ t('filter') }}
        </button>

      </div>
    </div>

    <!-- 🔸 Zona inferior con panel lateral + tabla -->
    <div class="flex-1 min-h-0 flex flex-col p-4 md:p-6 bg-slate-50 overflow-y-auto">
      
      <!-- 🚀 Dashboard Superior (SUPER / ADMIN) -->
      <div 
        v-if="(userRole === 'SUPER' || userRole === 'ADMIN') && !isMobile" 
        class="grid grid-cols-1 sm:grid-cols-2 gap-4 mb-6"
        :class="userRole === 'SUPER' ? 'lg:grid-cols-4' : 'lg:grid-cols-3'"
      >
        
        <!-- Card: Empresas (Solo para SUPER) -->
        <div v-if="userRole === 'SUPER'" class="bg-white p-4 rounded-xl shadow-sm border border-slate-200 flex items-center gap-4 hover:shadow-md transition-all border-l-4 border-l-blue-600">
          <div class="p-3 bg-blue-50 text-blue-600 rounded-lg">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"/></svg>
          </div>
          <div>
            <p class="text-[11px] font-bold text-slate-500 uppercase tracking-widest">{{ t('companies') }}</p>
            <h3 class="text-2xl font-black text-slate-800">{{ statsDashboard.totalCompanies || 0 }}</h3>
          </div>
        </div>

        <!-- Card: Usuarios -->
        <div class="bg-white p-4 rounded-xl shadow-sm border border-slate-200 flex items-center gap-4 hover:shadow-md transition-all border-l-4 border-l-purple-600">
          <div class="p-3 bg-purple-50 text-purple-600 rounded-lg">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z"/></svg>
          </div>
          <div>
            <p class="text-[11px] font-bold text-slate-500 uppercase tracking-widest">{{ t('total_users') }}</p>
            <h3 class="text-2xl font-black text-slate-800">{{ statsDashboard.totalUsers || 0 }}</h3>
          </div>
        </div>

        <!-- Card: Fichajes Hoy -->
        <div class="bg-white p-4 rounded-xl shadow-sm border border-slate-200 flex items-center gap-4 hover:shadow-md transition-all border-l-4 border-l-indigo-600">
          <div class="p-3 bg-indigo-50 text-indigo-600 rounded-lg">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"/></svg>
          </div>
          <div>
            <p class="text-[11px] font-bold text-slate-500 uppercase tracking-widest">{{ t('records_today') }}</p>
            <h3 class="text-2xl font-black text-slate-800">{{ statsDashboard.totalRegistersToday || 0 }}</h3>
          </div>
        </div>

        <!-- Card: Usuarios Activos -->
        <div class="bg-white p-4 rounded-xl shadow-sm border border-slate-200 flex items-center gap-4 hover:shadow-md transition-all border-l-4 border-l-green-600 relative overflow-hidden">
          <div class="p-3 bg-green-50 text-green-600 rounded-lg">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 10V3L4 14h7v7l9-11h-7z"/></svg>
          </div>
          <div>
            <div class="flex items-center gap-1.5">
               <span class="w-2 h-2 rounded-full bg-green-500 animate-pulse"></span>
               <p class="text-[11px] font-bold text-slate-500 uppercase tracking-widest">{{ t('active_operators') }}</p>
            </div>
            <h3 class="text-2xl font-black text-slate-800">{{ statsDashboard.activeUsersCount || 0 }}</h3>
          </div>
        </div>
      </div>

      <!-- Contenido Principal: Panel + Tabla (Responsivo) -->
      <div class="grid grid-cols-1 lg:grid-cols-[330px_1fr] gap-4 flex-grow lg:overflow-hidden min-h-0">
        <!-- Panel lateral -->
        <div class="bg-white p-4 rounded shadow flex flex-col gap-4 overflow-y-auto">
          <label class="block text-gray-700">{{ t('current_date_time') }}:</label>
          <div
            class="bg-gray-100 border rounded p-2 text-center text-xl font-mono font-bold text-blue-700"
          >
            {{ fechaHoraActual }}
          </div>
          
          <div class="flex flex-col gap-2">
            <div class="flex gap-2">
              <button
                @click="marcarEntrada"
                :disabled="botonEntradaDeshabilitado || (userRole !== 'USER' && (usuarioFiltro === 0 || usuarioFiltro === null) && !isMobile)"
                class="flex-1 bg-green-500 text-white text-xl font-semibold rounded hover:bg-green-600 h-[2cm]"
                :class="{ 'opacity-50 cursor-not-allowed': botonEntradaDeshabilitado || (userRole !== 'USER' && (usuarioFiltro === 0 || usuarioFiltro === null) && !isMobile) }"
              >
                {{ t('entry') || 'Entrada' }}
              </button>
              <button
                @click="marcarSalida"
                :disabled="botonSalidaDeshabilitado || (userRole !== 'USER' && (usuarioFiltro === 0 || usuarioFiltro === null) && !isMobile)"
                class="flex-1 bg-red-500 text-white text-xl font-semibold rounded hover:bg-red-600 h-[2cm]"
                :class="{ 'opacity-50 cursor-not-allowed': botonSalidaDeshabilitado || (userRole !== 'USER' && (usuarioFiltro === 0 || usuarioFiltro === null) && !isMobile) }"
              >
                {{ t('exit') || 'Salida' }}
              </button>
            </div>
          </div>

          <!-- 🔹 Selector de motivo para marcar -->
          <div class="mt-2 text-center">
            <label class="block text-gray-700 text-sm font-semibold mb-1">{{ t('reason') }}:</label>
            <select v-model="motivoSeleccionado" class="w-full border rounded p-2 text-sm bg-white">
              <option :value="null">-- {{ t('punch_reason') }} --</option>
              <option v-for="m in motivos" :key="m.id" :value="m.id">{{ m.texto }}</option>
            </select>
          </div>
        </div>

        <!-- Tabla de registros (Solo en Desktop) -->
        <div v-if="!isMobile" class="bg-white p-4 rounded shadow flex flex-col h-full overflow-hidden">
          <div class="flex justify-between items-center mb-4 flex-shrink-0">
            <h2 class="text-xl font-bold">{{ t('records') || 'Registros' }}</h2>
          <div class="flex items-center gap-2">
            <button
              v-if="!isMobile"
              @click="exportarExcel"
              class="bg-green-600 text-white px-4 py-1.5 rounded hover:bg-green-700 text-sm font-semibold h-[34px]"
            >
              {{ t('export') }}
            </button>
            <button
              v-if="userRole !== 'USER' && !isMobile"
              @click="verificarTodos"
              class="bg-red-600 text-white px-4 py-1.5 rounded hover:bg-red-700 text-sm font-semibold h-[34px]"
            >
              {{ t('verifiedAndAccepted') }}
            </button>
          </div>
          </div>

          <!-- Tabla scrollable -->
          <div class="flex-1 overflow-auto rounded-lg border border-slate-200">
            <table class="min-w-full border-separate border-spacing-0">
              <thead class="bg-slate-50 sticky top-0 z-10 shadow-sm">
                <tr>
                  <th v-if="userRole !== 'USER' && !isMobile" class="py-3 px-4 text-center w-[48px] border-b border-slate-200">
                    <input type="checkbox" @change="toggleSeleccionarTodos" :checked="todosSeleccionados" class="w-4 h-4 rounded border-slate-300 text-blue-600 focus:ring-blue-500" />
                  </th>
                  <th class="py-3 px-4 text-left text-[11px] font-bold text-slate-500 uppercase tracking-wider border-b border-slate-200">{{ t('type') }}</th>
                  <th class="py-3 px-4 text-left text-[11px] font-bold text-slate-500 uppercase tracking-wider border-b border-slate-200">{{ t('id_company') }}</th>
                  <th class="py-3 px-4 text-left text-[11px] font-bold text-slate-500 uppercase tracking-wider border-b border-slate-200">{{ t('id_user') }}</th>
                  <th class="py-3 px-4 text-left text-[11px] font-bold text-slate-500 uppercase tracking-wider border-b border-slate-200">{{ t('reason') }}</th>
                  <th class="py-3 px-4 text-left text-[11px] font-bold text-slate-500 uppercase tracking-wider border-b border-slate-200">{{ t('date_time') }}</th>
                  <th class="py-3 px-4 text-center text-[11px] font-bold text-slate-500 uppercase tracking-wider border-b border-slate-200 w-[80px]">{{ t('actions') }}</th>
                </tr>
              </thead>
              <tbody class="bg-white divide-y divide-slate-100">
                <tr v-for="(item, index) in registrosPaginados" :key="index" 
                  class="group hover:bg-slate-50 transition-colors duration-150"
                  :class="{'bg-blue-50/50': registrosSeleccionados.includes(item.id)}">
                  
                  <td v-if="userRole !== 'USER' && !isMobile" class="py-3 px-4 text-center">
                    <input 
                      type="checkbox" 
                      v-if="!item.isNotUpdated && !item.IsNotUpdated"
                      :value="item.id" 
                      v-model="registrosSeleccionados" 
                      class="w-4 h-4 rounded border-slate-300 text-blue-600 focus:ring-blue-500" 
                    />
                  </td>
                  
                  <td class="py-3 px-4 whitespace-nowrap">
                     <div class="flex items-center">
                        <span v-if="item.tipo === 'entrada'" class="flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[11px] font-bold bg-green-100 text-green-700 uppercase">
                           <svg class="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="3" d="M19 14l-7 7m0 0l-7-7m7 7V3"/></svg>
                           {{ t('entry') }}
                        </span>
                        <span v-else class="flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[11px] font-bold bg-red-100 text-red-700 uppercase">
                           <svg class="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="3" d="M5 10l7-7m0 0l7 7m-7-7v18"/></svg>
                           {{ t('exit') }}
                        </span>
                     </div>
                  </td>
                  
                  <td class="py-3 px-4">
                     <div class="flex flex-col">
                        <span class="text-xs text-slate-400 font-mono">#{{ item.empresaId }}</span>
                        <span class="text-sm font-semibold text-slate-700">{{ item.empresaNombre }}</span>
                     </div>
                  </td>
                  
                  <td class="py-3 px-4">
                     <div class="flex flex-col">
                        <span class="text-xs text-slate-400 font-mono">#{{ item.usuarioId }}</span>
                        <span class="text-sm font-semibold text-slate-700">{{ item.usuarioNombre }}</span>
                     </div>
                  </td>
                  
                  <td class="py-3 px-4 whitespace-nowrap">
                     <span class="inline-flex items-center px-2 py-0.5 rounded text-[11px] font-medium bg-slate-100 text-slate-800">
                       {{ item.motivoTexto }}
                     </span>
                  </td>
                  
                  <td class="py-3 px-4 whitespace-nowrap text-sm text-slate-600 font-medium">
                     {{ item.fechaHora }}
                  </td>
                  
                  <td class="py-3 px-4 text-center">
                     <div class="flex justify-center items-center">
                        <button
                          v-if="!item.isNotUpdated && !item.IsNotUpdated"
                          @click="editarRegistro(index)"
                          class="p-1.5 text-slate-400 hover:text-blue-600 hover:bg-blue-50 rounded-lg transition-colors group/btn"
                          :title="t('edit_record')"
                        >
                          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                             <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"/>
                          </svg>
                        </button>
                        <div v-else class="text-teal-600 flex items-center justify-center gap-1 font-bold text-[10px] bg-teal-50 px-2 py-1 rounded-full border border-teal-100 uppercase tracking-tighter" :title="t('verifiedAndAccepted')">
                          <svg xmlns="http://www.w3.org/2000/svg" class="h-3.5 w-3.5" viewBox="0 0 20 20" fill="currentColor">
                            <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clip-rule="evenodd" />
                          </svg>
                          <span>{{ t('accepted') }}</span>
                        </div>
                     </div>
                  </td>
                </tr>
                <tr v-if="registros.length === 0">
                  <td colspan="8" class="text-center py-10 text-slate-400 text-sm italic">
                    {{ t('no_records_found') }}
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <!-- Paginación Moderna -->
          <div
            v-if="totalPaginas > 1"
            class="flex justify-between items-center px-4 py-3 bg-slate-50 border-t border-slate-200 mt-0 flex-shrink-0"
          >
            <div class="text-xs text-slate-500 font-medium">
              {{ t('showing_records_from') }} {{ (paginaActual - 1) * 10 + 1 }} {{ t('showing_records_to') }} {{ Math.min(paginaActual * 10, registros.length) }}
            </div>
            <div class="flex items-center gap-1">
              <button
                @click="paginaActual--"
                :disabled="paginaActual === 1"
                class="p-1.5 bg-white border border-slate-300 rounded text-slate-600 hover:bg-slate-50 disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
              >
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"/></svg>
              </button>
              <div class="px-4 text-xs font-bold text-slate-700">
                 {{ paginaActual }} / {{ totalPaginas }}
              </div>
              <button
                @click="paginaActual++"
                :disabled="paginaActual === totalPaginas"
                class="p-1.5 bg-white border border-slate-300 rounded text-slate-600 hover:bg-slate-50 disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
              >
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7"/></svg>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 🟢 Modal para Editar Registro -->
    <div v-if="mostrarModalEditar" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div class="bg-white p-6 rounded-lg shadow-xl w-96">
        <h3 class="text-xl font-bold mb-4">{{ t('edit_record') }}</h3>
        
        <div class="mb-4">
          <label class="block text-gray-700 font-semibold mb-1">Fecha:</label>
          <input type="date" v-model="nuevaFechaEdit" class="w-full border rounded p-2" />
        </div>
        
        <div class="mb-4">
          <label class="block text-gray-700 font-semibold mb-1">Hora:</label>
          <input type="time" step="1" v-model="nuevaHoraEdit" class="w-full border rounded p-2" />
        </div>

        <div class="mb-6">
          <label class="block text-gray-700 font-semibold mb-1">Motivo:</label>
          <select v-model="motivoEdit" class="w-full border rounded p-2">
            <option :value="null">-- Sin motivo --</option>
            <option v-for="m in motivos" :key="m.id" :value="m.id">{{ m.texto }}</option>
          </select>
        </div>
        <div class="mb-6">
          <label class="block text-gray-700 font-semibold mb-1">Tipo:</label>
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
          <button @click="mostrarModalEditar = false" class="px-4 py-2 bg-gray-300 rounded hover:bg-gray-400">
            {{ t('cancel') }}
          </button>
          <button @click="guardarEdicion" class="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700">
            {{ t('save') }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import axiosClient from '../axiosClient'
import { eventBus } from '../components/eventBus'
import { useI18n } from '../i18n'
import * as XLSX from 'xlsx'

const { t } = useI18n()

const fechaDesde = ref('')
const fechaHasta = ref('')
const fechaHoraActual = ref('')
const registros = ref([])
const totalHoras = ref('00:00')
const usuariosEmpresa = ref([])
const currentUsuarioId = parseInt(localStorage.getItem('UserId') || '0')
const registrosSeleccionados = ref([])
const resumenAnual = ref(null)
const añoResumen = ref(new Date().getFullYear())
const statsDashboard = ref({})
const userRole = localStorage.getItem('UserRole')
const isMobile = ref(window.innerWidth <= 768)
const usuarioFiltro = ref((userRole !== 'USER' && !isMobile.value) ? 0 : currentUsuarioId)
const token = localStorage.getItem('token')
const usuario = {
  id: currentUsuarioId,
  nombre: localStorage.getItem('username') || ''
}
const empresa = ref({
  id: parseInt(localStorage.getItem('EmpresaId') || '0'),
  nombre: localStorage.getItem('EmpresaName') || ''
})

// 🔹 Motivos
const motivos = ref([])
const motivoSeleccionado = ref(null)

function handleResize() {
  ajustarAltura()
  isMobile.value = window.innerWidth <= 768
}

async function cargarMotivos() {
  try {
    const lang = localStorage.getItem('Language') || 'es'
    const response = await axiosClient.get(`/api/Motivos?lang=${lang}`)
    motivos.value = response.data
  } catch (e) {
    console.error('Error cargando motivos:', e)
  }
}

// 🆕 Modal Editar
const mostrarModalEditar = ref(false)
const registroAEditar = ref(null)
const nuevaFechaEdit = ref('')
const nuevaHoraEdit = ref('')
const motivoEdit = ref(null)
const tipoEdit = ref('')
const isNotUpdatedEdit = ref(false)

const botonEntradaDeshabilitado = ref(false)
const botonSalidaDeshabilitado = ref(false)

// 🆕 Paginación
const paginaActual = ref(1)
const registrosPorPagina = 10

const contenedorAltura = ref(window.innerHeight * 0.86)
function ajustarAltura() {
  contenedorAltura.value = window.innerHeight * 0.86
}

async function cargarUsuariosPorEmpresa() {
  if (userRole === 'USER') return;
  try {
    const res = await axiosClient.get('/api/Usuario', {
      headers: { Authorization: `Bearer ${token}` }
    })
    const rawUsers = res.data;
    // Solo mostrar usuarios activos
    const activeUsers = rawUsers.filter(u => !u.isNotActive);

    // Si es ADMIN filtrado estricto, si es SUPER opcional (generalmente filtramos por empresa gestionada)
    if (userRole === 'ADMIN' || (userRole === 'SUPER' && empresa.value.id > 0)) {
       usuariosEmpresa.value = activeUsers.filter(u => {
         const uId = parseInt(u.idEmpresa || u.empresaID || u.empresaId || u.idempresa || '0')
         return uId === empresa.value.id
       })
    } else {
       usuariosEmpresa.value = activeUsers
    }
  } catch (e) {
    console.error("Error cargando usuarios:", e)
  }
}

onMounted(async () => {
  handleResize()
  window.addEventListener('resize', handleResize)
  
  await cargarUsuariosPorEmpresa()
  await inicializar()
  await cargarResumenAnual()
  if (userRole === 'SUPER' || userRole === 'ADMIN') await cargarStatsDashboard()
  
  eventBus.on('empresa-changed', async (newName) => {
    empresa.value.nombre = newName
    empresa.value.id = parseInt(localStorage.getItem('EmpresaId') || '0')
    
    // Si es administrador (ADMIN o SUPER) en PC, reseteamos a "Todos los usuarios" al cambiar de empresa
    if (userRole !== 'USER' && !isMobile.value) {
      usuarioFiltro.value = 0
    } else {
      // Para usuarios normales (o si estamos en móvil), reseteamos a su propio usuario por defecto
      usuarioFiltro.value = currentUsuarioId
    }

    await cargarUsuariosPorEmpresa()
    await cargarRegistrosDesdeApi()
    if (userRole === 'SUPER' || userRole === 'ADMIN') await cargarStatsDashboard()
  })
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  eventBus.off('empresa-changed')
})

const registrosFiltrados = computed(() => {
  let filtrados = registros.value

  // Filtro por Usuario (Considerando case-sensitivity de la API .NET)
  if (usuarioFiltro.value !== 0) {
    filtrados = filtrados.filter(r => {
      const rUid = parseInt(r.UsuarioId || r.usuarioId || r.idUsuario || r.userId || r.idusuario || '0')
      return rUid === parseInt(usuarioFiltro.value)
    })
  }

  // Filtro por Fecha
  if (!fechaDesde.value || !fechaHasta.value) return filtrados

  const [y1, m1, d1] = fechaDesde.value.split('-').map(Number)
  const fDesde = new Date(y1, m1 - 1, d1, 0, 0, 0, 0)
  
  const [y2, m2, d2] = fechaHasta.value.split('-').map(Number)
  const fHasta = new Date(y2, m2 - 1, d2, 23, 59, 59, 999)

  return filtrados.filter(r => {
    const fRegistro = parsearFecha(r.fechaHora)
    return fRegistro >= fDesde && fRegistro <= fHasta
  })
})

const registrosOrdenados = computed(() => {
  return [...registrosFiltrados.value].sort((a, b) => {
    return parsearFecha(b.fechaHora) - parsearFecha(a.fechaHora)
  })
})

const totalPaginas = computed(() =>
  Math.ceil(registrosOrdenados.value.length / registrosPorPagina)
)

const registrosPaginados = computed(() => {
  const start = (paginaActual.value - 1) * registrosPorPagina
  return registrosOrdenados.value.slice(start, start + registrosPorPagina)
})

const getUltimoRegistro = (targetUserId) => {
  if (registros.value.length === 0) return null
  
  // Filtrar registros por el usuario específico
  const userRegistros = registros.value.filter(r => {
    const rUid = parseInt(r.UsuarioId || r.usuarioId || r.idUsuario || r.userId || r.idusuario || '0')
    return rUid === parseInt(targetUserId)
  })
  
  if (userRegistros.length === 0) return null
  
  // Devolver el que tenga la fecha más alta
  return userRegistros.reduce((newest, current) => {
    return parsearFecha(newest.fechaHora) > parsearFecha(current.fechaHora) ? newest : current
  })
}

const horasPorDia = computed(() => {
  const grupos = {}
  
  // Agrupar primero por usuario para no mezclar entradas de uno con salidas de otro
  const porUsuario = {}
  registrosFiltrados.value.forEach(r => {
    const uid = r.UsuarioId || r.usuarioId || '0'
    if (!porUsuario[uid]) porUsuario[uid] = []
    porUsuario[uid].push(r)
  })

  Object.keys(porUsuario).forEach(uid => {
    const listaUsuario = [...porUsuario[uid]].sort(
      (a, b) => parsearFecha(a.fechaHora) - parsearFecha(b.fechaHora)
    )

    let entradaTemp = null
    listaUsuario.forEach(r => {
      const fechaObj = parsearFecha(r.fechaHora)
      const fechaKey = `${String(fechaObj.getDate()).padStart(2, '0')}/${String(fechaObj.getMonth() + 1).padStart(2, '0')}/${fechaObj.getFullYear()}`
      
      if (!grupos[fechaKey]) grupos[fechaKey] = 0

      if (r.tipo === 'entrada') {
        entradaTemp = fechaObj
      } else if (r.tipo === 'salida' && entradaTemp) {
        const diffSeconds = Math.floor((fechaObj - entradaTemp) / 1000)
        if (diffSeconds > 0) grupos[fechaKey] += diffSeconds
        entradaTemp = null
      }
    })
  })

  // Convertir objeto a array ordenado (más reciente primero)
  return Object.keys(grupos).map(fecha => {
    const totalSeconds = grupos[fecha]
    const h = Math.floor(totalSeconds / 3600)
    const m = Math.floor((totalSeconds % 3600) / 60)
    const s = totalSeconds % 60
    return {
      fecha,
      raw: totalSeconds,
      horasStr: `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
    }
  }).sort((a, b) => {
    const [d1, m1, y1] = a.fecha.split('/')
    const [d2, m2, y2] = b.fecha.split('/')
    return new Date(y2, m2-1, d2) - new Date(y1, m1-1, d1)
  })
})

function parsearFecha(fechaStr) {
  if (!fechaStr) return new Date()
  const [fecha, hora] = fechaStr.split(' ')
  const [dia, mes, anio] = fecha.split('/')
  const [hh, mm, ss] = hora.split(':')
  return new Date(Number(anio), Number(mes) - 1, Number(dia), Number(hh), Number(mm), Number(ss))
}

function actualizarFechaHora() {
  const ahora = new Date()
  const dia = String(ahora.getDate()).padStart(2, '0')
  const mes = String(ahora.getMonth() + 1).padStart(2, '0')
  const anio = ahora.getFullYear()
  const horas = String(ahora.getHours()).padStart(2, '0')
  const minutos = String(ahora.getMinutes()).padStart(2, '0')
  const segundos = String(ahora.getSeconds()).padStart(2, '0')
  fechaHoraActual.value = `${dia}/${mes}/${anio} ${horas}:${minutos}:${segundos}`
}

function formatearFechaHora(fecha) {
  const d = new Date(fecha)
  const dia = String(d.getDate()).padStart(2, '0')
  const mes = String(d.getMonth() + 1).padStart(2, '0')
  const anio = d.getFullYear()
  const horas = String(d.getHours()).padStart(2, '0')
  const minutos = String(d.getMinutes()).padStart(2, '0')
  const segundos = String(d.getSeconds()).padStart(2, '0')
  return `${dia}/${mes}/${anio} ${horas}:${minutos}:${segundos}`
}


async function cargarRegistrosDesdeApi() {
  const currentRole = localStorage.getItem('UserRole')
  const currentEmpId = parseInt(localStorage.getItem('EmpresaId') || '0')
  const lang = localStorage.getItem('Language') || 'es'

  // Determinar endpoint
  let endpoint = `/api/Registros/${usuario.id}?lang=${lang}`
  
  // Solo permitimos ver otros usuarios o toda la empresa si no es USER y NO estamos en móvil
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
    
    // ✅ recalcular automáticamente después de registrar
    calcularTotalHoras()
    if (usuarioFiltro.value !== 0) {
      await cargarResumenAnual()
    }
    if (userRole === 'SUPER' || userRole === 'ADMIN') {
      await cargarStatsDashboard()
    }

    // El último registro es para el usuario actual que se está filtrando o el logueado
    const targetUserId = usuarioFiltro.value || usuario.id
    const ultimo = getUltimoRegistro(targetUserId)
    
    botonEntradaDeshabilitado.value = ultimo?.tipo === 'entrada'
    botonSalidaDeshabilitado.value = ultimo?.tipo !== 'entrada'

    // Establecer motivo por defecto
    if (!botonEntradaDeshabilitado.value) {
      motivoSeleccionado.value = motivos.value.find(m => m.codigo === 'INICIO')?.id || 1
    } else if (!botonSalidaDeshabilitado.value) {
      motivoSeleccionado.value = motivos.value.find(m => m.codigo === 'FINAL')?.id || 2
    }
  } catch (error) {
    console.error("Error cargando registros:", error)
  }
}

async function registrarEvento(tipo) {
  const coords = await obtenerCoordenadas()
  const fechaActual = new Date()

  try {
    const payload = {
      empresaId: empresa.value.id,
      usuarioId: usuarioFiltro.value || usuario.id,
      tipo: tipo,
      fechaHora: fechaActual.toISOString(),
      latitud: coords?.latitud || null,
      longitud: coords?.longitud || null,
      motivoId: motivoSeleccionado.value
    }

    await axiosClient.post('/api/Registros', payload)
    await cargarRegistrosDesdeApi()
    paginaActual.value = 1

    return { success: true }
  } catch (error) {
    console.error("Error al registrar:", error)
    
    const errorCode = error.response?.data?.code;
    if (errorCode === 'ONLY_EXIT') {
      alert(t('error_only_exit'))
    } else if (errorCode === 'ONLY_ENTRY') {
      alert(t('error_only_entry'))
    } else {
      alert(t('error_saving') || "Hubo un error al guardar el registro")
    }
    
    // Forzar recarga para corregir los botones en el front
    await cargarRegistrosDesdeApi()
    
    return { success: false }
  }
}

async function obtenerCoordenadas() {
  return new Promise(async (resolve) => {
    if (!navigator.geolocation) {
      console.warn("Geolocalización no soportada.")
      return resolve(null)
    }

    navigator.geolocation.getCurrentPosition(
      (pos) => {
        resolve({
          latitud: pos.coords.latitude.toFixed(6).toString(),
          longitud: pos.coords.longitude.toFixed(6).toString()
        })
      },
      async (err) => {
        console.warn("navigator.geolocation falló, intentando por IP...", err.message)
        try {
          const res = await fetch('https://ipapi.co/json/')
          const data = await res.json()
          if (data.latitude && data.longitude) {
            console.log("Coordenadas obtenidas por IP.")
            resolve({
              latitud: data.latitude.toFixed(6).toString(),
              longitud: data.longitude.toFixed(6).toString()
            })
          } else {
            resolve(null)
          }
        } catch (ipErr) {
          console.error("Fallo también el respaldo por IP:", ipErr)
          resolve(null)
        }
      },
      { enableHighAccuracy: true, timeout: 5000, maximumAge: 0 }
    )
  })
}

function calcularTotalHoras() {
  let totalSecondsGeneral = 0
  
  // Agrupar por usuario para evitar emparejamientos cruzados
  const porUsuario = {}
  registrosFiltrados.value.forEach(r => {
    const uid = r.UsuarioId || r.usuarioId || '0'
    if (!porUsuario[uid]) porUsuario[uid] = []
    porUsuario[uid].push(r)
  })

  // Calcular para cada usuario y sumar al total
  Object.keys(porUsuario).forEach(uid => {
    let entrada = null
    const lista = [...porUsuario[uid]].sort(
      (a, b) => parsearFecha(a.fechaHora) - parsearFecha(b.fechaHora)
    )

    lista.forEach((r) => {
      if (r.tipo === 'entrada') {
        entrada = r.fechaHora
      } else if (r.tipo === 'salida' && entrada) {
        const hEntrada = parsearFecha(entrada)
        const hSalida = parsearFecha(r.fechaHora)
        const diffSecs = Math.floor((hSalida - hEntrada) / 1000)
        if (diffSecs > 0) totalSecondsGeneral += diffSecs
        entrada = null
      }
    })

    // Si este usuario tiene una entrada activa (sin salida), sumar el tiempo hasta ahora
    if (entrada) {
      const hEntrada = parsearFecha(entrada)
      const ahora = new Date()
      const diffSecs = Math.floor((ahora - hEntrada) / 1000)
      if (diffSecs > 0) totalSecondsGeneral += diffSecs
    }
  })

  const horas = Math.floor(totalSecondsGeneral / 3600)
  const minutos = Math.floor((totalSecondsGeneral % 3600) / 60)
  const segundos = totalSecondsGeneral % 60
  totalHoras.value = `${String(horas).padStart(2, '0')}:${String(minutos).padStart(2, '0')}:${String(segundos).padStart(2, '0')}`
}

async function inicializar() {
  const currentRole = localStorage.getItem('UserRole')
  const currentUid = parseInt(localStorage.getItem('UserId') || '0')
  
  // Asegurar que leemos la empresa actual de la memoria (por si ha cambiado)
  empresa.value.nombre = localStorage.getItem('EmpresaName') || 'TempHora'
  empresa.value.id = parseInt(localStorage.getItem('EmpresaId') || '0')
  
  // Reiniciar filtro basado en contexto fresco (Solo en PC)
  if (currentRole !== 'USER' && !isMobile.value) {
    usuarioFiltro.value = 0
  } else {
    usuarioFiltro.value = currentUid
  }

  actualizarFechaHora()
  calcularTotalHoras()
  setInterval(() => {
    actualizarFechaHora()
    calcularTotalHoras()
  }, 1000)

  const hoy = new Date()
  const aYMD = (f) =>
    `${f.getFullYear()}-${String(f.getMonth() + 1).padStart(2, '0')}-${String(
      f.getDate()
    ).padStart(2, '0')}`
  fechaDesde.value = aYMD(hoy)
  fechaHasta.value = aYMD(hoy)

   await cargarMotivos()
  await cargarRegistrosDesdeApi()
}

async function filtrar() {
  await cargarRegistrosDesdeApi()
  paginaActual.value = 1
}

async function marcarEntrada() {
  await registrarEvento('entrada')
}

async function marcarSalida() {
  await registrarEvento('salida')
}

async function editarRegistro(index) {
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
  if (!nuevaFechaEdit.value || !nuevaHoraEdit.value) {
    alert("Por favor completa ambos campos")
    return
  }

  try {
    const [y, m, d] = nuevaFechaEdit.value.split('-').map(Number)
    const [hh, mm, ss] = nuevaHoraEdit.value.split(':').map(Number)
    
    // Crear objeto Date local
    const fechaLocalParseada = new Date(y, m - 1, d, hh, mm, ss || 0)

    if(isNaN(fechaLocalParseada)) {
      alert("Fecha u hora inválida.");
      return;
    }

    // Enviamos a la API convirtiendo a UTC (toISOString) con el nuevo motivo
     await axiosClient.put(`/api/Registros/${registroAEditar.value.id}`, {
      fechaHora: fechaLocalParseada.toISOString(),
      latitud: registroAEditar.value.latitud,
      longitud: registroAEditar.value.longitud,
      motivoId: motivoEdit.value,
      isNotUpdated: isNotUpdatedEdit.value,
      tipo: tipoEdit.value
    })

    mostrarModalEditar.value = false
    await cargarRegistrosDesdeApi()
  } catch(err) {
    console.error(err)
    alert("Error al actualizar el registro")
  }
}

function exportarExcel() {
  const lista = [...registrosFiltrados.value]

  if (lista.length === 0) {
    alert(t('no_data_export'))
    return
  }

  // 🔹 Hoja 1: Registros Detallados
  const dataRegistros = lista.map(r => ({
    [t('type')]: r.tipo === 'entrada' ? t('entry') : t('exit'),
    [t('companies')]: r.empresaNombre,
    [t('user')]: r.usuarioNombre,
    [t('reason')]: r.motivoTexto,
    [t('date_time')]: r.fechaHora,
    'Latitud': r.latitud || '',
    'Longitud': r.longitud || ''
  }))

  const ws_registros = XLSX.utils.json_to_sheet(dataRegistros)
  
  // 🔹 Hoja 2: Resumen por Día
  const dataResumen = horasPorDia.value.map(h => ({
    [t('date_time')]: h.fecha,
    [t('total_hours')]: h.horasStr
  }))
  
  // Añadir fila de Total General
  dataResumen.push({
    [t('date_time')]: t('total_general'),
    [t('total_hours')]: totalHoras.value
  })

  const ws_resumen = XLSX.utils.json_to_sheet(dataResumen)

  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws_registros, t('records'))
  XLSX.utils.book_append_sheet(wb, ws_resumen, t('annualSummary'))

  XLSX.writeFile(wb, `TempHora_Export_${fechaDesde.value}_a_${fechaHasta.value}.xlsx`)
}

const todosSeleccionados = computed(() => {
  const verificables = registrosFiltrados.value.filter(r => !r.isNotUpdated && !r.IsNotUpdated)
  return verificables.length > 0 && registrosSeleccionados.value.length === verificables.length
})

function toggleSeleccionarTodos() {
  if (todosSeleccionados.value) {
    registrosSeleccionados.value = []
  } else {
    // Solo seleccionar los que NO están bloqueados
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
    await cargarRegistrosDesdeApi()
    alert(t('bulk_verify_success'))
  } catch (error) {
    console.error("Error en bulk verify:", error)
    alert(t('bulk_verify_error'))
  }
}

// Resumen Anual
async function cargarResumenAnual() {
  const uid = usuarioFiltro.value || currentUsuarioId
  if (!uid || uid === 0) {
    resumenAnual.value = null
    return
  }
  try {
    const res = await axiosClient.get(`/api/Registros/AnnualSummary/${uid}/${añoResumen.value}`)
    resumenAnual.value = res.data
  } catch (e) {
    console.error("Error al cargar resumen anual:", e)
  }
}

watch(usuarioFiltro, async (nuevo) => {
  if (nuevo !== 0) {
    await cargarResumenAnual()
  } else {
    resumenAnual.value = null
  }
})

// Dashboard SUPER / ADMIN
async function cargarStatsDashboard() {
  if (userRole !== 'SUPER' && userRole !== 'ADMIN') return
  try {
    const res = await axiosClient.get(`/api/Dashboard/Summary?empresaIdFiltro=${empresa.value.id}`, {
      headers: { Authorization: `Bearer ${token}` }
    })
    statsDashboard.value = res.data
  } catch (e) {
    console.error("Error cargando dashboard:", e)
  }
}

</script>

<style scoped>
.animate-fadeIn {
  animation: fadeIn 0.5s ease-out forwards;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
