import type {
  CarItem,
  FeatureItem,
  HeroSearchData,
  NavItem,
  QaGroup,
  StoreLocation,
} from '../types/home'

export const navItems: NavItem[] = [
  { label: '首页', path: '/' },
  { label: '全部车辆', path: '/cars' },
  { label: '企业服务' },
  { label: '长租优惠' },
  { label: '网点查询', path: '/stores' },
  { label: '个人中心', path: '/profile' },
]

export const heroSearch: HeroSearchData = {
  province: '湖北省',
  city: '武汉市',
  pickupDistrict: '江岸区',
}

export const popularCars: CarItem[] = [
  {
    id: 1,
    name: '奥迪 A6L',
    alias: '轿车',
    spec: '5座 | 燃油',
    price: 450,
    tag: '商务首选',
    tagColor: '#1a3a6b',
    image:
      'https://images.unsplash.com/photo-1550355291-bbee04a92027?auto=format&fit=crop&w=900&q=80',
  },
  {
    id: 2,
    name: '宝马 5系',
    alias: '轿车',
    spec: '5座 | 燃油',
    price: 520,
    tag: '热门推荐',
    tagColor: '#003366',
    image:
      'https://images.unsplash.com/photo-1549399542-799570f69651?auto=format&fit=crop&w=900&q=80',
  },
  {
    id: 3,
    name: '别克 GL8',
    alias: 'MPV',
    spec: '7座 | 燃油',
    price: 580,
    tag: '多人出行',
    tagColor: '#555555',
    image:
      'https://images.unsplash.com/photo-1609521265029-d4096e167271?auto=format&fit=crop&w=900&q=80',
  },
  {
    id: 4,
    name: '大众 帕萨特',
    alias: '轿车',
    spec: '5座 | 燃油',
    price: 320,
    tag: '经济实惠',
    tagColor: '#28a745',
    image:
      'https://images.unsplash.com/photo-1552519507-da3b142c6e3d?auto=format&fit=crop&w=900&q=80',
  },
  {
    id: 5,
    name: '丰田 汉兰达',
    alias: 'SUV',
    spec: '7座 | 燃油',
    price: 480,
    tag: '越野首选',
    tagColor: '#d35400',
    image:
      'https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=900&q=80',
  },
  {
    id: 6,
    name: '特斯拉 Model 3',
    alias: '轿车',
    spec: '5座 | 新能源',
    price: 400,
    tag: '新能源热门',
    tagColor: '#28a745',
    image:
      'https://images.unsplash.com/photo-1560958089-b8a1929cea89?auto=format&fit=crop&w=900&q=80',
  },
  {
    id: 7,
    name: '奔驰 E级',
    alias: '轿车',
    spec: '5座 | 燃油',
    price: 600,
    tag: '商务首选',
    tagColor: '#1a3a6b',
    image:
      'https://images.unsplash.com/photo-1617469767053-d3b523a0b982?auto=format&fit=crop&w=900&q=80',
  },
  {
    id: 8,
    name: '本田 CR-V',
    alias: 'SUV',
    spec: '5座 | 燃油',
    price: 360,
    tag: '越野首选',
    tagColor: '#d35400',
    image:
      'https://images.unsplash.com/photo-1606664515524-ed2f786a0bd6?auto=format&fit=crop&w=900&q=80',
  },
]

export const featureItems: FeatureItem[] = [
  {
    icon: '📞',
    title: '7*24小时客服',
    description: '全天候专业客服团队，随时响应您的用车咨询与紧急救援需求。',
  },
  {
    icon: '💳',
    title: '信用免押租车',
    description: '芝麻信用分达标即可享受车辆押金与违章押金双免服务。',
  },
  {
    icon: '📍',
    title: '支持自助取还',
    description: '覆盖机场、高铁站及核心商圈，支持24小时无人自助取还车。',
  },
  {
    icon: '🛡️',
    title: '全程安全保障',
    description: '车辆定期深度维保，赠送高额驾乘意外险，出行无忧。',
  },
]

export const storeLocations: StoreLocation[] = [
  { name: '汉口火车站网点', lng: 114.255, lat: 30.617 },
  { name: '武昌楚河汉街网点', lng: 114.34, lat: 30.556 },
  { name: '光谷广场网点', lng: 114.404, lat: 30.508 },
  { name: '江汉路步行街网点', lng: 114.288, lat: 30.583 },
]

export const qaGroups: QaGroup[] = [
  {
    title: '租车手续',
    items: [
      {
        question: '租车需要什么证件？',
        answer: '您需要提供本人有效身份证、驾驶证（满1年）以及信用卡或足够的芝麻信用分。',
      },
      {
        question: '可以异地还车吗？',
        answer: '支持全国大部分城市异地还车，具体费用请在下单时查看系统提示。',
      },
    ],
  },
  {
    title: '费用与保险',
    items: [
      {
        question: '租金包含保险吗？',
        answer: '基础租金包含基本保险，建议购买不计免赔服务以获得更全面的保障。',
      },
    ],
  },
  {
    title: '车辆使用',
    items: [
      {
        question: '车辆有里程限制吗？',
        answer: '大部分车型每日限制300公里，超出部分按2元/公里收费，长租套餐不限里程。',
      },
    ],
  },
]
