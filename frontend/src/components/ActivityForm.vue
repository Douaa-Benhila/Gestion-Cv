<script setup>
import { ref, computed, inject, onMounted } from "vue";

const user = inject("user");

const props = defineProps({
    activityId: String
});

const editing = computed(() => !!props.activityId);

const message = ref("");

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
    try {
        if (editing.value) {
            await user.value.axios.put(
                `api/activity/${props.activityId}`,
                activity.value
            );
        } else {
            const person = await user.value.whoami();

            await user.value.axios.post(
                `api/activity/person/${person.id}`,
                activity.value
            );
        }

        window.location.hash = "my-cv";

    } catch (error) {
        message.value = "Impossible d'enregistrer l'activité";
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

        <form @submit.prevent="saveActivity">

            <div class="row mb-3">

                <div class="col-md-6">
                    <label class="form-label">Année</label>
                    <input type="number"
                           v-model.number="activity.year"
                           min="1900"
                           max="2040"
                           class="form-control"
                           required>
                </div>

                <div class="col-md-6">
                    <label class="form-label">Nature</label>

                    <select v-model="activity.nature"
                            class="form-select" required>

                        <option disabled value="">
                            Sélectionner une nature
                        </option>

                        <option value="FORMATION">Formation</option>
                        <option value="EXPERIENCE_PROFESSIONNELLE">
                            Expérience professionnelle
                        </option>
                        <option value="PROJET">Projet</option>
                        <option value="AUTRE">Autre</option>

                    </select>
                </div>

            </div>

            <div class="mb-3">
                <label class="form-label">Titre</label>
                <input v-model="activity.title"
                       class="form-control" required>
            </div>

            <div class="mb-3">
                <label class="form-label">Description</label>
                <textarea v-model="activity.description"
                          class="form-control"
                          maxlength="2000"
                          rows="5"></textarea>
            </div>

            <div class="mb-4">
                <label class="form-label">Site web</label>
                <input type="url"
                       v-model="activity.webAdd"
                       placeholder="https://..."
                       class="form-control">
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