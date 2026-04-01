<template>
  <div class="flex flex-col md:flex-row min-h-screen bg-gray-50">
    <!-- Panel Lateral: Solo visible en Desktop -->
    <aside v-if="!isMobile" class="w-full md:w-64 bg-white border-r border-gray-200 shadow-sm flex flex-col p-6 space-y-8 z-10">
      <div>
        <h1 class="text-2xl font-extrabold text-blue-700 tracking-tight mb-2">{{ t('calendar') }}</h1>
        <p class="text-xs text-gray-500 font-medium uppercase tracking-wider">{{ t('time_management') }}</p>
      </div>

      <!-- Selectores de Modo -->
      <nav class="space-y-3">
        <button
          @click="activeMode = 'laboral'"
          :class="[
            'w-full flex items-center gap-3 px-4 py-3 rounded-xl transition-all duration-200 font-semibold text-sm',
            activeMode === 'laboral' 
              ? 'bg-blue-600 text-white shadow-md shadow-blue-200 translate-x-1' 
              : 'bg-white text-gray-600 hover:bg-gray-100 border border-transparent'
          ]"
        >
          <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 13.255A23.931 23.931 0 0112 15c-3.183 0-6.22-.62-9-1.745M16 6V4a2 2 0 00-2-2h-4a2 2 0 00-2 2v2m4 6h.01M5 20h14a2 2 0 002-2V8a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z" />
          </svg>
          {{ t('laboral_calendar') }}
        </button>
        <button
          @click="activeMode = 'vacaciones'"
          :class="[
            'w-full flex items-center gap-3 px-4 py-3 rounded-xl transition-all duration-200 font-semibold text-sm',
            activeMode === 'vacaciones' 
              ? 'bg-blue-600 text-white shadow-md shadow-blue-200 translate-x-1' 
              : 'bg-white text-gray-600 hover:bg-gray-100 border border-transparent'
          ]"
        >
          <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 15a4 4 0 004 4h9a5 5 0 10-.1-9.999 5.002 5.002 0 10-9.78 2.096A4.001 4.001 0 003 15z" />
          </svg>
          {{ t('vacations') }}
        </button>
        <button
          v-if="(userRole || '').toUpperCase() !== 'USER'"
          @click="activeMode = 'conceptos'"
          :class="[
            'w-full flex items-center gap-3 px-4 py-3 rounded-xl transition-all duration-200 font-semibold text-sm',
            activeMode === 'conceptos' 
              ? 'bg-blue-600 text-white shadow-md shadow-blue-200 translate-x-1' 
              : 'bg-white text-gray-600 hover:bg-gray-100 border border-transparent'
          ]"
        >
          <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z" />
          </svg>
          {{ t('concepts') }}
        </button>
      </nav>

      <!-- Selector de Usuario (Solo visible en modo VACACIONES) -->
      <div v-if="activeMode === 'vacaciones'" class="pt-4 border-t border-gray-100">
        <label class="block text-xs font-bold text-gray-400 uppercase mb-3 text-center">{{ t('user_management') }}</label>
        <select 
          v-if="(userRole || '').toUpperCase() !== 'USER'"
          v-model="usuarioSeleccionado" 
          @change="cargarVacaciones"
          class="w-full border border-gray-200 rounded-lg p-2.5 text-sm bg-gray-50 focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition-all"
        >
          <option v-for="u in usuariosEmpresa" :key="u.Id || u.id" :value="u.Id || u.id">
            {{ u.Username || u.username || u.Nombre || u.nombre }}
          </option>
        </select>
        <div v-else class="text-sm font-bold text-blue-600 text-center bg-blue-50 p-3 rounded-xl border border-blue-100">
          {{ t('personal_calendar') }}
        </div>

        <!-- Botón para ver solicitudes (Solo para ADMIN/SUPER) -->
        <button 
          v-if="(userRole || '').toUpperCase() !== 'USER'"
          @click="showRequestsModal = true"
          class="mt-4 w-full flex items-center justify-center gap-2 px-4 py-2 bg-amber-500 text-white rounded-xl font-bold text-xs hover:bg-amber-600 transition-colors shadow-sm"
        >
          <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />
          </svg>
          {{ t('manage_requests') }}
          <span v-if="globalPendingRequests.length > 0" class="bg-white text-amber-600 px-1.5 rounded-full text-[10px] ml-1">{{ globalPendingRequests.length }}</span>
        </button>
      </div>

      <!-- Selector de Usuario y Conceptos (Para modo CONCEPTOS) -->
      <div v-if="activeMode === 'conceptos'" class="pt-4 border-t border-gray-100 space-y-4">
        <div>
          <label class="block text-[10px] font-bold text-gray-400 uppercase mb-2">{{ t('employees') }}</label>
          <select 
            v-model="usuarioSeleccionado" 
            @change="cargarConceptosUsuario"
            class="w-full border border-gray-200 rounded-lg p-2 text-sm bg-gray-50 focus:ring-2 focus:ring-blue-500 outline-none"
          >
            <option v-for="u in usuariosEmpresa" :key="u.Id || u.id" :value="u.Id || u.id">
              {{ u.Username || u.username || u.Nombre || u.nombre }}
            </option>
          </select>
        </div>

        <div>
          <label class="block text-[10px] font-bold text-gray-400 uppercase mb-2">{{ t('concepts') }}</label>
          <div class="flex flex-col gap-2 max-h-40 overflow-y-auto pr-1">
            <button 
              v-for="c in conceptos" :key="c.id"
              @click="conceptoSeleccionado = c"
              :class="[
                'text-left px-3 py-2 rounded-lg text-xs font-bold transition-all border',
                conceptoSeleccionado?.id === c.id 
                  ? 'ring-2 ring-blue-500 border-blue-500' 
                  : 'border-gray-100 bg-gray-50 text-gray-600'
              ]"
              :style="conceptoSeleccionado?.id === c.id ? { backgroundColor: c.color + '22', color: c.color } : {}"
            >
              <div class="flex items-center gap-2">
                <div class="w-3 h-3 rounded-full" :style="{ backgroundColor: c.color }"></div>
                {{ c.nombre }} ({{ c.horas }}h)
              </div>
            </button>
          </div>
        </div>

        <button 
          @click="showConceptManager = true"
          class="w-full py-2 bg-blue-50 text-blue-600 rounded-xl text-xs font-bold hover:bg-blue-100 transition-colors border border-blue-100"
        >
          + {{ t('add_concept') }}
        </button>
      </div>

      <!-- Leyenda Dinámica -->
      <div class="mt-auto hidden md:block space-y-4 pt-6">
        <h4 class="text-xs font-bold text-gray-400 uppercase">{{ t('legend') }}</h4>
        <div class="space-y-2.5">
          <div class="flex items-center gap-3 text-sm font-medium text-gray-600">
            <div class="w-4 h-4 bg-red-400 rounded-md"></div><span>{{ t('holiday') }}</span>
          </div>
          <div class="flex items-center gap-3 text-sm font-medium text-gray-600">
            <div class="w-4 h-4 bg-sky-400 rounded-md"></div><span>{{ t('workday_ext') }}</span>
          </div>
          <div v-if="activeMode === 'vacaciones' || activeMode === 'conceptos'" class="space-y-2">
            <div class="flex items-center gap-3 text-sm font-medium text-gray-600">
              <div class="w-4 h-4 bg-green-400 rounded-md shadow-sm"></div><span>{{ t('approved') }}</span>
            </div>
            <div class="flex items-center gap-3 text-sm font-medium text-gray-600">
              <div class="w-4 h-4 bg-amber-100 border border-amber-400 rounded-md"></div><span>{{ t('requested') }}</span>
            </div>
          </div>
          <!-- Leyenda de Conceptos -->
          <div v-if="activeMode === 'conceptos' && conceptos.length > 0" class="pt-2 space-y-2 border-t border-gray-100">
            <div v-for="c in conceptos" :key="'l-'+c.id" class="flex items-center gap-3 text-[11px] font-medium text-gray-500">
              <div class="w-3 h-3 rounded-sm shadow-sm" :style="{ backgroundColor: c.color }"></div>
              <span>{{ c.nombre }}</span>
            </div>
          </div>
        </div>
      </div>
    </aside>

    <!-- Contenido Principal: Calendario -->
    <main class="flex-1 overflow-y-auto p-4 md:p-8">
      <!-- Encabezado con el año -->
      <div class="max-w-6xl mx-auto flex flex-col md:flex-row md:items-center justify-between gap-4 md:gap-6 mb-8 bg-white p-5 md:p-6 rounded-2xl shadow-sm border border-gray-100 items-center">
        <div class="flex items-center gap-4">
           <div class="p-4 bg-blue-50 rounded-2xl hidden md:block">
             <svg xmlns="http://www.w3.org/2000/svg" class="h-7 w-7 text-blue-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
               <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
             </svg>
           </div>
           <div class="flex flex-col">
             <h2 class="text-2xl md:text-3xl font-black text-gray-800 tracking-tight leading-none">
               {{ activeMode === 'laboral' ? t('laboral_calendar') : t('vacation_control') }}
               <span v-if="activeMode === 'vacaciones'" class="ml-3 inline-flex items-center px-3 py-1 rounded-full text-sm font-bold bg-green-100 text-green-700 border border-green-200">
                 {{ vacations.length }} {{ t('days') }}
               </span>
             </h2>
             <p v-if="annualPlannedHours > 0" class="text-sm font-bold text-blue-600 mt-2 flex items-center gap-2">
               <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                 <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
               </svg>
               {{ t('annual_total_hours') }}: <span class="bg-blue-100 px-2 py-0.5 rounded-lg ml-1">{{ annualPlannedHours.toFixed(1) }}h</span>
             </p>
           </div>
        </div>
        
        <!-- Selector de Año -->
        <div class="flex items-center bg-gray-50 p-1 rounded-xl border border-gray-100 min-w-[200px] shadow-sm">
          <button @click="añoAnterior" class="bg-white hover:bg-white p-2.5 rounded-lg transition-all shadow-sm border border-gray-200">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-gray-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
            </svg>
          </button>
          <div class="px-6 font-black text-blue-700 text-xl tabular-nums text-center flex-1 tracking-widest">{{ añoActual }}</div>
          <button @click="añoSiguiente" class="bg-white hover:bg-white p-2.5 rounded-lg transition-all shadow-sm border border-gray-200">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-gray-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
            </svg>
          </button>
        </div>

        <!-- Acceso rápido a Gestión de Conceptos (Solo ADMIN/SUPER en modo CONCEPTOS) -->
        <button 
          v-if="(userRole || '').toUpperCase() !== 'USER' && activeMode === 'conceptos'"
          @click="showConceptManager = true"
          class="flex items-center gap-2 px-4 py-3 bg-white border border-gray-200 text-blue-600 rounded-xl font-bold text-sm hover:bg-blue-50 transition-all shadow-sm hover:shadow-md"
        >
          <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
          </svg>
          <span class="hidden md:inline">{{ t('concepts') }}</span>
        </button>
      </div>

      <!-- Leyenda Móvil -->
      <div class="md:hidden max-w-6xl mx-auto mb-6 bg-white p-4 rounded-xl shadow-sm border border-gray-100">
        <h4 class="text-[10px] font-bold text-gray-400 uppercase tracking-wider mb-2">{{ t('legend') }}</h4>
        <div class="flex flex-wrap gap-3">
          <div class="flex items-center gap-1.5 text-xs font-medium text-gray-600">
            <div class="w-3.5 h-3.5 bg-red-400 rounded-sm"></div><span>{{ t('holiday') }}</span>
          </div>
          <div class="flex items-center gap-1.5 text-xs font-medium text-gray-600">
            <div class="w-3.5 h-3.5 bg-sky-400 rounded-sm"></div><span>{{ t('workday_ext') }}</span>
          </div>
          <template v-if="activeMode === 'vacaciones'">
            <div class="flex items-center gap-1.5 text-xs font-medium text-gray-600">
              <div class="w-3.5 h-3.5 bg-green-400 rounded-sm shadow-sm"></div><span>{{ t('approved') }}</span>
            </div>
            <div class="flex items-center gap-1.5 text-xs font-medium text-gray-600">
              <div class="w-3.5 h-3.5 bg-amber-100 border border-amber-400 rounded-sm"></div><span>{{ t('requested') }}</span>
            </div>
          </template>
        </div>
      </div>

      <!-- Grid de Meses -->
      <div class="max-w-6xl mx-auto grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6 pb-20">
        <div v-for="(mesNombre, mesIndex) in meses" :key="mesIndex" class="bg-white p-4 rounded-2xl shadow-sm border border-gray-100 hover:shadow-md transition-shadow duration-300">
          <h3 class="text-lg font-bold text-gray-800 mb-4 px-2 flex items-center justify-between">
            {{ mesNombre }}
            <span class="text-[10px] text-gray-300 font-normal uppercase">{{ añoActual }}</span>
          </h3>
          
          <div class="grid grid-cols-7 text-center text-[11px] font-bold text-gray-300 mb-4">
            <div v-for="dia in diasSemana" :key="dia">{{ dia }}</div>
          </div>

          <div class="grid grid-cols-7 gap-1.5 text-center">
            <div v-for="n in obtenerPrimerDiaSemana(mesIndex)" :key="'v-' + mesIndex + '-' + n" class="h-9"></div>
            
            <div
              v-for="dia in obtenerDiasEnMes(mesIndex)"
              :key="'d-' + mesIndex + '-' + dia"
              class="h-9 flex items-center justify-center text-sm rounded-lg transition-all duration-150 select-none relative group"
              :class="[obtenerClaseDia(mesIndex, dia), (activeMode === 'vacaciones' || ((userRole || '').toUpperCase() !== 'USER' && !isMobile)) ? 'cursor-pointer hover:ring-2 hover:ring-blue-300 active:scale-90' : 'cursor-default']"
              :style="obtenerEstiloDia(mesIndex, dia)"
              @click="handleToggle(mesIndex, dia)"
              :title="obtenerTooltipDia(mesIndex, dia)"
            >
              {{ dia }}
              <div v-if="activeMode === 'laboral' && esFestivo(mesIndex, dia)" class="absolute -top-1 -right-1 w-2 h-2 bg-red-600 rounded-full border border-white"></div>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- Modal Solicitudes Pendientes (ADMIN/SUPER) -->
    <div v-if="showRequestsModal" class="fixed inset-0 z-[100] flex items-center justify-center p-4 bg-black/50 backdrop-blur-sm">
      <div class="bg-white w-full max-w-2xl rounded-3xl shadow-2xl overflow-hidden flex flex-col max-h-[80vh]">
        <div class="p-6 border-b flex justify-between items-center bg-amber-50">
          <h2 class="text-xl font-black text-amber-800">{{ t('vacations') }}</h2>
          <button @click="showRequestsModal = false" class="text-gray-400 hover:text-gray-600">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/></svg>
          </button>
        </div>
        
        <div class="flex-1 overflow-y-auto p-6 space-y-4">
          <div v-if="globalPendingRequests.length === 0" class="text-center py-12 text-gray-400 font-bold">
            {{ t('no_pending_requests') }}
          </div>
          <div v-for="req in globalPendingRequests" :key="req.id" class="flex items-center justify-between p-4 bg-gray-50 rounded-2xl border border-gray-100 hover:bg-white hover:shadow-sm transition-all">
            <div class="flex flex-col">
              <span class="font-bold text-gray-800">{{ req.username }}</span>
              <span class="text-sm text-gray-500">{{ formatDateDisplay(req.date) }}</span>
            </div>
            <div class="flex gap-2">
              <button @click="aprobarSolicitud(req.id)" class="px-4 py-2 bg-green-500 text-white rounded-xl text-xs font-bold hover:bg-green-600 transition-colors shadow-sm">{{ t('approve') }}</button>
              <button @click="rechazarSolicitud(req.id)" class="px-4 py-2 bg-red-500 text-white rounded-xl text-xs font-bold hover:bg-red-600 transition-colors shadow-sm">{{ t('reject') }}</button>
            </div>
          </div>
        </div>
        
        <div class="p-4 bg-gray-50 text-center border-t">
          <button @click="showRequestsModal = false" class="text-sm font-bold text-gray-500 hover:text-gray-800 transition-colors">{{ t('close') }}</button>
        </div>
      </div>
    </div>

    <!-- Modal Gestión de Conceptos (CRUD) -->
    <div v-if="showConceptManager" class="fixed inset-0 z-[100] flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm">
      <div class="bg-white w-full max-w-lg rounded-3xl shadow-2xl overflow-hidden flex flex-col">
        <div class="p-6 border-b flex justify-between items-center bg-blue-50">
          <h2 class="text-xl font-black text-blue-800 uppercase tracking-tight">{{ t('concepts') }}</h2>
          <button @click="showConceptManager = false" class="text-gray-400 hover:text-gray-600">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/></svg>
          </button>
        </div>
        
        <div class="p-6 space-y-6 max-h-[60vh] overflow-y-auto">
          <!-- Formulario Mini -->
          <div class="bg-gray-50 p-5 rounded-2xl border border-gray-100 space-y-4">
             <h3 class="text-xs font-bold text-gray-400 uppercase">{{ editingConceptId ? t('edit_concept') : t('add_concept') }}</h3>
             <div class="grid grid-cols-2 gap-4">
               <div class="col-span-2">
                 <input v-model="conceptForm.nombre" :placeholder="t('name')" class="w-full p-2.5 rounded-xl border border-gray-200 text-sm focus:ring-2 focus:ring-blue-500 outline-none" />
               </div>
               <div>
                 <label class="block text-[10px] font-bold text-gray-400 mb-1 ml-1">{{ t('computation_hours') }}</label>
                 <input type="number" v-model="conceptForm.horas" step="0.5" class="w-full p-2.5 rounded-xl border border-gray-200 text-sm focus:ring-2 focus:ring-blue-500 outline-none" />
               </div>
               <div>
                 <label class="block text-[10px] font-bold text-gray-400 mb-1 ml-1">{{ t('color') }}</label>
                 <div class="flex gap-2">
                   <input type="color" v-model="conceptForm.color" class="h-10 w-full rounded-xl border border-gray-200 p-1 cursor-pointer" />
                 </div>
               </div>
             </div>
             <div class="flex gap-2 pt-2">
               <button @click="saveConcept" :disabled="conceptFormLoading" class="flex-1 py-2.5 bg-blue-600 text-white rounded-xl text-sm font-bold hover:bg-blue-700 disabled:opacity-50">
                 {{ conceptFormLoading ? t('saving') : t('save') }}
               </button>
               <button v-if="editingConceptId" @click="resetConceptForm" class="px-4 py-2 bg-gray-200 text-gray-600 rounded-xl text-sm font-bold">
                 {{ t('cancel') }}
               </button>
             </div>
          </div>

          <!-- Lista de Conceptos existenes -->
          <div class="space-y-3">
             <h3 class="text-xs font-bold text-gray-400 uppercase px-1">{{ t('manage') }}</h3>
             <div v-for="c in conceptos" :key="'mgr-'+c.id" class="flex items-center justify-between p-4 bg-white border border-gray-100 rounded-2xl hover:shadow-sm transition-all group">
                <div class="flex items-center gap-3">
                  <div class="w-4 h-4 rounded-full shadow-sm" :style="{ backgroundColor: c.color }"></div>
                  <div class="flex flex-col">
                    <span class="font-bold text-gray-800 text-sm">{{ c.nombre }}</span>
                    <span class="text-[10px] font-medium text-gray-500">{{ c.horas }} {{ t('hours') }} / {{ t('days') }}</span>
                  </div>
                </div>
                <div class="flex gap-1">
                   <button @click="editConcept(c)" class="p-2 text-blue-600 hover:bg-blue-50 rounded-lg transition-colors">
                     <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15.232 5.232l3.536 3.536m-2.036-5.036a2.5 2.5 0 113.536 3.536L6.5 21.036H3v-3.572L16.732 3.732z" /></svg>
                   </button>
                   <button @click="deleteConcept(c.id)" class="p-2 text-red-500 hover:bg-red-50 rounded-lg transition-colors">
                     <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" /></svg>
                   </button>
                </div>
             </div>
          </div>
        </div>
        
        <div class="p-4 bg-gray-50 text-center border-t">
          <button @click="showConceptManager = false" class="text-sm font-bold text-gray-500 hover:text-gray-800 transition-colors">{{ t('close') }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, onBeforeUnmount, computed } from 'vue'
