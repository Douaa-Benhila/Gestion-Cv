<script setup>
import { ref, inject, onMounted } from "vue";

const user = inject("user");

const persons = ref([]);
const query = ref("");
const searchType = ref("lastname");
const page = ref(0);
const totalPages = ref(0);
const message = ref("");

async function loadPersons(pageNumber = 0) {
    try {
        message.value = "";

        let url = "api/person";

        const params = {
            page: pageNumber,
            size: 6
        };

        if (query.value.trim() !== "") {
            url += "/search/" + searchType.value;
            params.q = query.value;
        }

        const response = await user.value.axios.get(url, {
            params: params
        });

        persons.value = response.data.content;
        page.value = response.data.number;
        totalPages.value = response.data.totalPages;

    } catch (error) {
        message.value = "Impossible de charger les personnes";
    }
}

function isMyCv(person) {
    return user.value.authenticated &&
           user.value.name === person.mail;
}

function cvLink(person) {
    if (isMyCv(person)) {
        return "#my-cv";
    }

    return "#cv/" + person.id;
}

onMounted(() => {
    loadPersons();
});
</script>

<template>
    <h2>Annuaire des CV</h2>

    <p class="text-secondary mb-4">
        Découvrez les profils et les parcours.
    </p>

    <form @submit.prevent="loadPersons(0)" class="row g-2 mb-4">

        <div class="col-md-3">
            <select v-model="searchType" class="form-select">
                <option value="lastname">Nom</option>
                <option value="name">Prénom</option>
                <option value="activity">Activité</option>
            </select>
        </div>

        <div class="col-md-6">
            <input v-model="query"
                   class="form-control"
                   placeholder="Rechercher une personne...">
        </div>

        <div class="col-md-3">
            <button type="submit" class="btn btn-primary w-100">
                <i class="bi bi-search me-2"></i>
                Rechercher
            </button>
        </div>

    </form>

    <div v-if="message" class="alert alert-danger">
        {{ message }}
    </div>

    <p v-if="persons.length === 0 && !message">
        Aucune personne trouvée.
    </p>

    <div class="row g-4">

        <div v-for="person in persons"
             :key="person.id"
             class="col-md-6 col-lg-4">

            <div class="card person-card h-100"
                :class="{ 'my-profile-card': isMyCv(person) }">

                <div class="card-body">

                    <div class="d-flex justify-content-between
                                align-items-center mb-3">

                        <div class="person-avatar">
                            {{ person.name.charAt(0) }}
                            {{ person.lastname.charAt(0) }}
                        </div>

                        <span v-if="isMyCv(person)"
                              class="badge profile-badge">
                            Mon profil
                        </span>

                    </div>

                    <h5>
                        {{ person.name }} {{ person.lastname }}
                    </h5>

                    <p class="text-secondary">
                        {{ person.mail }}
                    </p>

                    <hr>

                    <a :href="cvLink(person)"
                       class="d-flex justify-content-between align-items-center">
                        Voir le CV
                        <i class="bi bi-arrow-up-right"></i>
                    </a>

                </div>
            </div>

        </div>

    </div>

    <div v-if="totalPages > 1"
         class="d-flex justify-content-center align-items-center gap-3 mt-4">

        <button class="btn btn-secondary"
                :disabled="page === 0"
                @click="loadPersons(page - 1)">
            Précédent
        </button>

        <span>{{ page + 1 }} / {{ totalPages }}</span>

        <button class="btn btn-secondary"
                :disabled="page + 1 >= totalPages"
                @click="loadPersons(page + 1)">
            Suivant
        </button>

    </div>
</template>