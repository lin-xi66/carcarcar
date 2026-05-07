import type { CarListItem } from '../types/cars'

export const brandOptions = [
  '奔驰 (Mercedes)',
  '宝马 (BMW)',
  '奥迪 (Audi)',
  '特斯拉 (Tesla)',
  '保时捷 (Porsche)',
  '路虎 (Land Rover)',
]

export const typeOptions = [
  '轿车 (Sedan)',
  'SUV / 越野',
  '跑车 (Sports)',
  'MPV / 商务',
  '新能源 (EV)',
]

export const seatOptions = ['4座及以下', '5座', '6-7座', '8座及以上']

export const energyOptions = ['汽油', '柴油', '纯电动', '混合动力']

export const cars: CarListItem[] = [
  {
    id: 1,
    brand: '奔驰 (Mercedes)',
    model: 'E300L 豪华型',
    plate: '京A·88888',
    color: '曜岩黑',
    energy: '汽油',
    seats: '5座',
    type: '轿车 (Sedan)',
    price: 850,
    tag: '热销',
    image:
      'https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?auto=format&fit=crop&w=900&q=80',
  },
  {
    id: 2,
    brand: '宝马 (BMW)',
    model: '530Li 行政版',
    plate: '沪C·66666',
    color: '碳黑',
    energy: '汽油',
    seats: '5座',
    type: '轿车 (Sedan)',
    price: 820,
    tag: '新车',
    tagColor: '#003366',
    image:
      'https://images.unsplash.com/photo-1555215695-3004980ad54e?auto=format&fit=crop&w=900&q=80',
  },
  {
    id: 3,
    brand: '特斯拉 (Tesla)',
    model: 'Model X Plaid',
    plate: '京AD·12345',
    color: '深海蓝',
    energy: '纯电动',
    seats: '6-7座',
    type: '新能源 (EV)',
    price: 1200,
    image:
      'https://images.unsplash.com/photo-1606152421811-aa99bc5a7fdf?auto=format&fit=crop&w=900&q=80',
  },
  {
    id: 4,
    brand: '别克 (Buick)',
    model: 'GL8 ES 陆尊',
    plate: '粤B·99999',
    color: '象牙白',
    energy: '汽油',
    seats: '6-7座',
    type: 'MPV / 商务',
    price: 650,
    tag: '商务',
    tagColor: '#d4af37',
    image:
      'https://images.unsplash.com/photo-1560958089-b8a1929cea89?auto=format&fit=crop&w=900&q=80',
  },
  {
    id: 5,
    brand: '奥迪 (Audi)',
    model: 'A6L 45TFSI',
    plate: '鄂A·2378R',
    color: '传奇黑',
    energy: '汽油',
    seats: '5座',
    type: '轿车 (Sedan)',
    price: 760,
    image:
      'https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=900&q=80',
  },
  {
    id: 6,
    brand: '路虎 (Land Rover)',
    model: '揽胜运动版',
    plate: '苏B·92018',
    color: '极光银',
    energy: '混合动力',
    seats: '5座',
    type: 'SUV / 越野',
    price: 1380,
    image:
      'https://images.unsplash.com/photo-1494976388531-d1058494cdd8?auto=format&fit=crop&w=900&q=80',
  },
]
