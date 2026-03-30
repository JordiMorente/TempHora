<template>

 

<!-- End of .container -->
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import store from "../store/index.js";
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