import axiosClient from '../axiosClient'
import { eventBus } from '../components/eventBus'
import { useI18n } from '../i18n'

const { t } = useI18n()

const hoy = new Date()
const añoActual = ref(hoy.getFullYear())
const isMobile = ref(false)
const activeMode = ref('vacaciones')

const userRole = localStorage.getItem('UserRole')
const currentUserId = parseInt(localStorage.getItem('UserId') || '0')
const empresaId = parseInt(localStorage.getItem('EmpresaId') || '0')

const usuariosEmpresa = ref([])
const usuarioSeleccionado = ref(currentUserId)

const laborDays = ref([]) 
const vacations = ref([])  
const pendingRequests = ref([]) 
const globalPendingRequests = ref([]) 
const showRequestsModal = ref(false)

// Estados para Conceptos
const conceptos = ref([])
const userConcepts = ref([])
const conceptoSeleccionado = ref(null)
const showConceptManager = ref(false)
const conceptForm = ref({ id: 0, nombre: '', horas: 8, color: '#3b82f6', empresaId })
const conceptFormLoading = ref(false)
const editingConceptId = ref(null)

const meses = computed(() => [
  t('jan'), t('feb'), t('mar'), t('apr'), t('may'), t('jun'),
  t('jul'), t('aug'), t('sep'), t('oct'), t('nov'), t('dec')
])

