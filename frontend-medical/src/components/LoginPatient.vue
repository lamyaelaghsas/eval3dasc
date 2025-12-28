<script setup lang="ts">
import { ref } from 'vue'
import type { Patient } from '@/model/entity/Patient'

// Refs
const firstName = ref<string>('')
const lastName = ref<string>('')
const patientId = ref<number | null>(null)
const isNewPatient = ref<boolean>(false)

// Emits
const emit = defineEmits<{
  (e: 'login-success', patient: Patient): void
}>()

// Methods
function onLogin() {
  if (!firstName.value || !lastName.value) {
    alert('Veuillez remplir tous les champs !')
    return
  }

  if (!isNewPatient.value && !patientId.value) {
    alert('Veuillez entrer votre numéro de patient ou cocher "Nouveau Patient"')
    return
  }

  const patient: Patient = {
    id: isNewPatient.value ? null : patientId.value,
    firstName: firstName.value,
    lastName: lastName.value,
  }

  emit('login-success', patient)
}
</script>

<template>
  <div class="mt-5 composant">
    <h2>Identification Patient</h2>
    <div class="form-group">
      <div class="mb-3">
        <label class="form-label">Nom :</label>
        <input v-model="lastName" type="text" class="form-control" placeholder="Dupont" />
      </div>

      <div class="mb-3">
        <label class="form-label">Prénom :</label>
        <input v-model="firstName" type="text" class="form-control" placeholder="Jean" />
      </div>

      <div class="mb-3">
        <label class="form-label">Numéro de patient :</label>
        <input
          v-model.number="patientId" type="number" class="form-control"
          :disabled="isNewPatient" placeholder="123" />
      </div>

      <div class="form-check mb-3">
        <input v-model="isNewPatient" class="form-check-input" type="checkbox" id="newPatientCheck" />
        <label class="form-check-label" for="newPatientCheck"> Nouveau Patient </label>
      </div>

      <button @click="onLogin" class="btn btn-success">Login</button>
    </div>
  </div>
</template>

<style scoped>
.composant {
  background-color: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  width: 500px;
  max-width: 90vw;
  margin: 0 auto;
}

.form-label {
  font-weight: bold;
}
</style>
