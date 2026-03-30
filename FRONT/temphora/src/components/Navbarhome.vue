
<template>
  <header class="bg-white shadow h-16 flex justify-between items-stretch">
    <!-- Logo + Nombre de Empresa -->
    <!-- SECCIÓN IZQUIERDA -->
    <div class="inline-flex items-center h-full px-5 text-blue-500 font-bold">
      
      <!-- MÓVIL: Botón Hamburguesa -->
      <button 
        v-if="isMobile && $route.name === 'homelogged'" 
        @click="menuOpen = !menuOpen" 
        class="hover:bg-blue-50 p-2 rounded-full transition-colors mr-2 relative"
      >
        <svg xmlns="http://www.w3.org/2000/svg" class="h-8 w-8" viewBox="0 0 24 24" fill="currentColor">
          <path d="M3 18h18v-2H3v2zm0-5h18v-2H3v2zm0-7v2h18V6H3z"/>
        </svg>

        <!-- Dropdown Menu -->
        <div v-if="menuOpen" class="absolute left-0 mt-2 w-48 bg-white border rounded shadow-xl z-50 overflow-hidden font-normal text-gray-800">
          <router-link :to="{ name: 'registros' }" @click="menuOpen = false" class="block px-4 py-3 hover:bg-blue-500 hover:text-white border-b">{{ t('records') }}</router-link>
          <router-link :to="{ name: 'calendar' }" @click="menuOpen = false" class="block px-4 py-3 hover:bg-blue-500 hover:text-white border-b">{{ t('calendar') }}</router-link>
          <button @click="logout(); menuOpen = false" class="w-full text-left px-4 py-3 hover:bg-red-500 hover:text-white">{{ t('logout') }}</button>
        </div>
      </button>

      <!-- MÓVIL: Flecha Volver -->
      <button 
        v-if="isMobile && ($route.name === 'registros' || $route.name === 'calendar')" 
        @click="$router.back()" 
        class="hover:bg-blue-50 p-2 rounded-full transition-colors mr-2"
      >
        <svg xmlns="http://www.w3.org/2000/svg" class="h-8 w-8" viewBox="0 0 24 24" fill="currentColor">
          <path d="M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z"/>
        </svg>
      </button>

      <!-- PC o PANTALLAS NO ESPECIALES MÓVIL -->
      <router-link 
        v-if="!isMobile || ($route.name !== 'homelogged' && $route.name !== 'registros' && $route.name !== 'calendar')"
        :to="{ name: 'home' }"
        class="inline-flex items-center h-full"
      >
        <img
          src="/src/assets/LogoTempHora1.png"
          alt="Logo"
          class="w-[1cm] h-[1cm] object-contain mr-2"
        />
        <span class="username">{{ (isLoggedIn && !isMobile) ? EmpresaName : 'TempHora' }}</span>
      </router-link>

      <!-- MÓVIL: Nombre Empresa/Usuario a la izquierda -->
      <div v-if="isMobile && isLoggedIn && ($route.name === 'homelogged' || $route.name === 'registros' || $route.name === 'calendar')" class="flex flex-col leading-tight">
        <span class="text-[10px] text-gray-500 font-normal uppercase">{{ EmpresaName }}</span>
        <span class="text-sm font-bold">{{ Username }}</span>
      </div>
    </div>

    <!-- Menú derecho -->
    <div class="flex items-stretch h-full gap-1">

      <!-- Nombre de usuario -->
      <div v-if="isLoggedIn && (!isMobile || ($route.name !== 'homelogged' && $route.name !== 'registros' && $route.name !== 'calendar'))" class="flex items-center">
        <span class="username">{{ Username }}</span>
      </div>

      <!-- Opciones solo para SUPER o ADMIN -->
      <router-link 
        v-if="isSuper && isLoggedIn && !isMobile"
        :to="{ name: 'empresas' }"
        class="inline-flex items-center px-4 h-full transition-colors hover:bg-blue-600 hover:text-white"
      >
        {{ t('companies') }}
      </router-link>

      <router-link 
        v-if="isSuper && isLoggedIn && !isMobile"
        :to="{ name: 'usuarios' }"
        class="inline-flex items-center px-4 h-full transition-colors hover:bg-blue-600 hover:text-white"
      >
        {{ t('employees') }}
      </router-link>

      <!-- Opción visible solo si NO está logueado -->
      <router-link 
        v-if="!isLoggedIn && !isMobile"
        :to="{ name: 'contact' }"
        class="inline-flex items-center px-4 h-full transition-colors hover:bg-blue-600 hover:text-white"
      >
        {{ t('contact_us') }}
      </router-link>

      <!-- Escritorio: Registros -->
      <router-link 
        v-if="isLoggedIn && !isMobile"
        :to="{ name: 'homelogged' }"
        class="inline-flex items-center px-4 h-full transition-colors hover:bg-blue-600 hover:text-white"
      >
        {{ t('records') }}
      </router-link>

      <!-- Escritorio: Calendario -->
      <router-link 
        v-if="isLoggedIn && !isMobile"
        :to="{ name: 'calendar' }"
        class="inline-flex items-center px-4 h-full transition-colors hover:bg-blue-600 hover:text-white"
      >
        {{ t('calendar') }}
      </router-link>

      <!-- Notificaciones -->
      <div v-if="isSuper && isLoggedIn && !isMobile" class="relative flex items-center px-4 h-full cursor-pointer hover:bg-blue-50 transition-colors" @click="$router.push({ name: 'calendar', query: { view: 'requests' } })">
        <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6 text-blue-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />
        </svg>
        <span v-if="pendingRequestsCount > 0" class="absolute top-2 right-1 bg-red-600 text-white text-[10px] font-bold px-1.5 py-0.5 rounded-full border-2 border-white animate-pulse">
          {{ pendingRequestsCount }}
        </span>
      </div>

      <!-- Botón Logout -->
      <button
        v-if="isLoggedIn && (!isMobile || ($route.name !== 'registros' && $route.name !== 'calendar'))"
        @click="logout"
        class="inline-flex items-center px-4 h-full transition-colors hover:bg-red-500 hover:text-white"
        :title="t('logout')"
      >
        <span v-if="!isMobile">{{ t('logout') }}</span>
        <svg v-else xmlns="http://www.w3.org/2000/svg" class="h-7 w-7 text-red-500 hover:text-red-700" viewBox="0 0 24 24" fill="currentColor">
          <path d="M13 3h-2v10h2V3zm4.83 2.17l-1.42 1.42C17.99 7.86 19 9.81 19 12c0 3.87-3.13 7-7 7s-7-3.13-7-7c0-2.19 1.01-4.14 2.58-5.42L6.17 5.17C4.23 6.82 3 9.26 3 12c0 4.97 4.03 9 9 9s9-4.03 9-9c0-2.74-1.23-5.18-3.17-6.83z"/>
        </svg>
      </button>
    </div>
  </header>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { eventBus } from '../components/eventBus';
