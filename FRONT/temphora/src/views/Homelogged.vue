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
      <!-- Bloque IZQUIERDO: Resumen Anual o Empresa -->
      <div class="flex items-end gap-8">
        <!-- Resumen Anual Equilibrio (Compacto pero Legible) -->
        <div v-if="usuarioFiltro !== 0 && resumenAnual" class="flex items-center gap-3 bg-gray-50 p-1.5 px-3 rounded-lg border border-gray-100 shadow-sm min-w-[180px]">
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

    <!-- 📊 Resumen de Horas (Solo si hay un usuario seleccionado) -->
    <div v-if="usuarioFiltro != 0" class="px-1 mb-4">
      <!-- Versión MÓVIL: Los 3 en 1 solo card -->
      <div v-if="isMobile" class="bg-white p-3 rounded shadow-sm border-t-4 border-blue-500 flex items-center justify-around text-center gap-1">
        <div class="flex-1">
          <span class="text-[9px] font-bold text-gray-400 uppercase leading-none block mb-1">Prev.</span>
          <div class="text-base font-bold text-blue-700 font-mono tracking-tighter">{{ resumenHoras.previstas }}</div>
        </div>
        <div class="w-px h-8 bg-gray-100"></div>
        <div class="flex-1">
          <span class="text-[9px] font-bold text-gray-400 uppercase leading-none block mb-1">Real.</span>
          <div class="text-base font-bold text-green-700 font-mono tracking-tighter">{{ resumenHoras.realizadas }}</div>
        </div>
        <div v-if="resumenHoras.hasExtra" class="w-px h-8 bg-gray-100"></div>
        <div v-if="resumenHoras.hasExtra" class="flex-1">
          <span class="text-[9px] font-bold text-gray-400 uppercase leading-none block mb-1">Extra</span>
          <div class="text-base font-bold text-orange-700 font-mono tracking-tighter">+{{ resumenHoras.extra }}</div>
        </div>
      </div>

      <!-- Versión DESKTOP: Cards separadas -->
      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        <div class="bg-white p-2.5 md:p-4 rounded shadow-sm border-l-4 border-blue-500 flex flex-col justify-center">
          <span class="text-xs font-bold text-gray-500 uppercase tracking-wider">{{ t('planned_hours_short') || 'Horas Previstas' }}</span>
          <div class="text-2xl font-black text-blue-700 font-mono">{{ resumenHoras.previstas }}</div>
          <p class="text-[10px] text-gray-400 mt-0.5 italic">Basado en jornada laboral</p>
        </div>
        <div class="bg-white p-2.5 md:p-4 rounded shadow-sm border-l-4 border-green-500 flex flex-col justify-center">
          <span class="text-xs font-bold text-gray-500 uppercase tracking-wider">{{ t('actual_hours_short') || 'Horas Realizadas' }}</span>
          <div class="text-2xl font-black text-green-700 font-mono">{{ resumenHoras.realizadas }}</div>
          <p class="text-[10px] text-gray-400 mt-0.5 italic">Tiempo total de entradas/salidas</p>
        </div>
        <!-- Solo mostrar si hay horas extra -->
        <div v-if="resumenHoras.hasExtra" class="bg-white p-2.5 md:p-4 rounded shadow-sm border-l-4 border-orange-500 overflow-hidden flex flex-col justify-center">
          <span class="text-xs font-bold text-gray-500 uppercase tracking-wider">{{ t('extra_hours_short') || 'Horas Extra' }}</span>
          <div class="text-2xl font-black text-orange-700 font-mono">
            +{{ resumenHoras.extra }}
          </div>
          <p class="text-[10px] text-gray-400 mt-0.5 italic">Exceso sobre jornada</p>
        </div>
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
        <div v-if="userRole === 'SUPER'" class="bg-white p-3.5 rounded-xl shadow-sm border border-slate-200 flex items-center gap-4 hover:shadow-md transition-all border-l-4 border-l-blue-600">
          <div class="p-3 bg-blue-50 text-blue-600 rounded-lg">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"/></svg>
          </div>
          <div>
            <p class="text-[10px] font-bold text-slate-500 uppercase tracking-widest">{{ t('companies') }}</p>
            <h3 class="text-2xl font-black text-slate-800">{{ statsDashboard.totalCompanies || 0 }}</h3>
          </div>
        </div>

        <!-- Card: Usuarios -->
        <div class="bg-white p-3.5 rounded-xl shadow-sm border border-slate-200 flex items-center gap-4 hover:shadow-md transition-all border-l-4 border-l-purple-600">
          <div class="p-3 bg-purple-50 text-purple-600 rounded-lg">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z"/></svg>
          </div>
          <div>
            <p class="text-[10px] font-bold text-slate-500 uppercase tracking-widest">{{ t('total_users') }}</p>
            <h3 class="text-2xl font-black text-slate-800">{{ statsDashboard.totalUsers || 0 }}</h3>
          </div>
        </div>

        <!-- Card: Fichajes Hoy -->
        <div class="bg-white p-3.5 rounded-xl shadow-sm border border-slate-200 flex items-center gap-4 hover:shadow-md transition-all border-l-4 border-l-indigo-600">
          <div class="p-3 bg-indigo-50 text-indigo-600 rounded-lg">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"/></svg>
          </div>
          <div>
            <p class="text-[10px] font-bold text-slate-500 uppercase tracking-widest">{{ t('records_today') }}</p>
            <h3 class="text-2xl font-black text-slate-800">{{ statsDashboard.totalRegistersToday || 0 }}</h3>
          </div>
        </div>

        <!-- Card: Usuarios Activos -->
        <div class="bg-white p-3.5 rounded-xl shadow-sm border border-slate-200 flex items-center gap-4 hover:shadow-md transition-all border-l-4 border-l-green-600 relative overflow-hidden">
          <div class="p-3 bg-green-50 text-green-600 rounded-lg">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 10V3L4 14h7v7l9-11h-7z"/></svg>
          </div>
          <div>
            <div class="flex items-center gap-1.5">
               <span class="w-2.5 h-2.5 rounded-full bg-green-500 animate-pulse"></span>
               <p class="text-[10px] font-bold text-slate-500 uppercase tracking-widest">{{ t('active_operators') }}</p>
            </div>
            <h3 class="text-2xl font-black text-slate-800">{{ statsDashboard.activeUsersCount || 0 }}</h3>
          </div>
        </div>
      </div>

      <!-- Contenido Principal: Panel + Tabla (Responsivo) -->
      <div class="grid grid-cols-1 lg:grid-cols-[500px_1fr] gap-4 flex-grow lg:overflow-hidden min-h-0">
        <!-- Panel lateral -->
        <div class="bg-white p-4 rounded shadow flex flex-col gap-4 overflow-y-auto">
          <label class="block text-gray-700 text-sm md:text-lg font-bold">{{ t('current_date_time') }}:</label>
          <div
            class="bg-gray-100 border rounded p-2 md:p-4 text-center text-lg md:text-2xl font-mono font-black text-blue-700"
          >
            {{ fechaHoraActual }}
          </div>
          
          <div class="flex flex-col gap-3">
            <div class="flex gap-4">
              <button
                @click="marcarEntrada"
                :disabled="botonEntradaDeshabilitado || (userRole !== 'USER' && (usuarioFiltro === 0 || usuarioFiltro === null) && !isMobile)"
                class="flex-1 bg-green-500 text-white text-xl md:text-3xl font-black rounded hover:bg-green-600 h-[1.4cm] md:h-[2.5cm] shadow-lg active:scale-95 transition-transform"
                :class="{ 'opacity-50 cursor-not-allowed': botonEntradaDeshabilitado || (userRole !== 'USER' && (usuarioFiltro === 0 || usuarioFiltro === null) && !isMobile) }"
              >
                {{ t('entry') || 'Entrada' }}
              </button>
              <button
                @click="marcarSalida"
                :disabled="botonSalidaDeshabilitado || (userRole !== 'USER' && (usuarioFiltro === 0 || usuarioFiltro === null) && !isMobile)"
                class="flex-1 bg-red-500 text-white text-xl md:text-3xl font-black rounded hover:bg-red-600 h-[1.4cm] md:h-[2.5cm] shadow-lg active:scale-95 transition-transform"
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
const conceptosUsuario = ref([])
const añoResumen = ref(new Date().getFullYear())
const statsDashboard = ref({})
const userRole = localStorage.getItem('UserRole')
const isMobile = ref(window.innerWidth <= 768)
const usuarioFiltro = ref((userRole !== 'USER' && !isMobile.value) ? 0 : currentUsuarioId)
const token = localStorage.getItem('token')
const usuario = { id: currentUsuarioId, nombre: localStorage.getItem('username') || '' }
const empresa = ref({ id: parseInt(localStorage.getItem('EmpresaId') || '0'), nombre: localStorage.getItem('EmpresaName') || '' })
const motivos = ref([])
const motivoSeleccionado = ref(null)
const mostrarModalEditar = ref(false)
const registroAEditar = ref(null)
const nuevaFechaEdit = ref('')
const nuevaHoraEdit = ref('')
const motivoEdit = ref(null)
const tipoEdit = ref('')
const isNotUpdatedEdit = ref(false)
const botonEntradaDeshabilitado = ref(false)
const botonSalidaDeshabilitado = ref(false)
const paginaActual = ref(1)
const registrosPorPagina = 10

