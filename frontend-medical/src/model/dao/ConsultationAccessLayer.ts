import type { Consultation } from '../entity/Consultation'
import type { ConsultationVM } from '../viewmodel/ConsultationVM'

export interface ConsultationAccessLayer {
  load(consultationVM?: ConsultationVM): Promise<Array<Consultation>>
  getList(): Array<Consultation>
  save(consultation: Consultation): Promise<void>
  delete(id: number): Promise<void>
}
