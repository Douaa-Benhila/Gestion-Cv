<script setup>
import { ref, inject, onMounted } from "vue";

const user = inject("user");
const message = ref("");

const person = ref({
    lastname: "",
    name: "",
    mail: "",
    website: "",
    birthDate: "",
    password: ""
});

async function createPerson() {
    try {
        const response = await user.value.axios.post("api/person", {
            ...person.value,
            birthDate: person.value.birthDate || null
        });

        window.location.hash = "cv/" + response.data.id;

    } catch (error) {
        message.value = "Impossible de créer la personne. Vérifiez les informations.";
    }
}

onMounted(() => {
    if (!user.value.authenticated) {
        window.location.hash = "login";
    }
});
</script>

<template>
    <div class="form-page">

        <h2>Créer une personne</h2>

        <p class="text-secondary mb-4">
            Ajouter un nouveau profil à l'annuaire.
        </p>

        <div v-if="message" class="alert alert-danger">
            {{ message }}
        </div>

        <form @submit.prevent="createPerson">

            <div class="row mb-3">

                <div class="col-md-6">
                    <label class="form-label">Nom</label>
                    <input v-model="person.lastname"
                           class="form-control"
                           minlength="2"
                           maxlength="20"
                           required>
                </div>

                <div class="col-md-6">
                    <label class="form-label">Prénom</label>
                    <input v-model="person.name"
                           class="form-control"
                           minlength="2"
                           maxlength="20"
                           required>
                </div>

            </div>

            <div class="mb-3">
                <label class="form-label">Adresse électronique</label>
                <input type="email"
                       v-model="person.mail"
                       class="form-control"
                       required>
            </div>

            <div class="mb-3">
                <label class="form-label">Date de naissance</label>
                <input type="date"
                       v-model="person.birthDate"
                       class="form-control">
            </div>

            <div class="mb-3">
                <label class="form-label">Site web</label>
                <input type="url"
                       v-model="person.website"
                       class="form-control"
                       placeholder="https://...">
            </div>

            <div class="mb-4">
                <label class="form-label">Mot de passe</label>
                <input type="password"
                       v-model="person.password"
                       class="form-control"
                       autocomplete="new-password"
                       required>
            </div>

            <button type="submit" class="btn btn-primary me-2">
                <i class="bi bi-person-plus me-2"></i>
                Créer la personne
            </button>

            <a href="#persons" class="btn btn-secondary">
                Annuler
            </a>

        </form>

    </div>
</template>