const diasSemana = computed(() => [t('mon'), t('tue'), t('wed'), t('thu'), t('fri'), t('sat'), t('sun')])

const annualPlannedHours = computed(() => {
  const selectedId = usuarioSeleccionado.value
  const user = usuariosEmpresa.value.find(u => (u.Id || u.id) == selectedId)
  
  if (!user) {
     if (usuariosEmpresa.value.length > 0)
       console.warn("CALENDAR: Usuario no encontrado en lista", selectedId)
     return 0
  }
  
  const jornada = user.JornadaLaboral || user.jornadaLaboral
  let total = 0
  
  // Cache de festivos para búsqueda rápida
  const festivosSet = new Set(
    laborDays.value
      .filter(l => l.type === 'Festivo')
      .map(l => l.date.split('T')[0])
  )
  
  for (let m = 0; m < 12; m++) {
    const daysInMonth = new Date(añoActual.value, m + 1, 0).getDate()
    for (let d = 1; d <= daysInMonth; d++) {
      const date = new Date(añoActual.value, m, d)
      const dStr = formatDateLocal(añoActual.value, m, d)
      
      // 1. Excepciones
      let hoursFound = false
      if (jornada) {
        const exc = (jornada.Excepciones || jornada.excepciones)?.find(e => {
          const f = e.Fecha || e.fecha || e.Date || e.date
          return f && f.split('T')[0] === dStr
        })
        if (exc) {
          total += Number(exc.Horas || exc.horas || 0)
          hoursFound = true
        }
      }
      if (hoursFound) continue
      
      // 2. Vacaciones (Se descuentan en modo vacaciones y conceptos para ver impacto real)
      if (activeMode.value === 'vacaciones' || activeMode.value === 'conceptos') {
        const isVacation = vacations.value.some(v => (v.Date || v.date || '').split('T')[0] === dStr)
        if (isVacation) continue
      }

      // 2.5 Conceptos (Sustituyen las horas normales por las del concepto si existe)
      const userConcept = userConcepts.value.find(c => (c.Date || c.date || '').split('T')[0] === dStr)
      if (userConcept) {
        // Encontramos el concepto para saber sus horas
        const cDef = conceptos.value.find(c => c.id === (userConcept.ConceptoId || userConcept.conceptoId))
        if (cDef) {
           total += Number(cDef.horas || cDef.Horas || 0)
           continue
        }
      }

      // 3. Festivos
      if (festivosSet.has(dStr)) continue
      
      // 4. Horas diarias (Priorizando Jornada)
      const mes = m + 1
      const dow = date.getDay() // 0=Dom, 1=Lun...
      const det = (jornada?.Detalles || jornada?.detalles)?.find(det => (det.Mes || det.mes) === mes)
      
      let dailyH = 0
      if (det) {
        const h = [
          det.DomingoHoras ?? det.domingoHoras,
          det.LunesHoras ?? det.lunesHoras,
          det.MartesHoras ?? det.martesHoras,
          det.MiercolesHoras ?? det.miercolesHoras,
          det.JuevesHoras ?? det.juevesHoras,
          det.ViernesHoras ?? det.viernesHoras,
          det.SabadoHoras ?? det.sabadoHoras
        ]
        dailyH = Number(h[dow] || 0)
      } else {
        const h = [
          user.DomingoHoras ?? user.domingoHoras,
          user.LunesHoras ?? user.lunesHoras,
          user.MartesHoras ?? user.martesHoras,
          user.MiercolesHoras ?? user.miercolesHoras,
          user.JuevesHoras ?? user.juevesHoras,
          user.ViernesHoras ?? user.viernesHoras,
          user.SabadoHoras ?? user.sabadoHoras
        ]
        dailyH = Number(h[dow] || 0)
      }
      total += dailyH
    }
  }
  console.log("CALENDAR: Total horas anuales calculado:", total)
  return total
})

