<script setup>
import { ref, inject, onMounted } from "vue";

const user = inject("user");
const message = ref("");
const errors = ref({});

const person = ref({
    lastname: "",
    name: "",
    mail: "",
    website: "",
    birthDate: "",
    password: ""
});

async function createPerson() {
    errors.value = {};
    message.value = "";

    try {
        const response = await user.value.axios.post("api/person", {
            ...person.value,
            birthDate: person.value.birthDate || null
        });

        window.location.hash = "cv/" + response.data.id;

    } catch (error) {
        const data = error.response?.data;
        const status = error.response?.status;

        if (typeof data === "string" && [400, 404, 409].includes(status)) {
            message.value = data;
        } else if (status === 400 && data && typeof data === "object") {
            errors.value = data;
        } else {
            message.value = "Une erreur est survenue";
        }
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

        <form @submit.prevent="createPerson" novalidate>

            <div class="row mb-3">

                <div class="col-md-6">
                    <label class="form-label">Nom</label>

                    <input v-model="person.lastname"
                           class="form-control"
                           :class="{ 'is-invalid': errors.lastname }"
                           required>

                    <div v-if="errors.lastname" class="invalid-feedback">
                        {{ errors.lastname }}
                    </div>
                </div>

                <div class="col-md-6">
                    <label class="form-label">Prénom</label>

                    <input v-model="person.name"
                           class="form-control"
                           :class="{ 'is-invalid': errors.name }"
                           required>

                    <div v-if="errors.name" class="invalid-feedback">
                        {{ errors.name }}
                    </div>
                </div>

            </div>

            <div class="mb-3">
                <label class="form-label">Adresse électronique</label>

                <input type="email"
                       v-model="person.mail"
                       class="form-control"
                       :class="{ 'is-invalid': errors.mail }"
                       required>

                <div v-if="errors.mail" class="invalid-feedback">
                    {{ errors.mail }}
                </div>
            </div>

            <div class="mb-3">
                <label class="form-label">Date de naissance</label>

                <input type="date"
                       v-model="person.birthDate"
                       class="form-control"
                       :class="{ 'is-invalid': errors.birthDate }">

                <div v-if="errors.birthDate" class="invalid-feedback">
                    {{ errors.birthDate }}
                </div>
            </div>

            <div class="mb-3">
                <label class="form-label">Site web</label>

                <input type="url"
                       v-model="person.website"
                       class="form-control"
                       :class="{ 'is-invalid': errors.website }"
                       placeholder="https://...">

                <div v-if="errors.website" class="invalid-feedback">
                    {{ errors.website }}
                </div>
            </div>

            <div class="mb-4">
                <label class="form-label">Mot de passe</label>

                <input type="password"
                       v-model="person.password"
                       class="form-control"
                       :class="{ 'is-invalid': errors.password }"
                       autocomplete="new-password"
                       required>

                <div v-if="errors.password" class="invalid-feedback">
                    {{ errors.password }}
                </div>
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