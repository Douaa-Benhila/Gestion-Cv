<script setup>
import { ref, computed, provide, onMounted, onUnmounted } from "vue";

import PersonList from "./components/PersonList.vue";
import Login from "./components/Login.vue";
import Logout from "./components/Logout.vue";
import MyCv from "./components/MyCv.vue";
import CreatePerson from "./components/CreatePerson.vue";
import NotFound from "./components/NotFound.vue";
import Home from "./components/Home.vue";
import CvDetails from "./components/CvDetails.vue";
import User from "./user.js";
import ActivityForm from "./components/ActivityForm.vue";
import ProfileForm from "./components/ProfileForm.vue";
import ChangePassword from "./components/ChangePassword.vue";


const user = ref(new User());
provide("user", user);

const currentPath = ref(window.location.hash);

const routes = {
    home: Home,
    persons: PersonList,
    login: Login,
    logout: Logout,
    cv: CvDetails,
    profile: ProfileForm,
    password: ChangePassword,
    "my-cv": MyCv,
    "person-create": CreatePerson,
    "activity-create": ActivityForm,
    "activity-edit": ActivityForm
};

const routeParts = computed(() =>
    currentPath.value.slice(1).split("/")
);

const currentView = computed(() =>
    routes[routeParts.value[0] || "home"] || NotFound
);

const routeProps = computed(() => {
    if (routeParts.value[0] === "cv") {
        return { personId: routeParts.value[1] };
    }

    if (routeParts.value[0] === "activity-edit") {
        return { activityId: routeParts.value[1] };
    }

    return {};
});

function updatePath() {
    currentPath.value = window.location.hash;
}

onMounted(async () => {
    window.addEventListener("hashchange", updatePath);

    if (user.value.authenticated) {
        try {
            await user.value.whoami();
        } catch (error) {
            user.value.logout();
        }
    }
});

onUnmounted(() => {
    window.removeEventListener("hashchange", updatePath);
});
</script>

<template>
    <nav class="navbar navbar-expand site-navbar">
    <div class="container">

        <a class="navbar-brand" href="#home">
            Gestion CV<span>.</span>
        </a>

        <div class="navbar-nav ms-auto align-items-center">

            <a class="nav-link"
               :class="{ active: routeParts[0] === 'home' || !routeParts[0] }"
               href="#home">
                Accueil
            </a>

            <a class="nav-link"
               :class="{ active: routeParts[0] === 'persons' || routeParts[0] === 'cv' }"
               href="#persons">
                Annuaire
            </a>

            <a v-if="user.authenticated"
               class="nav-link"
               :class="{ active: routeParts[0] === 'my-cv' }"
               href="#my-cv">
                Mon CV
            </a>

            <a v-if="user.authenticated"
               class="nav-link"
               :class="{ active: routeParts[0] === 'person-create' }"
               href="#person-create">
                Coopter
            </a>

            <a v-if="user.authenticated"
            class="nav-link" href="#profile">
                Mon profil
            </a>

            <a v-if="!user.authenticated"
               class="btn login-btn ms-3"
               href="#login">
                <i class="bi bi-person me-1"></i>
                Connexion
            </a>

            <a v-if="user.authenticated"
               class="nav-link"
               href="#logout"
               title="Déconnexion">
                <i class="bi bi-box-arrow-right me-1"></i>
                Déconnexion
            </a>

        </div>
    </div>
</nav>

    <main class="container py-4">
        <component
            :is="currentView"
            :key="currentPath"
            v-bind="routeProps"
        />
    </main>
</template>