function handleResize() { isMobile.value = window.innerWidth <= 768 }
function obtenerDiasEnMes(mesIdx) { return new Date(añoActual.value, mesIdx + 1, 0).getDate() }
function obtenerPrimerDiaSemana(mesIdx) {
  let dia = new Date(añoActual.value, mesIdx, 1).getDay()
  return dia === 0 ? 6 : dia - 1
}
function esDomingo(mesIdx, dia) { return new Date(añoActual.value, mesIdx, dia).getDay() === 0 }
function esLaborablePorDefecto(mesIdx, dia) {
  const d = new Date(añoActual.value, mesIdx, dia).getDay()
  return d >= 1 && d <= 5
}
function formatDateLocal(year, mesIdx, dia) {
  const m = String(mesIdx + 1).padStart(2, '0')
  const d = String(dia).padStart(2, '0')
  return `${year}-${m}-${d}`
}
function formatDateDisplay(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return d.toLocaleDateString('es-ES', { day: '2-digit', month: '2-digit', year: 'numeric' })
}

async function cargarLaborDays() {
  try {
    const res = await axiosClient.get(`/api/Calendar/LaborDays/${empresaId}/${añoActual.value}`)
    laborDays.value = res.data
  } catch (e) { console.error(e) }
}

async function cargarVacaciones() {
  try {
    const res = await axiosClient.get(`/api/Calendar/Vacations/${usuarioSeleccionado.value}/${añoActual.value}`)
    vacations.value = res.data
  } catch (e) { console.error(e) }
}

