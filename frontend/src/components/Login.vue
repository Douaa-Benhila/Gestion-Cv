<script setup>
import { ref, inject } from "vue";

const user = inject("user");

const name = ref("");
const password = ref("");
const message = ref("");

async function submitLogin() {
    const ok = await user.value.login(name.value, password.value);

    if (ok) {
        window.location.hash = "persons";
    } else {
        message.value = "Identifiants incorrects ou connexion impossible";
    }
}
</script>

<template>
    <div class="form-page login-page">

        <h2 class="mb-4">Connexion</h2>

        <div v-if="message" class="alert alert-danger">
            {{ message }}
        </div>

        <form @submit.prevent="submitLogin">

            <div class="mb-3">
                <label class="form-label">Adresse électronique</label>
                <input
                    v-model="name"
                    type="email"
                    class="form-control"
                    required
                />
            </div>

            <div class="mb-3">
                <label class="form-label">Mot de passe</label>
                <input
                    v-model="password"
                    type="password"
                    class="form-control"
                    required
                />
            </div>

            <button type="submit" class="btn btn-primary w-100">
                Se connecter
            </button>
        </form>

    </div>
</template>