const contenedorAltura = ref(window.innerHeight * 0.86)
function ajustarAltura() {
  contenedorAltura.value = window.innerHeight * 0.86
}

function handleResize() { ajustarAltura(); isMobile.value = window.innerWidth <= 768 }
async function cargarMotivos() {
  try { const lang = localStorage.getItem('Language') || 'es'; const response = await axiosClient.get(`/api/Motivos?lang=${lang}`); motivos.value = response.data }
  catch (e) { console.error('Error cargando motivos:', e) }
}

function formatarDecimalA_HHMMSS(decimalHours) {
  if (isNaN(decimalHours)) return "00:00:00"
  const totalSeconds = Math.max(0, Math.round(decimalHours * 3600))
  const h = Math.floor(totalSeconds / 3600)
  const m = Math.floor((totalSeconds % 3600) / 60)
  const s = totalSeconds % 60
  return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

function getHorasPrevistas(user, fecha) {
  const diaBusqueda = fecha.toISOString().split('T')[0]
  if (user.jornadaLaboral && user.jornadaLaboral.excepciones) {
    const exc = user.jornadaLaboral.excepciones.find(e => {
        const fechaExc = e.fecha ? e.fecha.split('T')[0] : null
        return fechaExc === diaBusqueda
    })
    if (exc) return exc.horas || 0
  }

  const mes = fecha.getMonth() + 1
  const dow = fecha.getDay()
  if (user.jornadaLaboral && user.jornadaLaboral.detalles) {
    const d = user.jornadaLaboral.detalles.find(det => det.mes === mes)
    if (d) {
      if (dow === 1) return d.lunesHoras || 0; if (dow === 2) return d.martesHoras || 0; if (dow === 3) return d.miercolesHoras || 0; if (dow === 4) return d.juevesHoras || 0; if (dow === 5) return d.viernesHoras || 0; if (dow === 6) return d.sabadoHoras || 0; if (dow === 0) return d.domingoHoras || 0
    }
  }
  if (dow === 1) return user.lunesHoras || 0; if (dow === 2) return user.martesHoras || 0; if (dow === 3) return user.miercolesHoras || 0; if (dow === 4) return user.juevesHoras || 0; if (dow === 5) return user.viernesHoras || 0; if (dow === 6) return user.sabadoHoras || 0; if (dow === 0) return user.domingoHoras || 0
  return 0
}

const pulse = ref(Date.now())
setInterval(() => { pulse.value = Date.now() }, 1000)

const resumenHoras = computed(() => {
  pulse.value; // Hacemos que dependa del pulso por segundo
  let previstasDecimal = 0
  if (fechaDesde.value && fechaHasta.value && usuarioFiltro.value !== 0) {
    const user = usuariosEmpresa.value.find(u => parseInt(u.id) === parseInt(usuarioFiltro.value))
    if (user) {
      const d1 = new Date(fechaDesde.value); const d2 = new Date(fechaHasta.value); const current = new Date(d1)
      while (current <= d2) {
        previstasDecimal += getHorasPrevistas(user, current)
        current.setDate(current.getDate() + 1)
      }
    }
  }
  let totalMinutos = 0
  const sorted = [...registrosFiltrados.value].sort((a, b) => parsearFecha(a.fechaHora) - parsearFecha(b.fechaHora))
  let entryTime = null
  for (const r of sorted) {
    if (r.tipo === 'entrada') entryTime = parsearFecha(r.fechaHora)
    else if (r.tipo === 'salida' && entryTime) {
      const diffMs = parsearFecha(r.fechaHora) - entryTime
      if (diffMs > 0) totalMinutos += (diffMs / (1000 * 60)); entryTime = null
    }
  }
  // Añadir sesión actual si está abierto
  const hoyStr = new Date().toISOString().split('T')[0]
  if (entryTime && fechaHasta.value >= hoyStr) {
    const diffMs = Date.now() - entryTime
    if (diffMs > 0) totalMinutos += (diffMs / (1000 * 60))
  }
  
  const realizadasSinConceptos = totalMinutos / 60
  
  // --- NUEVO: Sumar horas de conceptos en el rango ---
  let horasConceptosRango = 0
  if (fechaDesde.value && fechaHasta.value && conceptosUsuario.value.length > 0) {
    const d1 = new Date(fechaDesde.value); const d2 = new Date(fechaHasta.value)
    conceptosUsuario.value.forEach(c => {
       const fStr = (c.Date || c.date || '').split('T')[0]
       const f = new Date(fStr)
       if (f >= d1 && f <= d2) {
          horasConceptosRango += (c.horas || c.Horas || 0)
       }
    })
  }

  const realizadasDecimalTotal = realizadasSinConceptos + horasConceptosRango
  const extraDecimal = realizadasDecimalTotal - previstasDecimal
  
  return { 
    previstas: formatarDecimalA_HHMMSS(previstasDecimal), 
    realizadas: formatarDecimalA_HHMMSS(extraDecimal > 0 ? previstasDecimal : realizadasDecimalTotal), 
    extra: formatarDecimalA_HHMMSS(Math.max(0, extraDecimal)),
    hasExtra: extraDecimal > 0.0001
  }
})

function toggleSeleccionarTodos() {
  if (todosSeleccionados.value) registrosSeleccionados.value = []
  else registrosSeleccionados.value = registrosFiltrados.value.filter(r => !r.isNotUpdated && !r.IsNotUpdated).map(r => r.id)
}

const todosSeleccionados = computed(() => {
  const verificables = registrosFiltrados.value.filter(r => !r.isNotUpdated && !r.IsNotUpdated)
  return verificables.length > 0 && registrosSeleccionados.value.length === verificables.length
})

async function cargarUsuariosPorEmpresa() {
  try {
    const res = await axiosClient.get('/api/Usuario', { headers: { Authorization: `Bearer ${token}` } })
    const rawUsers = res.data; const currentEmpId = parseInt(localStorage.getItem('EmpresaId') || '0'); const currentUid = parseInt(localStorage.getItem('UserId') || '0')
    const activeUsers = rawUsers.filter(u => !u.isNotActive || parseInt(u.id) === currentUid)
    if (userRole === 'ADMIN' || (userRole === 'SUPER' && currentEmpId > 0)) usuariosEmpresa.value = activeUsers.filter(u => parseInt(u.idEmpresa || u.empresaID || u.empresaId || u.idempresa || '0') === currentEmpId)
    else if (userRole === 'USER') usuariosEmpresa.value = activeUsers.filter(u => parseInt(u.id) === currentUid)
    else usuariosEmpresa.value = activeUsers
  } catch (e) { console.error("Error cargando usuarios:", e) }
}

onMounted(async () => {
  handleResize()
  window.addEventListener('resize', handleResize)
  await cargarUsuariosPorEmpresa(); await inicializar(); await cargarResumenAnual()
  if (userRole === 'SUPER' || userRole === 'ADMIN') await cargarStatsDashboard()
  eventBus.on('empresa-changed', async (newName) => {
    empresa.value.nombre = newName; empresa.value.id = parseInt(localStorage.getItem('EmpresaId') || '0')
    usuarioFiltro.value = (userRole !== 'USER' && !isMobile.value) ? 0 : currentUsuarioId
    await cargarUsuariosPorEmpresa(); await cargarRegistrosDesdeApi()
    if (userRole === 'SUPER' || userRole === 'ADMIN') await cargarStatsDashboard()
  })
})

onBeforeUnmount(() => { window.removeEventListener('resize', handleResize); eventBus.off('empresa-changed') })

const registrosFiltrados = computed(() => {
  let filtrados = registros.value
  if (usuarioFiltro.value !== 0) filtrados = filtrados.filter(r => parseInt(r.UsuarioId || r.usuarioId || r.idUsuario || r.userId || r.idusuario || '0') === parseInt(usuarioFiltro.value))
  if (!fechaDesde.value || !fechaHasta.value) return filtrados
  const [y1, m1, d1] = fechaDesde.value.split('-').map(Number); const fDesde = new Date(y1, m1 - 1, d1, 0, 0, 0, 0)
  const [y2, m2, d2] = fechaHasta.value.split('-').map(Number); const fHasta = new Date(y2, m2 - 1, d2, 23, 59, 59, 999)
  return filtrados.filter(r => { const fRegistro = parsearFecha(r.fechaHora); return fRegistro >= fDesde && fRegistro <= fHasta })
})

const registrosOrdenados = computed(() => [...registrosFiltrados.value].sort((a, b) => parsearFecha(b.fechaHora) - parsearFecha(a.fechaHora)))
const totalPaginas = computed(() => Math.ceil(registrosOrdenados.value.length / registrosPorPagina))
const registrosPaginados = computed(() => { const start = (paginaActual.value - 1) * registrosPorPagina; return registrosOrdenados.value.slice(start, start + registrosPorPagina) })

const getUltimoRegistro = (targetUserId) => {
  const userRegistros = registros.value.filter(r => parseInt(r.UsuarioId || r.usuarioId || r.idUsuario || r.userId || r.idusuario || '0') === parseInt(targetUserId))
  return userRegistros.length > 0 ? userRegistros.reduce((newest, current) => parsearFecha(newest.fechaHora) > parsearFecha(current.fechaHora) ? newest : current) : null
}

const horasPorDia = computed(() => {
  const grupos = {}; const porUsuario = {}
  registrosFiltrados.value.forEach(r => { const uid = r.UsuarioId || r.usuarioId || '0'; if (!porUsuario[uid]) porUsuario[uid] = []; porUsuario[uid].push(r) })
  Object.keys(porUsuario).forEach(uid => {
    const listaUsuario = [...porUsuario[uid]].sort((a, b) => parsearFecha(a.fechaHora) - parsearFecha(b.fechaHora))
    let entradaTemp = null
    listaUsuario.forEach(r => {
      const fechaObj = parsearFecha(r.fechaHora); const fechaKey = `${String(fechaObj.getDate()).padStart(2, '0')}/${String(fechaObj.getMonth() + 1).padStart(2, '0')}/${fechaObj.getFullYear()}`
      if (!grupos[fechaKey]) grupos[fechaKey] = 0
      if (r.tipo === 'entrada') entradaTemp = fechaObj
      else if (r.tipo === 'salida' && entradaTemp) { const diffSeconds = Math.floor((fechaObj - entradaTemp) / 1000); if (diffSeconds > 0) grupos[fechaKey] += diffSeconds; entradaTemp = null }
    })
  })
  return Object.keys(grupos).map(fecha => {
    const totalSeconds = grupos[fecha]; const h = Math.floor(totalSeconds / 3600); const m = Math.floor((totalSeconds % 3600) / 60); const s = totalSeconds % 60
    return { fecha, raw: totalSeconds, horasStr: `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}` }
  }).sort((a, b) => { const [d1, m1, y1] = a.fecha.split('/'); const [d2, m2, y2] = b.fecha.split('/'); return new Date(y2, m2-1, d2) - new Date(y1, m1-1, d1) })
})

function parsearFecha(fechaStr) {
  if (!fechaStr) return new Date(); const [fecha, hora] = fechaStr.split(' '); const [dia, mes, anio] = fecha.split('/'); const [hh, mm, ss] = hora.split(':')
  return new Date(Number(anio), Number(mes) - 1, Number(dia), Number(hh), Number(mm), Number(ss))
}

function actualizarFechaHora() {
  const ahora = new Date(); const dia = String(ahora.getDate()).padStart(2, '0'); const mes = String(ahora.getMonth() + 1).padStart(2, '0'); const anio = ahora.getFullYear()
  const horas = String(ahora.getHours()).padStart(2, '0'); const minutos = String(ahora.getMinutes()).padStart(2, '0'); const segundos = String(ahora.getSeconds()).padStart(2, '0')
  fechaHoraActual.value = `${dia}/${mes}/${anio} ${horas}:${minutos}:${segundos}`
}

function formatearFechaHora(fecha) {
  const d = new Date(fecha); const dia = String(d.getDate()).padStart(2, '0'); const mes = String(d.getMonth() + 1).padStart(2, '0'); const anio = d.getFullYear()
  const horas = String(d.getHours()).padStart(2, '0'); const minutos = String(d.getMinutes()).padStart(2, '0'); const segundos = String(d.getSeconds()).padStart(2, '0')
  return `${dia}/${mes}/${anio} ${horas}:${minutos}:${segundos}`
}

async function cargarRegistrosDesdeApi() {
  const lang = localStorage.getItem('Language') || 'es'; let endpoint = `/api/Registros/${usuario.id}?lang=${lang}`
  if (userRole !== 'USER' && !isMobile.value) endpoint = usuarioFiltro.value === 0 ? (empresa.value.id > 0 ? `/api/Registros/Empresa/${empresa.value.id}?lang=${lang}` : `/api/Registros/All?lang=${lang}`) : `/api/Registros/${usuarioFiltro.value}?lang=${lang}`
  try {
    if (fechaDesde.value) endpoint += `&from=${fechaDesde.value}`; if (fechaHasta.value) endpoint += `&to=${fechaHasta.value}`
    const response = await axiosClient.get(endpoint)
    registros.value = response.data.map(r => ({ ...r, fechaHora: formatearFechaHora(new Date((r.FechaHora || r.fechaHora) + ((r.FechaHora || r.fechaHora).endsWith('Z') ? '' : 'Z'))), motivoTexto: r.MotivoTexto || r.motivoTexto || '', isNotUpdated: r.IsNotUpdated === true || r.isNotUpdated === true }))
    calcularTotalHoras(); if (usuarioFiltro.value !== 0) await cargarResumenAnual(); if (userRole === 'SUPER' || userRole === 'ADMIN') await cargarStatsDashboard()
    const ultimo = getUltimoRegistro(usuarioFiltro.value || usuario.id); botonEntradaDeshabilitado.value = ultimo?.tipo === 'entrada'; botonSalidaDeshabilitado.value = ultimo?.tipo !== 'entrada'
    if (!botonEntradaDeshabilitado.value) motivoSeleccionado.value = motivos.value.find(m => m.codigo === 'INICIO')?.id || 1; else if (!botonSalidaDeshabilitado.value) motivoSeleccionado.value = motivos.value.find(m => m.codigo === 'FINAL')?.id || 2
  } catch (error) { console.error("Error cargando registros:", error) }
}

async function registrarEvento(tipo) {
  const coords = await obtenerCoordenadas(); const fechaActual = new Date()
  try {
    await axiosClient.post('/api/Registros', { empresaId: empresa.value.id, usuarioId: usuarioFiltro.value || usuario.id, tipo, fechaHora: fechaActual.toISOString(), latitud: coords?.latitud || null, longitud: coords?.longitud || null, motivoId: motivoSeleccionado.value })
    await cargarRegistrosDesdeApi(); paginaActual.value = 1; return { success: true }
  } catch (error) {
    const err = error.response?.data?.code; alert(err === 'ONLY_EXIT' ? t('error_only_exit') : (err === 'ONLY_ENTRY' ? t('error_only_entry') : t('error_saving'))); await cargarRegistrosDesdeApi(); return { success: false }
  }
}

async function obtenerCoordenadas() {
  return new Promise(async (resolve) => {
    if (!navigator.geolocation) return resolve(null)
    navigator.geolocation.getCurrentPosition((pos) => resolve({ latitud: pos.coords.latitude.toFixed(6).toString(), longitud: pos.coords.longitude.toFixed(6).toString() }), async () => {
      try { const res = await fetch('https://ipapi.co/json/'); const data = await res.json(); resolve(data.latitude ? { latitud: data.latitude.toFixed(6).toString(), longitud: data.longitude.toFixed(6).toString() } : null) } catch { resolve(null) }
    }, { enableHighAccuracy: true, timeout: 5000, maximumAge: 0 })
  })
}

function calcularTotalHoras() {
  let totalSecondsGeneral = 0; const porUsuario = {}
  registrosFiltrados.value.forEach(r => { const uid = r.UsuarioId || r.usuarioId || '0'; if (!porUsuario[uid]) porUsuario[uid] = []; porUsuario[uid].push(r) })
  Object.keys(porUsuario).forEach(uid => {
    let entrada = null; const lista = [...porUsuario[uid]].sort((a, b) => parsearFecha(a.fechaHora) - parsearFecha(b.fechaHora))
    lista.forEach((r) => { if (r.tipo === 'entrada') entrada = r.fechaHora; else if (r.tipo === 'salida' && entrada) { const d = Math.floor((parsearFecha(r.fechaHora) - parsearFecha(entrada)) / 1000); if (d > 0) totalSecondsGeneral += d; entrada = null } })
    if (entrada) { const d = Math.floor((new Date() - parsearFecha(entrada)) / 1000); if (d > 0) totalSecondsGeneral += d }
  })
  const h = Math.floor(totalSecondsGeneral / 3600); const m = Math.floor((totalSecondsGeneral % 3600) / 60); const s = totalSecondsGeneral % 60
  totalHoras.value = `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

async function inicializar() {
  empresa.value.nombre = localStorage.getItem('EmpresaName') || 'TempHora'; empresa.value.id = parseInt(localStorage.getItem('EmpresaId') || '0')
  usuarioFiltro.value = (userRole !== 'USER' && !isMobile.value) ? 0 : currentUsuarioId
  actualizarFechaHora(); calcularTotalHoras(); setInterval(() => { actualizarFechaHora(); calcularTotalHoras() }, 1000)
  const hoy = new Date(); const aYMD = (f) => `${f.getFullYear()}-${String(f.getMonth() + 1).padStart(2, '0')}-${String(f.getDate()).padStart(2, '0')}`
  fechaDesde.value = aYMD(hoy); fechaHasta.value = aYMD(hoy); await cargarMotivos(); await cargarRegistrosDesdeApi()
}

async function filtrar() { await cargarRegistrosDesdeApi(); paginaActual.value = 1 }
async function marcarEntrada() { await registrarEvento('entrada') }
async function marcarSalida() { await registrarEvento('salida') }

async function editarRegistro(index) {
  const reg = registrosOrdenados.value[index]; registroAEditar.value = reg; const d = parsearFecha(reg.fechaHora)
  nuevaFechaEdit.value = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
  nuevaHoraEdit.value = `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:${String(d.getSeconds()).padStart(2, '0')}`
  motivoEdit.value = reg.motivoId; tipoEdit.value = reg.tipo; isNotUpdatedEdit.value = reg.isNotUpdated || false; mostrarModalEditar.value = true
}

async function guardarEdicion() {
  if (!nuevaFechaEdit.value || !nuevaHoraEdit.value) return alert("Por favor completa ambos campos")
  try {
    const [y, m, d] = nuevaFechaEdit.value.split('-').map(Number); const [hh, mm, ss] = nuevaHoraEdit.value.split(':').map(Number); const fL = new Date(y, m - 1, d, hh, mm, ss || 0)
    if(isNaN(fL)) return alert("Fecha u hora inválida.")
    await axiosClient.put(`/api/Registros/${registroAEditar.value.id}`, { fechaHora: fL.toISOString(), latitud: registroAEditar.value.latitud, longitud: registroAEditar.value.longitud, motivoId: motivoEdit.value, isNotUpdated: isNotUpdatedEdit.value, tipo: tipoEdit.value })
    mostrarModalEditar.value = false; await cargarRegistrosDesdeApi()
  } catch { alert("Error al actualizar el registro") }
}

function exportarExcel() {
  const lista = [...registrosFiltrados.value]; if (lista.length === 0) return alert(t('no_data_export'))
  const dR = lista.map(r => ({ [t('type')]: r.tipo === 'entrada' ? t('entry') : t('exit'), [t('companies')]: r.empresaNombre, [t('user')]: r.usuarioNombre, [t('reason')]: r.motivoTexto, [t('date_time')]: r.fechaHora, 'Latitud': r.latitud || '', 'Longitud': r.longitud || '' }))
  const ws_r = XLSX.utils.json_to_sheet(dR); const dRes = horasPorDia.value.map(h => ({ [t('date_time')]: h.fecha, [t('total_hours')]: h.horasStr }))
  dRes.push({ [t('date_time')]: t('total_general'), [t('total_hours')]: totalHoras.value }); const ws_res = XLSX.utils.json_to_sheet(dRes); const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws_r, t('records')); XLSX.utils.book_append_sheet(wb, ws_res, t('annualSummary')); XLSX.writeFile(wb, `TempHora_Export_${fechaDesde.value}_a_${fechaHasta.value}.xlsx`)
}

async function verificarTodos() {
  if (registrosSeleccionados.value.length === 0) return alert(t('select_record_verify'))
  if (!confirm(t('confirm_bulk_verify'))) return
  try { await axiosClient.post('/api/Registros/BulkVerify', registrosSeleccionados.value); registrosSeleccionados.value = []; await cargarRegistrosDesdeApi(); alert(t('bulk_verify_success')) }
  catch { alert(t('bulk_verify_error')) }
}

async function cargarResumenAnual() {
  const uid = usuarioFiltro.value || currentUsuarioId; if (!uid || uid === 0) { resumenAnual.value = null; return }
  try { 
    const res = await axiosClient.get(`/api/Registros/AnnualSummary/${uid}/${añoResumen.value}`)
    resumenAnual.value = res.data 
    // Cargar también los conceptos para el cálculo local de rangos
    const resC = await axiosClient.get(`/api/Calendar/UserConcepts/${uid}/${añoResumen.value}`)
    conceptosUsuario.value = resC.data
  }
  catch { console.error("Error al cargar resumen anual") }
}

watch(usuarioFiltro, async (n) => { if (n !== 0) await cargarResumenAnual(); else resumenAnual.value = null })

async function cargarStatsDashboard() {
  if (userRole !== 'SUPER' && userRole !== 'ADMIN') return
  try { const res = await axiosClient.get(`/api/Dashboard/Summary?empresaIdFiltro=${empresa.value.id}`, { headers: { Authorization: `Bearer ${token}` } }); statsDashboard.value = res.data }
  catch { console.error("Error cargando dashboard") }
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