async function cargarPendingRequests() {
  try {
    const rUpper = (userRole || '').toUpperCase();
    if (rUpper === 'ADMIN' || rUpper === 'SUPER') {
      const res = await axiosClient.get(`/api/Calendar/PendingRequests/${empresaId}`)
      globalPendingRequests.value = res.data
      pendingRequests.value = res.data.filter(r => (r.UsuarioId || r.usuarioId) == usuarioSeleccionado.value)
    } else if (currentUserId > 0) {
      const res = await axiosClient.get(`/api/Calendar/MyRequests/${currentUserId}`)
      pendingRequests.value = res.data
    }
  } catch (e) {
    console.error("Error cargando solicitudes", e)
    pendingRequests.value = []
  }
}

async function cargarConceptos() {
  try {
    const res = await axiosClient.get(`/api/Concepto/${empresaId}`)
    conceptos.value = res.data
    if (conceptos.value.length > 0 && !conceptoSeleccionado.value) {
      conceptoSeleccionado.value = conceptos.value[0]
    }
  } catch (e) { console.error(e) }
}

async function cargarConceptosUsuario() {
  try {
    const res = await axiosClient.get(`/api/Calendar/UserConcepts/${usuarioSeleccionado.value}/${añoActual.value}`)
    userConcepts.value = res.data
  } catch (e) { console.error(e) }
}

