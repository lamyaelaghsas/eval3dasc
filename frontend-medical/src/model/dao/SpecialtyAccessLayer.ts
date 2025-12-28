import type { Specialty } from '../entity/Specialty'

export interface SpecialtyAccessLayer {
  load(): Promise<Array<Specialty>>
  getList(): Array<Specialty>
}
