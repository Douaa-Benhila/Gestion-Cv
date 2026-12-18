<script setup>
import { ref, computed, inject, onMounted } from "vue";

const user = inject("user");

const props = defineProps({
    activityId: String
});

const editing = computed(() => !!props.activityId);

const message = ref("");
const errors = ref({});


const activity = ref({
    year: new Date().getFullYear(),
    nature: "",
    title: "",
    description: "",
    webAdd: ""
});

async function loadActivity() {
    try {
        const response = await user.value.axios.get(
            `api/activity/${props.activityId}`
        );

        activity.value = response.data;
    } catch (error) {
        message.value = "Impossible de charger l'activité";
    }
}


async function saveActivity() {
    errors.value = {};
    message.value = "";

    try {
        const data = {
            ...activity.value,
            year: activity.value.year === "" ? null : activity.value.year,
            nature: activity.value.nature || null
        };

        if (editing.value) {
            await user.value.axios.put(
                `api/activity/${props.activityId}`,
                data
            );
        } else {
            const person = await user.value.whoami();

            await user.value.axios.post(
                `api/activity/person/${person.id}`,
                data
            );
        }

        window.location.hash = "my-cv";

    } catch (error) {
    const data = error.response?.data;
    const status = error.response?.status;

    if (status === 400 && data && typeof data === "object") {
        errors.value = data;
    } else if (typeof data === "string" && [400, 404, 409].includes(status)) {
        message.value = data;
    } else {
        message.value = "Impossible d'enregistrer l'activité";
    }
}
}

onMounted(() => {
    if (!user.value.authenticated) {
        window.location.hash = "login";
        return;
    }

    if (editing.value) {
        loadActivity();
    }
});
</script>

<template>
    <div class="form-page">

        <h2 class="mb-4">
            {{ editing ? "Modifier une activité" : "Ajouter une activité" }}
        </h2>

        <div v-if="message" class="alert alert-danger">
            {{ message }}
        </div>

        <form @submit.prevent="saveActivity" novalidate>

            <div class="row mb-3">

                <div class="col-md-6">
                    <label class="form-label">Année</label>

                    <input type="number"
                           v-model.number="activity.year"
                           class="form-control"
                           :class="{ 'is-invalid': errors.year }">

                    <div v-if="errors.year" class="invalid-feedback">
                        {{ errors.year }}
                    </div>
                </div>

                <div class="col-md-6">
                    <label class="form-label">Nature</label>

                    <select v-model="activity.nature"
                            class="form-select"
                            :class="{ 'is-invalid': errors.nature }">

                        <option disabled value="">
                            Sélectionner une nature
                        </option>

                        <option value="FORMATION">Formation</option>

                        <option value="EXPERIENCE_PROFESSIONNELLE">
                            Expérience professionnelle
                        </option>

                        <option value="PROJETS">Projet</option>
                        <option value="AUTRE">Autre</option>

                    </select>

                    <div v-if="errors.nature" class="invalid-feedback">
                        {{ errors.nature }}
                    </div>
                </div>

            </div>

            <div class="mb-3">
                <label class="form-label">Titre</label>

                <input v-model="activity.title"
                       class="form-control"
                       :class="{ 'is-invalid': errors.title }">

                <div v-if="errors.title" class="invalid-feedback">
                    {{ errors.title }}
                </div>
            </div>

            <div class="mb-3">
                <label class="form-label">Description</label>

                <textarea v-model="activity.description"
                          class="form-control"
                          :class="{ 'is-invalid': errors.description }"
                          rows="5"></textarea>

                <div v-if="errors.description" class="invalid-feedback">
                    {{ errors.description }}
                </div>
            </div>

            <div class="mb-4">
                <label class="form-label">Site web</label>

                <input type="url"
                       v-model="activity.webAdd"
                       placeholder="https://..."
                       class="form-control"
                       :class="{ 'is-invalid': errors.webAdd }">

                <div v-if="errors.webAdd" class="invalid-feedback">
                    {{ errors.webAdd }}
                </div>
            </div>

            <button type="submit" class="btn btn-primary me-2">
                <i class="bi bi-check-lg me-2"></i>
                Enregistrer
            </button>

            <a href="#my-cv" class="btn btn-secondary">
                Annuler
            </a>

        </form>

    </div>
</template>