async function saveConcept() {
  if (!conceptForm.value.nombre) return
  conceptFormLoading.value = true
  try {
    if (editingConceptId.value) {
      await axiosClient.put(`/api/Concepto/${editingConceptId.value}`, conceptForm.value)
    } else {
      await axiosClient.post('/api/Concepto', conceptForm.value)
    }
    await cargarConceptos()
    resetConceptForm()
  } catch (e) { console.error(e) }
  finally { conceptFormLoading.value = false }
}

function editConcept(c) {
  editingConceptId.value = c.id
  conceptForm.value = { ...c }
}

async function deleteConcept(id) {
  if (!confirm(t('confirm_action'))) return
  try {
    await axiosClient.delete(`/api/Concepto/${id}`)
    await cargarConceptos()
    if (conceptoSeleccionado.value?.id === id) conceptoSeleccionado.value = conceptos.value[0] || null
  } catch (e) { console.error(e) }
}

function resetConceptForm() {
  editingConceptId.value = null
  conceptForm.value = { id: 0, nombre: '', horas: 8, color: '#3b82f6', empresaId }
}

async function cargarUsuarios() {
  try {
    if ((userRole || '').toUpperCase() === 'USER') {
      const res = await axiosClient.get(`/api/Usuario/${currentUserId}`)
      usuariosEmpresa.value = [res.data]
      console.log("CALENDAR: Usuario cargado (Perfil USER)", res.data)
      return
    }
    const res = await axiosClient.get('/api/Usuario')
    usuariosEmpresa.value = res.data.filter(u => {
      const uEmpId = u.EmpresaId || u.empresaId || u.empresaID || u.idEmpresa || 0
      return uEmpId == empresaId
    })
    console.log("CALENDAR: Usuarios de empresa cargados:", usuariosEmpresa.value.length)
    if (!usuarioSeleccionado.value && usuariosEmpresa.value.length > 0) {
      usuarioSeleccionado.value = usuariosEmpresa.value[0].Id || usuariosEmpresa.value[0].id
    }
  } catch (e) { console.error("Error cargando usuarios", e) }
}

