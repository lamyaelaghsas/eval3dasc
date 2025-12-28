<script setup lang="ts">
import { ref, onMounted } from 'vue'
import type { Patient } from '@/model/entity/Patient'
import type { Consultation } from '@/model/entity/Consultation'
import type { Specialty } from '@/model/entity/Specialty'
import type { Doctor } from '@/model/entity/Doctor'
import type { ConsultationVM } from '@/model/viewmodel/ConsultationVM'
import type { PatientAccessLayer } from '@/model/dao/PatientAccessLayer'
import type { ConsultationAccessLayer } from '@/model/dao/ConsultationAccessLayer'
import type { SpecialtyAccessLayer } from '@/model/dao/SpecialtyAccessLayer'
import type { DoctorAccessLayer } from '@/model/dao/DoctorAccessLayer'
import { PatientDAO } from '@/model/dao/implementation/PatientDAO'
import { ConsultationDAO } from '@/model/dao/implementation/ConsultationDAO'
import { SpecialtyDAO } from '@/model/dao/implementation/SpecialtyDAO'
import { DoctorDAO } from '@/model/dao/implementation/DoctorDAO'
import LoginPatient from '@/components/LoginPatient.vue'
import MyConsultations from '@/components/MyConsultations.vue'
import AvailableConsultations from '@/components/AvailableConsultations.vue'

// Références réactives
const isLoggedIn = ref<boolean>(false)
const currentPatient = ref<Patient | null>(null)
const myConsultations = ref<Array<Consultation>>([])
const specialties = ref<Array<Specialty>>([])
const doctors = ref<Array<Doctor>>([])
const availableConsultations = ref<Array<Consultation>>([])
const showAvailableConsultations = ref<boolean>(false)

// Refs non réactives
const patientDAO: PatientAccessLayer = new PatientDAO()
const consultationDAO: ConsultationAccessLayer = new ConsultationDAO()
const specialtyDAO: SpecialtyAccessLayer = new SpecialtyDAO()
const doctorDAO: DoctorAccessLayer = new DoctorDAO()

// Méthodes async
async function handleLogin(patient: Patient): Promise<void> {
  await patientDAO.save(patient)
  currentPatient.value = patient
  isLoggedIn.value = true
  await consultationDAO.load({ patientId: currentPatient.value.id! })
  myConsultations.value = consultationDAO.getList()
}

async function handleDeleteConsultation(id: number): Promise<void> {
  await consultationDAO.delete(id)
  await consultationDAO.load({ patientId: currentPatient.value!.id! })
  myConsultations.value = consultationDAO.getList()
}

async function handleNewAppointment(): Promise<void> {
  await consultationDAO.load()
  availableConsultations.value = consultationDAO.getList()
  showAvailableConsultations.value = true
}

async function filterConsultations(consultationVM?: ConsultationVM): Promise<void> {
  await consultationDAO.load(consultationVM)
  availableConsultations.value = consultationDAO.getList()
}

async function handleReserveConsultation(consultation: Consultation, reason: string,): Promise<void> {
  consultation.patientId = currentPatient.value!.id!
  consultation.reason = reason
  await consultationDAO.save(consultation)
  await consultationDAO.load({ patientId: currentPatient.value!.id! })
  myConsultations.value = consultationDAO.getList()
  showAvailableConsultations.value = false
}

// Methods
function handleCancelSearch() {
  showAvailableConsultations.value = false
}

function handleLogout() {
  isLoggedIn.value = false
  currentPatient.value = null
  myConsultations.value = []
  showAvailableConsultations.value = false
}

// Appel initial
onMounted(async () => {
  specialties.value = await specialtyDAO.load()
  doctors.value = await doctorDAO.load()
})
</script>

<template>
  <div class="main-container">
    <h1>Gestion des Consultations Médicales</h1>

    <LoginPatient v-if="!isLoggedIn" @login-success="handleLogin" />

    <div v-else class="logged-in-area">
      <MyConsultations
        :consultations="myConsultations"
        :patient-id="currentPatient!.id!"
        @delete-consultation="handleDeleteConsultation"
        @new-appointment="handleNewAppointment"
        @logout="handleLogout"
      />

      <AvailableConsultations
        v-if="showAvailableConsultations"
        :specialties="specialties"
        :doctors="doctors"
        :consultations="availableConsultations"
        :patient-id="currentPatient!.id!"
        @filter-consultations="filterConsultations"
        @reserve-consultation="handleReserveConsultation"
        @cancel="handleCancelSearch"
      />
    </div>
  </div>
</template>

<style>
body {
  background-color: #d0e7f9;
}

.main-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
}

.logged-in-area {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
}
</style>
