<script setup lang="ts">
import { ref, computed } from 'vue'
import type { Consultation } from '@/model/entity/Consultation'

// Props
const props = defineProps<{
  consultations: Consultation[]
  patientId: number
}>()

// Computed
const nbConsultations = computed(() => props.consultations.length)

// Refs
const selectedConsultation = ref<Consultation | null>(null)

// Emits
const emit = defineEmits<{
  (e: 'delete-consultation', id: number): void
  (e: 'new-appointment'): void
  (e: 'logout'): void
}>()

// Methods
function selectConsultation(consultation: Consultation) {
  selectedConsultation.value = consultation
}

function onDelete() {
  if (!selectedConsultation.value) {
    alert('Veuillez sélectionner une consultation à supprimer !')
    return
  }

  if (confirm('Etes-vous certain de vouloir supprimer cette consultation ?')) {
    emit('delete-consultation', selectedConsultation.value.id!)
    selectedConsultation.value = null
  }
}
</script>

<template>
  <div class="mt-5 composant">
    <h2>Mes Consultations Réservées :</h2>
    <p class="text-muted">Nombre de consultations : {{ nbConsultations }}</p>

    <div class="table-responsive">
      <table class="table table-striped table-hover table-bordered">
        <thead>
          <tr>
            <th scope="col" style="font-weight: bold">Date</th>
            <th scope="col" style="font-weight: bold">Heure</th>
            <th scope="col" style="font-weight: bold">Médecin</th>
            <th scope="col" style="font-weight: bold">Spécialité</th>
            <th scope="col" style="font-weight: bold">Raison</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="consultation in props.consultations" :key="consultation.id!"
            @click="selectConsultation(consultation)"
            :class="{ 'table-active': selectedConsultation?.id === consultation.id }"
            style="cursor: pointer"
          >
            <td>{{ consultation.date }}</td>
            <td>{{ consultation.hour }}</td>
            <td>Dr. {{ consultation.doctorLastName }} {{ consultation.doctorFirstName }}</td>
            <td>{{ consultation.specialtyName }}</td>
            <td>{{ consultation.reason || '-' }}</td>
          </tr>
          <tr v-if="consultations.length === 0">
            <td colspan="5" class="text-center text-muted">Aucune consultation réservée</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="buttons-container">
      <button @click="emit('logout')" class="btn btn-danger">Logout</button>
      <button @click="onDelete" class="btn btn-warning" :disabled="!selectedConsultation">
        Supprimer
      </button>
      <button @click="emit('new-appointment')" class="btn btn-success">
        Prendre un autre rendez-vous
      </button>
    </div>
  </div>
</template>

<style scoped>
.composant {
  background-color: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  width: 900px;
  max-width: 90vw;
  margin: 0 auto;
}

.buttons-container {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  justify-content: center;
}

.table-active {
  background-color: #cfe2ff ;
}
</style>