import axiosClient from '../axiosClient';
import { useI18n } from '../i18n';

const { t } = useI18n();
const router = useRouter();
const route = useRoute();

const isLoggedIn = ref(false);
const isSuper = ref(false);
const isMobile = ref(window.innerWidth <= 768);
const menuOpen = ref(false);
const Username = ref('');
const EmpresaName = ref('TempHora');
const role = ref('');
const pendingRequestsCount = ref(0);
let notificationInterval = null;

const checkLogin = () => {
    isLoggedIn.value = !!localStorage.getItem('token');
    Username.value = localStorage.getItem('username') || '';
    EmpresaName.value = localStorage.getItem('EmpresaName') || 'TempHora';
    role.value = localStorage.getItem('UserRole') || '';
    isSuper.value = (role.value.toUpperCase() === 'SUPER' || role.value.toUpperCase() === 'ADMIN');
    console.log("Navbar checkLogin: Role=", role.value, "isSuper=", isSuper.value);
};

const fetchNotificationCount = async () => {
    if (!isLoggedIn.value || !isSuper.value) return;
    try {
        const empresaId = localStorage.getItem('EmpresaId');
        if (!empresaId) return;
        const res = await axiosClient.get(`/api/Calendar/NotificationCount/${empresaId}`);
        pendingRequestsCount.value = res.data;
    } catch (error) {
        console.error("Error fetching notifications:", error);
    }
};

const handleResize = () => {
    isMobile.value = window.innerWidth <= 768;
};

const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    localStorage.removeItem('EmpresaName');
    localStorage.removeItem('UserRole');
    // Mantenemos localStorage.getItem('Language') para que el siguiente login aparezca en su idioma

    isLoggedIn.value = false;
    Username.value = '';
    EmpresaName.value = 'TempHora';
    isSuper.value = false;

    eventBus.emit('auth-changed', false);
    eventBus.emit('user-changed', '');
    eventBus.emit('empresa-changed', 'TempHora');

    setTimeout(() => {
        if (typeof window !== 'undefined' && window.close) window.close();
        router.push({ name: 'login' }); // Corregido el nombre de la ruta a 'login'
    }, 300);
};

onMounted(() => {
    checkLogin();
    window.addEventListener('resize', handleResize);
    
    if (isSuper.value && isLoggedIn.value) {
        fetchNotificationCount();
        notificationInterval = setInterval(fetchNotificationCount, 30000);
    }

    eventBus.on('auth-changed', (status) => {
        isLoggedIn.value = status;
        if (status) {
            checkLogin();
            fetchNotificationCount();
            if (!notificationInterval) {
                notificationInterval = setInterval(fetchNotificationCount, 30000);
            }
        } else {
            if (notificationInterval) clearInterval(notificationInterval);
            notificationInterval = null;
            pendingRequestsCount.value = 0;
        }
    });

    eventBus.on('user-changed', (user) => { 
        Username.value = user; 
    });
    eventBus.on('empresa-changed', (name) => { 
        EmpresaName.value = name; 
    });
    eventBus.on('role-changed', (r) => {
        console.log("Navbar role-changed event:", r);
        role.value = r || '';
        isSuper.value = (role.value.toUpperCase() === 'SUPER' || role.value.toUpperCase() === 'ADMIN');
        if (isSuper.value) fetchNotificationCount();
    });
    eventBus.on('vacation-changed', () => { if (isSuper.value) fetchNotificationCount(); });
});

onBeforeUnmount(() => {
    window.removeEventListener('resize', handleResize);
    if (notificationInterval) clearInterval(notificationInterval);
});

watch(route, () => {
    menuOpen.value = false;
});
</script>

<style scoped>
.username {
  font-weight: bold;
  font-family: 'Arial', sans-serif;
  color: navy;
  margin-right: 40px;
}
</style>
