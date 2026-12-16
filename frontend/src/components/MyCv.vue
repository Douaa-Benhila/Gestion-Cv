<script setup>
import { ref, inject, onMounted } from "vue";

const user = inject("user");
const activities = ref([]);
const page = ref(0);
const totalPages = ref(0);
const message = ref("");

async function loadActivities(pageNumber = 0) {
    try {
        const response = await user.value.axios.get("api/activity/me", {
            params: {
                page: pageNumber,
                size: 5
            }
        });

        activities.value = response.data.content;
        page.value = response.data.number;
        totalPages.value = response.data.totalPages;
    } catch (error) {
        message.value = "Impossible de charger votre CV";
    }
}

async function deleteActivity(id) {
    if (!confirm("Supprimer cette activité ?")) {
        return;
    }

    try {
        await user.value.axios.delete(`api/activity/${id}`);

        if (activities.value.length === 1 && page.value > 0) {
            await loadActivities(page.value - 1);
        } else {
            await loadActivities(page.value);
        }
    } catch (error) {
        message.value = "Impossible de supprimer cette activité";
    }
}

onMounted(() => {
    if (!user.value.authenticated) {
        window.location.hash = "login";
        return;
    }

    loadActivities();
});
</script>

<template>
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h2>Mon CV</h2>
            <p class="text-secondary">
                Gérez vos expériences et vos formations.
            </p>
        </div>

        <a href="#activity-create" class="btn btn-primary">
            <i class="bi bi-plus-lg me-2"></i>
            Ajouter
        </a>
    </div>

    <div v-if="message" class="alert alert-danger">
        {{ message }}
    </div>

    <p v-if="activities.length === 0 && !message">
        Votre CV ne contient aucune activité.
    </p>

    <div v-for="activity in activities"
         :key="activity.id"
         class="card mb-3">

        <div class="card-body d-flex justify-content-between">

            <div>
                <span class="badge bg-primary mb-2">
                    {{ activity.year }}
                </span>

                <h5>{{ activity.title }}</h5>

                <p class="text-secondary">
                    {{ activity.nature }}
                </p>

                <p>{{ activity.description }}</p>
            </div>

            <div class="d-flex align-items-start gap-2">
                <a :href="'#activity-edit/' + activity.id"
                   class="btn btn-outline-primary"
                   title="Modifier">
                    <i class="bi bi-pencil"></i>
                </a>

                <button class="btn btn-outline-danger"
                        title="Supprimer"
                        @click="deleteActivity(activity.id)">
                    <i class="bi bi-trash"></i>
                </button>
            </div>

        </div>
    </div>

    <div v-if="totalPages > 1" class="d-flex gap-2">
        <button class="btn btn-secondary"
                :disabled="page === 0"
                @click="loadActivities(page - 1)">
            Précédent
        </button>

        <button class="btn btn-secondary"
                :disabled="page + 1 >= totalPages"
                @click="loadActivities(page + 1)">
            Suivant
        </button>
    </div>
</template>