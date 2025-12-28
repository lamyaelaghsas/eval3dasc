import type { ConsultationAccessLayer } from '../ConsultationAccessLayer'
import type { Consultation } from '../../entity/Consultation'
import type { ConsultationVM } from '../../viewmodel/ConsultationVM'


// Exception personnalisée pour l'absence de Consultation
export class ConsultationNotFoundError extends Error
{
  constructor(message: string)
  {
    super(message);
  }
}


// DAO proprement dite
export class ConsultationDAO implements ConsultationAccessLayer {
  private selectedConsultations: Array<Consultation>
  private API_ENDPOINT: string = '/api/consultations'

  constructor()
  {
    this.selectedConsultations = []
  }


  public getList(): Array<Consultation>
  {
    return this.selectedConsultations
  }


  public async load(consultationVM?: ConsultationVM): Promise<Array<Consultation>>
  {
      this.selectedConsultations = []

      if (consultationVM)
      {
        const params = new URLSearchParams()
        if (consultationVM.id) {
          params.append('id', consultationVM.id.toString())
        }
        if (consultationVM.date) {
          params.append('date', consultationVM.date)
        }
        if (consultationVM.doctor) {
          params.append('doctor', consultationVM.doctor)
        }
        if (consultationVM.specialty) {
          params.append('specialty', consultationVM.specialty)
        }
        if (consultationVM.patientId) {
          params.append('patientId', consultationVM.patientId.toString())
        }

        const res =  await fetch(`${this.API_ENDPOINT}?${params.toString()}`);
        if (res.ok) {
          this.selectedConsultations = await res.json()
        }
        else{
          throw new ConsultationNotFoundError("Erreur de load")
        }
      }

      else
      {
        const res = await fetch(`${this.API_ENDPOINT}`)
        if (res.ok) {
          this.selectedConsultations = await res.json()
        }
        else{
          throw new ConsultationNotFoundError("Erreur de load")
        }
      }

      return this.selectedConsultations
  }


  public async save(consultation: Consultation): Promise<void>
  {

      if (consultation.id === null ) { // ajout
        const newConsultation = {
          patientId: consultation.patientId,
          reason: consultation.reason,
        }
        const res = await fetch(this.API_ENDPOINT, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(newConsultation),
        })
        const addedConsultation = await res.json()
        console.log(addedConsultation)
      }
      else {
        // modification
        const res = await fetch(`${this.API_ENDPOINT}?id=${consultation.id}`, {
          method: 'PUT',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            patientId: consultation.patientId,
            reason: consultation.reason,
          }),
        })
      }
  }


  public async delete(id: number): Promise<void>
  {
    const res = await fetch(`${this.API_ENDPOINT}?id=${id}`, {
      method: 'DELETE',
    })

    if (!res.ok) {
      throw new ConsultationNotFoundError(`Consultation  avec id ${id} pas trouvé !`)
    }

    console.log(`Consultation  ${id} supprimée avec succès`)
  }


}





