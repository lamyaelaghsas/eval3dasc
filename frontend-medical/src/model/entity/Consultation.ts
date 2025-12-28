export interface Consultation {
  id?: number | null
  patientId: number
  doctorId: number
  date: string
  hour?: string
  reason?: string
  doctorLastName?: string
  doctorFirstName?: string
  specialtyName?: string
}
