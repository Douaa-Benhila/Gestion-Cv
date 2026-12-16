<script setup>
import { inject } from "vue";

const user = inject("user");
</script>

<template>
    <section class="home-hero">
        <h1>
            Votre parcours.<br>
            <span>Vos opportunités.</span>
        </h1>

        <p>
            Découvrez les talents, explorez les parcours
            et construisez votre CV au même endroit.
        </p>

        <a href="#persons" class="btn btn-primary">
            Explorer les CV
            <i class="bi bi-arrow-right ms-2"></i>
        </a>
    </section>

    <div class="row g-4">

        <div class="col-md-4">
            <a href="#persons" class="home-card">

                <div class="card-icon">
                    <i class="bi bi-people"></i>
                </div>

                <h3>Annuaire</h3>
                <p>Découvrir les profils et leurs expériences.</p>

                <span>
                    Consulter les CV
                    <i class="bi bi-arrow-up-right"></i>
                </span>
            </a>
        </div>

        <div class="col-md-4">
            <a :href="user.authenticated ? '#my-cv' : '#login'"
               class="home-card">

                <div class="card-icon">
                    <i class="bi bi-file-earmark-person"></i>
                </div>

                <h3>Mon CV</h3>
                <p>Gérer mes activités et mes expériences.</p>

                <span>
                    Gérer mon CV
                    <i class="bi bi-arrow-up-right"></i>
                </span>
            </a>
        </div>

        <div class="col-md-4">
            <a :href="user.authenticated ? '#person-create' : '#login'"
               class="home-card">

                <div class="card-icon">
                    <i class="bi bi-person-plus"></i>
                </div>

                <h3>Coopter</h3>
                <p>Ajouter une nouvelle personne à l'annuaire.</p>

                <span>
                    Créer une personne
                    <i class="bi bi-arrow-up-right"></i>
                </span>
            </a>
        </div>

    </div>
</template>