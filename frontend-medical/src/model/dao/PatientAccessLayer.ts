import type { Patient } from '../entity/Patient'

export interface PatientAccessLayer {
  save(patient: Patient): Promise<void>
}
