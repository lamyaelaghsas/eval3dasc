import type { SpecialtyAccessLayer } from '../SpecialtyAccessLayer'
import type { Specialty } from '../../entity/Specialty'


// Exception personnalisée pour l'absence de Specialty
export class SpecialtyNotFoundError extends Error
{
  constructor(message: string) {
    super(message)
  }
}


// DAO proprement dite
export class SpecialtyDAO implements SpecialtyAccessLayer {
  private selectedSpecialties: Array<Specialty>
  private API_ENDPOINT: string = '/api/specialties'


  constructor() {
    this.selectedSpecialties = []
  }


  public getList(): Array<Specialty>
  {
    return this.selectedSpecialties
  }


  public async load(): Promise<Array<Specialty>>
  {
    this.selectedSpecialties = []

    const res = await fetch(this.API_ENDPOINT)
    if (res.ok)
    {
      this.selectedSpecialties = await res.json()
    }
    else{
    throw new SpecialtyNotFoundError('Erreur de load')
    }

    return this.selectedSpecialties
  }


}
