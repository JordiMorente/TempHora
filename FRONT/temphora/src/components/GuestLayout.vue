<template>
  <navbar />
  <main>
    <div class="max-w-[1200px] mx-auto">
      <router-view />
    </div>
    <footer>
        <div id="footer">© 2025 PickUS.education | All Rights Reserved |
            <a href="http://touware.com " target="_blank ">TouWare.com</a>
        </div>
    </footer>
  </main>
       
</template>

<script setup>
import Navbar from "../components/Navbarlogin.vue";
</script>

<style lang="scss" scoped>
html {
  min-height: 100%;
  position: relative;
}
body {
  margin: 0;
  margin-bottom: 40px;
}
body{
  margin: 0; 
  padding: 0;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  background-color: #182a3f;
  min-height: 100vh;
}
footer {
  background-color: rgb(9, 2, 44);
  position: absolute;
  bottom: 0;
  width: 100%;
  height: 70px;
  color: white;
}

</style>