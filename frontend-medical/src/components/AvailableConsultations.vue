<script setup lang="ts">
import { ref } from 'vue'
import type { Consultation } from '@/model/entity/Consultation'
import type { Specialty } from '@/model/entity/Specialty'
import type { Doctor } from '@/model/entity/Doctor'
import type { ConsultationVM } from '@/model/viewmodel/ConsultationVM'

// Props
const props = defineProps<{
  specialties: Array<Specialty>
  doctors: Array<Doctor>
  consultations: Array<Consultation>
  patientId: number
}>()

// Emits
const emit = defineEmits<{
  (e: 'filter-consultations', consultationVM?: ConsultationVM): void
  (e: 'reserve-consultation', consultation: Consultation, reason: string): void
  (e: 'cancel'): void
}>()

// Refs
const selectedSpecialtyName = ref<string>('')
const selectedDoctorName = ref<string>('')
const selectedConsultation = ref<Consultation | null>(null)
const reservationReason = ref<string>('')
const showReasonInput = ref<boolean>(false)

// Methods
function selectConsultation(consultation: Consultation) {
  selectedConsultation.value = consultation
}

function searchConsultations() {
  const consultationVM: ConsultationVM = {}

  if (selectedSpecialtyName.value) {
    consultationVM.specialty = selectedSpecialtyName.value
  }

  if (selectedDoctorName.value) {
    consultationVM.doctor = selectedDoctorName.value
  }

  emit('filter-consultations', consultationVM)
}

function onReserve() {
  if (!selectedConsultation.value) {
    alert('Veuillez sélectionner une consultation à réserver !')
    return
  }

  showReasonInput.value = true
}

function confirmReservation() {
  if (!reservationReason.value) {
    alert('Veuillez entrer une raison !')
    return
  }

  const consultation: Consultation = {
    id: selectedConsultation.value!.id,
    patientId: selectedConsultation.value!.patientId,
    doctorId: selectedConsultation.value!.doctorId,
    date: selectedConsultation.value!.date,
    hour: selectedConsultation.value!.hour,
    reason: reservationReason.value,
  }

  emit('reserve-consultation', consultation, reservationReason.value)

  showReasonInput.value = false
  reservationReason.value = ''
  selectedConsultation.value = null
}

function cancelReservation() {
  showReasonInput.value = false
  reservationReason.value = ''
}
</script>

<template>
  <div class="mt-5 composant">
    <h2>Consultations Disponibles :</h2>

    <!--raison -->
    <div v-if="showReasonInput" class="mt-3 reason-input-area">
      <h3>Raison de la consultation :</h3>
      <div class="form-group">
        <label>Raison :</label>
        <input v-model="reservationReason" type="text" class="form-control" />
      </div>
      <div class="button-group">
        <button @click="confirmReservation" class="btn btn-success">Confirmer</button>
        <button @click="cancelReservation" class="btn btn-secondary">Annuler</button>
      </div>
    </div>

    <div v-else>
      <!--filtres -->
      <div class="filters mb-3">
        <div class="row">
          <div class="col-md-5">
            <label class="form-label">Spécialité :</label>
            <select
              v-model="selectedSpecialtyName"
              class="form-select"
              @change="searchConsultations"
            >
              <option value="">-- Toutes les spécialités --</option>
              <option
                v-for="specialty in props.specialties"
                :key="specialty.id!"
                :value="specialty.name"
              >
                {{ specialty.name }}
              </option>
            </select>
          </div>

          <div class="col-md-5">
            <label class="form-label">Médecin :</label>
            <select v-model="selectedDoctorName" class="form-select" @change="searchConsultations">
              <option value="">-- Tous les médecins --</option>
              <option v-for="doctor in props.doctors" :key="doctor.id!" :value="doctor.lastName">
                Dr. {{ doctor.lastName }} {{ doctor.firstName }}
              </option>
            </select>
          </div>
        </div>
      </div>

      <!--tableau -->
      <div class="table-responsive">
        <table class="table table-striped table-hover table-bordered">
          <thead>
            <tr>
              <th scope="col" style="font-weight: bold">ID</th>
              <th scope="col" style="font-weight: bold">Date</th>
              <th scope="col" style="font-weight: bold">Heure</th>
              <th scope="col" style="font-weight: bold">Médecin</th>
              <th scope="col" style="font-weight: bold">Spécialité</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="consultation in props.consultations"
              :key="consultation.id!"
              @click="selectConsultation(consultation)"
              :class="{ 'table-active': selectedConsultation?.id === consultation.id }"
              style="cursor: pointer"
            >
              <td>{{ consultation.id }}</td>
              <td>{{ consultation.date }}</td>
              <td>{{ consultation.hour }}</td>
              <td>Dr. {{ consultation.doctorLastName }} {{ consultation.doctorFirstName }}</td>
              <td>{{ consultation.specialtyName }}</td>
            </tr>
            <tr v-if="props.consultations.length === 0">
              <td colspan="5" class="text-center text-muted">Aucune consultation disponible</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Boutons -->
      <div class="buttons-container">
        <button @click="onReserve" class="btn btn-success" :disabled="!selectedConsultation">
          Réserver
        </button>
        <button @click="emit('cancel')" class="btn btn-secondary">Annuler</button>
      </div>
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

.filters {
  margin-bottom: 15px;
}

.buttons-container {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  justify-content: center;
}

.button-group {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

.table-active {
  background-color: #cfe2ff;
}

.reason-input-area {
  background-color: #fff3cd;
  padding: 20px;
  border-radius: 8px;
  border: 2px solid #ffc107;
}
</style>
