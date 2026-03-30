<template>
  <div class="page">
    <navbar />
    <main class="content">
      <router-view />
    </main>

    <footer>
        <div id="footer">© 2026 TouWare | All Rights Reserved |
            <a href="http://touware.com" target="_blank">www.touware.com</a>
        </div>
    </footer>
  </div>
</template>

<script setup>
import Navbar from "../components/Navbarhome.vue";
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  min-height: 100vh;

  /* Imagen de fondo */
  background-image: url('../assets/fondo2.png'); /* cambia la ruta */
  background-size: cover;       /* cubre todo el contenedor */
  background-position: center;  /* centra la imagen */
  background-repeat: no-repeat;
}

/* Contenido principal */
.content {
  flex: 1; /* ocupa todo el espacio disponible */
}

/* Footer */
footer {
  height: 70px;
  background-color: rgba(9, 2, 44, 0.9); /* semi-transparente si quieres ver fondo */
  color: white;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding: 0 20px;
  z-index: 10; /* asegurar que esté sobre la imagen */
  position: relative;
}

/* Navbar */
navbar {
  position: relative;
  z-index: 10; /* asegurar que esté sobre la imagen */
}
</style>
