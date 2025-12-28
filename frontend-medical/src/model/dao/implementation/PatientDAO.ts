import type { PatientAccessLayer } from '../PatientAccessLayer'
import type { Patient } from '../../entity/Patient'


// Exception personnalisée pour l'absence de Patient
export class PatientNotFoundError extends Error {
  constructor(message: string) {
    super(message)
  }
}


// DAO proprement dite
export class PatientDAO implements PatientAccessLayer {
  private API_ENDPOINT: string = '/api/patients'

  public async save(patient: Patient): Promise<void>
  {
    if (patient.id === null ) {
      // ajout
      const newPatient = {
        lastName: patient.lastName,
        firstName: patient.firstName,
        patientId: null,
        newPatient: true,
      }
      const res = await fetch(this.API_ENDPOINT, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(newPatient),
      })
      const result = await res.json()
      console.log(result)
      if (!res.ok || !result.success) {
        throw new Error(result.message || 'Erreur lors de la connexion')
      }
      //MAJ ID
      if (result.patientId) {
        patient.id = result.patientId
      }
    }
    else {
      // verif
      const existingPatient = {
        lastName: patient.lastName,
        firstName: patient.firstName,
        patientId: patient.id,
        newPatient: false,
      }

      const res = await fetch(this.API_ENDPOINT, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(existingPatient),
      })

      const result = await res.json()
      console.log(result)
    }
  }
}