async function handleToggle(mesIdx, dia) {
  const rUpper = (userRole || '').toUpperCase();
  const dStr = formatDateLocal(añoActual.value, mesIdx, dia)
  const dateISO = `${dStr}T12:00:00Z` 

  if (activeMode.value === 'laboral') {
    if (rUpper !== 'ADMIN' && rUpper !== 'SUPER') return
    const current = laborDays.value.find(l => l.date.split('T')[0] === dStr)
    let nextType = current ? (current.type === 'Festivo' ? 'Laborable' : 'Default') : (esDomingo(mesIdx, dia) ? 'Laborable' : 'Festivo')

    await axiosClient.post('/api/Calendar/LaborDay', { date: dStr, type: nextType, empresaId })
    await cargarLaborDays()
  } else if (activeMode.value === 'vacaciones') {
    // En Móvil: independientemente del rol, siempre se trata como solicitud
    // En Desktop: Admin/Super marca directamente, User solicita
    const forceRequest = isMobile.value || (rUpper !== 'ADMIN' && rUpper !== 'SUPER')

    if (!forceRequest) {
      await axiosClient.post('/api/Calendar/Vacation', { date: dStr, usuarioId: usuarioSeleccionado.value, empresaId })
      await cargarVacaciones()
    } else {
      try {
        const uId = isMobile.value ? currentUserId : (rUpper === 'USER' ? currentUserId : usuarioSeleccionado.value)
        await axiosClient.post('/api/Calendar/RequestVacation', { date: dStr, usuarioId: uId })
        await cargarPendingRequests()
        eventBus.emit('vacation-changed')
      } catch (err) { console.error("Error en solicitud", err) }
    }
  } else if (activeMode.value === 'conceptos') {
    if (rUpper !== 'ADMIN' && rUpper !== 'SUPER') return
    if (conceptos.value.length === 0) return
    
    // Buscar concepto actual en este día para el usuario seleccionado
    const currentUc = userConcepts.value.find(c => (c.Date || c.date || '').split('T')[0] === dStr)
    let nextConceptId = 0
    
    if (!currentUc) {
      // Si no hay, poner el primero de la lista
      nextConceptId = conceptos.value[0].id
    } else {
      // Buscar el índice del concepto actual en la lista maestra
      const currentIndex = conceptos.value.findIndex(c => c.id === (currentUc.ConceptoId || currentUc.conceptoId))
      
      if (currentIndex === -1 || currentIndex === conceptos.value.length - 1) {
         // Si no se encuentra (borrado antes?) o es el último, desmarcar (0)
         nextConceptId = 0
      } else {
         // Pasar al siguiente de la lista
         nextConceptId = conceptos.value[currentIndex + 1].id
      }
    }
    
    await axiosClient.post('/api/Calendar/UserConcept', { 
      date: dStr, 
      usuarioId: usuarioSeleccionado.value, 
      conceptoId: nextConceptId 
    })
    await cargarConceptosUsuario()
  }
}

