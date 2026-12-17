<script setup>
import { ref, inject, onMounted } from "vue";

const user = inject("user");
const currentPassword = ref("");
const newPassword = ref("");
const confirmPassword = ref("");
const message = ref("");
const errors = ref({});

async function changePassword() {
    errors.value = {};
    message.value = "";

    if (newPassword.value !== confirmPassword.value) {
        errors.value.confirmPassword = "Les mots de passe ne correspondent pas";
        return;
    }

    try {
        const person = await user.value.whoami();

        await user.value.axios.put(`api/person/${person.id}/password`, {
            currentPassword: currentPassword.value,
            newPassword: newPassword.value
        });

        user.value.logout();
        window.location.hash = "login";

    } catch (error) {
        const data = error.response?.data;

        if (error.response?.status === 400 &&
            data && typeof data === "object") {
            errors.value = data;
        } else {
            message.value = typeof data === "string"
                ? data
                : "Impossible de modifier le mot de passe";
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
    <div class="form-page login-page">

        <h2 class="mb-4">Modifier le mot de passe</h2>

        <div v-if="message" class="alert alert-danger">
            {{ message }}
        </div>

        <form @submit.prevent="changePassword" novalidate>

            <div class="mb-3">
                <label class="form-label">Mot de passe actuel</label>

                <input type="password"
                       v-model="currentPassword"
                       class="form-control"
                       autocomplete="current-password"
                       :class="{ 'is-invalid': errors.currentPassword }">

                <div class="invalid-feedback">
                    {{ errors.currentPassword }}
                </div>
            </div>

            <div class="mb-3">
                <label class="form-label">Nouveau mot de passe</label>

                <input type="password"
                       v-model="newPassword"
                       class="form-control"
                       autocomplete="new-password"
                       :class="{ 'is-invalid': errors.newPassword }">

                <div class="invalid-feedback">
                    {{ errors.newPassword }}
                </div>
            </div>

            <div class="mb-4">
                <label class="form-label">Confirmer le mot de passe</label>

                <input type="password"
                       v-model="confirmPassword"
                       class="form-control"
                       autocomplete="new-password"
                       :class="{ 'is-invalid': errors.confirmPassword }">

                <div class="invalid-feedback">
                    {{ errors.confirmPassword }}
                </div>
            </div>

            <button type="submit" class="btn btn-primary">
                Enregistrer
            </button>

            <a href="#profile" class="btn btn-secondary w-100 mt-2">
                Annuler
            </a>

        </form>
    </div>
</template>