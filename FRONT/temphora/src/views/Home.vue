<template>

</template>


<script setup>
import { computed, onMounted, ref } from "vue";
import store from "../store";
import Meals from "../components/Meals.vue";
import axiosClient from "../axiosClient.js";

const meals = ref([]);

onMounted(async () => {
  for (let i = 0; i < 10; i++) {
    axiosClient
      .get(`random.php`)
      .then(({ data }) => meals.value.push(data.meals[0]));
  }
});

</script>

<style lang="scss" >

.image-container {
  display: flex;
  justify-content: center; /* Centra en horizontal */
  align-items: center;     /* Centra en vertical */
  //height: 400px;           /* Altura del div (ajusta según necesites) */
  border: 1px solid #ccc;  /* opcional, para ver el contenedor */
}

.image-container img {
  max-width: 100%;
  max-height: 100%;
}

</style>
