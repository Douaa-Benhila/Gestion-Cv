<script setup>
import { ref, inject, onMounted } from "vue";

const user = inject("user");

const props = defineProps({
    personId: String
});

const person = ref(null);
const activities = ref([]);
const message = ref("");

async function loadPerson() {
    const response = await user.value.axios.get(
        `api/person/${props.personId}`
    );
    person.value = response.data;
}

async function loadActivities() {
    activities.value = [];

    let pageNumber = 0;
    let last = false;

    while (!last) {
        const response = await user.value.axios.get(
            `api/activity/person/${props.personId}`,
            {
                params: {
                    page: pageNumber,
                    size: 50
                }
            }
        );

        activities.value.push(...response.data.content);

        last = response.data.last;
        pageNumber++;
    }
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
    <div class="cv-page">

        <a href="#persons" class="cv-back">
            <i class="bi bi-arrow-left me-2"></i>
            Retour à l'annuaire
        </a>

        <div v-if="message" class="alert alert-danger mt-3">
            {{ message }}
        </div>

        <div v-if="person">

            <div class="cv-header">

                <div class="cv-avatar">
                    {{ person.name.charAt(0) }}{{ person.lastname.charAt(0) }}
                </div>

                <div>
                    <h2>{{ person.name }} {{ person.lastname }}</h2>

                    <p>
                        <i class="bi bi-envelope me-2"></i>
                        {{ person.mail }}
                    </p>

                    <p v-if="person.website">
                        <i class="bi bi-globe me-2"></i>
                        {{ person.website }}
                    </p>

                    <div class="cv-accent"></div>
                </div>

            </div>

            <h3 class="mt-5 mb-4">Parcours</h3>

            <p v-if="activities.length === 0">
                Ce CV ne contient aucune activité.
            </p>

            <div v-for="activity in activities"
                 :key="activity.id"
                 class="cv-activity">

                <div class="cv-year">
                    {{ activity.year }}
                </div>

                <div class="cv-content">

                    <span class="cv-nature">
                        {{ activity.nature.replaceAll("_", " ") }}
                    </span>

                    <h5>{{ activity.title }}</h5>

                    <p v-if="activity.description">
                        {{ activity.description }}
                    </p>

                    <p v-if="activity.webAdd" class="cv-website">
                        <i class="bi bi-link-45deg"></i>
                        {{ activity.webAdd }}
                    </p>

                </div>

            </div>

        </div>
    </div>
</template>