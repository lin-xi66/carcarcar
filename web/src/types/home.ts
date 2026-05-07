export interface NavItem {
  label: string
  path?: string
}

export interface HeroSearchData {
  province: string
  city: string
  pickupDistrict: string
}

export interface CarItem {
  id: number
  name: string
  alias: string
  spec: string
  price: number
  tag: string
  tagColor?: string
  image: string
}

export interface PopularCarFromApi {
  id: number
  brand: string
  model: string
  dailyRent: number
  seatCount: number
  carType: string
  energyType: string
  rentCount7Days: number
  photoUrl: string | null
}

export interface FeatureItem {
  icon: string
  title: string
  description: string
}

export interface StoreLocation {
  name: string
  lng: number
  lat: number
}

export interface BranchFromApi {
  id: number
  location: string
  city: string
  district: string
  lat: number
  lng: number
}

export interface QaItem {
  question: string
  answer: string
}

export interface QaGroup {
  title: string
  items: QaItem[]
}
