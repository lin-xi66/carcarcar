export interface CarListItem {
  id: number
  brand: string
  model: string
  plate: string
  color: string
  energy: string
  seats: string
  type: string
  price: number
  image: string
  tag?: string
  tagColor?: string
}

export interface CarFromApi {
  id: number
  brand: string
  model: string
  plateNumber: string
  dailyRent: number
  status: number
  seatCount: number
  carType: string
  energyType: string
  photoUrl: string | null
  currentMileage?: number
}

export interface CarBrandFromApi {
  id: number
  brandName: string
}

export type SortKey = 'default' | 'price-asc' | 'price-desc' | 'latest'
