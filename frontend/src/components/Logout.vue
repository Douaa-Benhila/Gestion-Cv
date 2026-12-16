<script setup>
import { inject, onMounted } from "vue";

const user = inject("user");

onMounted(() => {
    user.value.logout();
    window.location.hash = "persons";
});
</script>

<template>
    <p>Déconnexion...</p>
</template>