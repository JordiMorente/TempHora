import { createRouter, createWebHistory } from "vue-router";
import DefaultLayout from '../components/DefaultLayout.vue';
import Home from '../views/Login.vue'
import Contact from '../views/Contact.vue'
import Transfer from '../views/Transfers.vue'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import Homelogged from '../views/Homelogged.vue'
import Calendar from '../views/Calendar.vue'
import Empresas from '../views/Empresas.vue'
import Usuarios from '../views/Usuarios.vue'
import MantEmpresa from '../views/MantEmpresa.vue'
import MantUsuario from '../views/MantUsuario.vue'
import RegistrosFinal from '../views/RegistrosFinal.vue'
import Jornadas from '../views/Jornadas.vue'

const routes = [
  {
    path: '/',
    component: DefaultLayout,
    children: [
      {
        path: "/jornadas",
        name: "jornadas",
        component: Jornadas,
      },
    {
        path: "/MantUsuario",
        name: "mantusuario",
        component: MantUsuario,
      },      
    {
        path: "/MantEmpresa",
        name: "mantempresa",
        component: MantEmpresa,
      },
      {
        path: "/empresas",
        name: "empresas",
        component: Empresas,
      },
      {
        path: "/usuarios",
        name: "usuarios",
        component: Usuarios,
      },      
      {
        path: "/",
        name: "home",
        component: Home,
      },
      {
        path: "/register",
        name: "register",
        component: Register,
      },
      {
        path: "/login",
        name: "login",
        component: Login,
      },
      {
        path: "/contact",
        name: "contact",
        component: Contact,
      },
      {
        path: "/transfers",
        name: "transfers",
        component: Transfer,
      },
      {
        path: "/homelogged",
        name: "homelogged",
        component: Homelogged,
      },
      {
        path: "/calendar",
        name: "calendar",
        component: Calendar,
      },
      {
        path: "/registros",
        name: "registros",
        component: RegistrosFinal,
      }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