async function aprobarSolicitud(id) {
  try {
    await axiosClient.post(`/api/Calendar/ApproveRequest/${id}`)
    await refreshAll()
    eventBus.emit('vacation-changed')
  } catch (e) { console.error(e) }
}

async function rechazarSolicitud(id) {
  try {
    await axiosClient.post(`/api/Calendar/RejectRequest/${id}`)
    await refreshAll()
    eventBus.emit('vacation-changed')
  } catch (e) { console.error(e) }
}

function obtenerClaseDia(mesIdx, dia) {
  const dStr = formatDateLocal(añoActual.value, mesIdx, dia)
  
  // 1. Prioridad: Conceptos (Modo Conceptos)
  // 1. Prioridad: Conceptos (Solo visible en modo CONCEPTOS)
  if (activeMode.value === 'conceptos') {
    const uc = userConcepts.value.find(c => (c.Date || c.date || '').split('T')[0] === dStr)
    if (uc) return 'text-white font-bold shadow-sm shadow-inner'
  }

  // 2. Vacaciones y Solicitudes
  if (activeMode.value === 'vacaciones' || activeMode.value === 'conceptos') {
    if (vacations.value.some(v => (v.Date || v.date || '').split('T')[0] === dStr)) return 'bg-green-400 text-white font-bold shadow-sm'
    if (pendingRequests.value.some(r => (r.Date || r.date || '').split('T')[0] === dStr)) return 'bg-amber-100 border border-amber-400 text-amber-700 font-bold animate-pulse'
  }

  // 3. Festivos y Laborables marcados
  const laborMark = laborDays.value.find(l => (l.Date || l.date || '').split('T')[0] === dStr)
  if (laborMark) {
    if (laborMark.type === 'Festivo') return 'bg-red-400 text-white font-bold shadow-sm'
    if (laborMark.type === 'Laborable') return 'bg-sky-400 text-white border-blue-500 font-bold shadow-sm'
  }
  if (esDomingo(mesIdx, dia)) return 'bg-red-400/60 text-white font-bold'
  if (esLaborablePorDefecto(mesIdx, dia)) return 'bg-sky-400/60 text-white font-bold'
  return 'bg-white text-gray-500 border border-gray-100'
}

function obtenerEstiloDia(mesIdx, dia) {
  if (activeMode.value !== 'conceptos') return {}
  const dStr = formatDateLocal(añoActual.value, mesIdx, dia)
  const uc = userConcepts.value.find(c => (c.Date || c.date || '').split('T')[0] === dStr)
  if (uc) {
    return { backgroundColor: uc.conceptoColor || uc.ConceptoColor || '#3b82f6' }
  }
  return {}
}

function esFestivo(mesIdx, dia) {
  const dStr = formatDateLocal(añoActual.value, mesIdx, dia)
  const mark = laborDays.value.find(l => l.date.split('T')[0] === dStr)
  if (mark) return mark.type === 'Festivo'
  return esDomingo(mesIdx, dia)
}

function obtenerTooltipDia(mesIdx, dia) {
  const dStr = formatDateLocal(añoActual.value, mesIdx, dia)
  if (vacations.value.some(v => v.date.split('T')[0] === dStr)) return t('approved')
  if (pendingRequests.value.some(r => r.date.split('T')[0] === dStr)) return t('pending_approval')
  return ''
}

function añoAnterior() { añoActual.value--; refreshAll() }
function añoSiguiente() { añoActual.value++; refreshAll() }

async function refreshAll() {
  await cargarLaborDays()
  await cargarVacaciones()
  await cargarPendingRequests()
  await cargarConceptos()
  await cargarConceptosUsuario()
}

watch(usuarioSeleccionado, refreshAll)

onMounted(async () => {
  handleResize()
  window.addEventListener('resize', handleResize)
  if (isMobile.value) {
    activeMode.value = 'vacaciones'
    usuarioSeleccionado.value = currentUserId
  }
  await refreshAll()
  await cargarUsuarios()
})

onBeforeUnmount(() => window.removeEventListener('resize', handleResize))
</script>

<style scoped>
.transition-all { transition: all 0.2s ease; }
@media (max-width: 640px) { .h-9 { height: 10vw; font-size: 0.75rem; } }
</style>
