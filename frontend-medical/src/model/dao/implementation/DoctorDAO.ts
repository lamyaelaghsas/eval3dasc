import type { DoctorAccessLayer } from '../DoctorAccessLayer'
import type { Doctor } from '../../entity/Doctor'
import type { DoctorVM } from '../../viewmodel/DoctorVM'


// Exception personnalisée pour l'absence de Doctor
export class DoctorNotFoundError extends Error
{
  constructor(message: string)
  {
    super(message)
  }
}


// DAO proprement dite
export class DoctorDAO implements DoctorAccessLayer {
  private selectedDoctors: Array<Doctor>
  private API_ENDPOINT: string = '/api/doctors'

  constructor()
  {
    this.selectedDoctors = []
  }


  public getList(): Array<Doctor>
  {
    return this.selectedDoctors
  }

  public async load(doctorVM?: DoctorVM): Promise<Array<Doctor>>
  {
    this.selectedDoctors = []

      if (doctorVM) {
        const params = new URLSearchParams()
        if (doctorVM.name) {
          params.append('name', doctorVM.name)
        }
        if (doctorVM.specialty) {
          params.append('specialty', doctorVM.specialty)
        }

        const res = await fetch(`${this.API_ENDPOINT}?${params.toString()}`)
        if (res.ok) {
          this.selectedDoctors = await res.json()
        } else {
          throw new DoctorNotFoundError('Erreur de load')
        }
      }

      else
      {
        const res = await fetch(`${this.API_ENDPOINT}`)
        if (res.ok) {
          this.selectedDoctors = await res.json()
        } else {
          throw new DoctorNotFoundError('Erreur de load')
        }
      }

      return this.selectedDoctors
  }


}
