export interface SearchResultItem {
  id: number
  title: string
  badge?: string
  badgeColor?: string
  rating: string
  price: number
  image: string
  specs: string[]
  description: string
}

export const searchResultItems: SearchResultItem[] = [
  {
    id: 1,
    title: 'Tesla Model Y 长续航版',
    badge: '新能源',
    badgeColor: '#D4AF37',
    rating: '4.9 (128评价)',
    price: 520,
    image:
      'https://images.unsplash.com/photo-1606220838315-056192d5e927?auto=format&fit=crop&w=800&q=80',
    specs: ['纯电动', '5.0秒加速', '5座', '2大行李'],
    description:
      '全景天幕玻璃车顶，超低的用车成本，配备自动辅助驾驶功能，非常适合城市通勤及周边短途旅行。',
  },
  {
    id: 2,
    title: 'Audi Q5L 45 TFSI 豪华动感',
    badge: '热销',
    badgeColor: '#003366',
    rating: '4.8 (96评价)',
    price: 680,
    image:
      'https://images.unsplash.com/photo-1606611013016-969c19ba27bb?auto=format&fit=crop&w=800&q=80',
    specs: ['2.0T 汽油', '7挡双离合', '5座', '3大行李'],
    description:
      '奥迪经典四驱系统，空间宽敞，内饰科技感强。无论是商务接待还是家庭出游，都是体面且实用的选择。',
  },
  {
    id: 3,
    title: 'BMW X5 xDrive30i',
    rating: '5.0 (45评价)',
    price: 950,
    image:
      'https://images.unsplash.com/photo-1555215695-3004980ad54e?auto=format&fit=crop&w=800&q=80',
    specs: ['2.0T 汽油', '8挡手自一体', '5座', '3大行李'],
    description:
      '宝马经典的操控体验，豪华的内饰氛围，后排空间宽敞，是高端商务出行的首选车型。',
  },
]
