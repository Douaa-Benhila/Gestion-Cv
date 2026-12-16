<script setup>
import { ref, inject, onMounted } from "vue";

const user = inject("user");

const props = defineProps({
    personId: String
});

const person = ref(null);
const activities = ref([]);
const page = ref(0);
const totalPages = ref(0);
const message = ref("");

async function loadPerson() {
    const response = await user.value.axios.get(
        `api/person/${props.personId}`
    );
    person.value = response.data;
}

async function loadActivities(pageNumber = 0) {
    const response = await user.value.axios.get(
        `api/activity/person/${props.personId}`,
        {
            params: {
                page: pageNumber,
                size: 5
            }
        }
    );

    activities.value = response.data.content;
    page.value = response.data.number;
    totalPages.value = response.data.totalPages;
}

onMounted(async () => {
    try {
        await loadPerson();
        await loadActivities();
    } catch (error) {
        message.value = "Impossible de charger le CV";
    }
});
</script>

<template>
    <a href="#persons" class="btn btn-secondary mb-3">
        Retour
    </a>

    <div v-if="message" class="alert alert-danger">
        {{ message }}
    </div>

    <div v-if="person">
        <h2>CV de {{ person.name }} {{ person.lastname }}</h2>

        <p>Email : {{ person.mail }}</p>

        <h4 class="mt-4">Activités</h4>

        <p v-if="activities.length === 0">
            Aucune activité.
        </p>

        <div v-for="activity in activities"
             :key="activity.id"
             class="card mb-3">

            <div class="card-body">
                <h5>{{ activity.title }}</h5>

                <p>{{ activity.year }} - {{ activity.nature }}</p>
                <p>{{ activity.description }}</p>
                <p>{{ activity.webAdd }}</p>
            </div>
        </div>

        <button class="btn btn-secondary me-2"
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