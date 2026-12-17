<script setup>
import { ref, inject, onMounted } from "vue";

const user = inject("user");
const person = ref(null);
const errors = ref({});
const message = ref("");
let oldMail = "";

onMounted(async () => {
    if (!user.value.authenticated) {
        window.location.hash = "login";
        return;
    }

    try {
        const current = await user.value.whoami();
        const response = await user.value.axios.get(`api/person/${current.id}`);

        person.value = response.data;
        oldMail = person.value.mail;
    } catch (error) {
        message.value = "Impossible de charger le profil";
    }
});

async function updateProfile() {
    errors.value = {};
    message.value = "";

    try {
        await user.value.axios.put(
            `api/person/${person.value.id}`,
            person.value
        );

        if (person.value.mail !== oldMail) {
            user.value.logout();
            window.location.hash = "login";
        } else {
            window.location.hash = "my-cv";
        }

    } catch (error) {
        const data = error.response?.data;

        if (error.response?.status === 400 &&
            data && typeof data === "object") {
            errors.value = data;
        } else {
            message.value = typeof data === "string"
                ? data
                : "Impossible de modifier le profil";
        }
    }
}
</script>

<template>
    <div class="form-page">

        <div class="d-flex justify-content-between align-items-start mb-4">
            <div>
                <h2>Mon profil</h2>
                <p class="text-secondary">
                    Modifier mes informations personnelles.
                </p>
            </div>

            <a href="#password" class="btn btn-warning">
                <i class="bi bi-lock me-2"></i>
                Modifier le mot de passe
            </a>
        </div>

        <div v-if="message" class="alert alert-danger">
            {{ message }}
        </div>

        <form v-if="person" @submit.prevent="updateProfile" novalidate>

            <div class="row mb-3">

                <div class="col-md-6">
                    <label class="form-label">Nom</label>

                    <input v-model="person.lastname"
                           class="form-control"
                           :class="{ 'is-invalid': errors.lastname }">

                    <div class="invalid-feedback">
                        {{ errors.lastname }}
                    </div>
                </div>

                <div class="col-md-6">
                    <label class="form-label">Prénom</label>

                    <input v-model="person.name"
                           class="form-control"
                           :class="{ 'is-invalid': errors.name }">

                    <div class="invalid-feedback">
                        {{ errors.name }}
                    </div>
                </div>

            </div>

            <div class="mb-3">
                <label class="form-label">Adresse électronique</label>

                <input type="email"
                       v-model="person.mail"
                       class="form-control"
                       :class="{ 'is-invalid': errors.mail }">

                <div class="invalid-feedback">
                    {{ errors.mail }}
                </div>
            </div>

            <div class="mb-3">
                <label class="form-label">Date de naissance</label>

                <input type="date"
                       v-model="person.birthDate"
                       class="form-control"
                       :class="{ 'is-invalid': errors.birthDate }">

                <div class="invalid-feedback">
                    {{ errors.birthDate }}
                </div>
            </div>

            <div class="mb-4">
                <label class="form-label">Site web</label>

                <input type="url"
                       v-model="person.website"
                       class="form-control"
                       :class="{ 'is-invalid': errors.website }">

                <div class="invalid-feedback">
                    {{ errors.website }}
                </div>
            </div>

            <button type="submit" class="btn btn-primary me-2">
                Enregistrer
            </button>

            <a href="#my-cv" class="btn btn-secondary">
                Annuler
            </a>

        </form>

    </div>
</template>