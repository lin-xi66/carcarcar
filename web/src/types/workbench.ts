export interface WorkbenchMenuItem {
  id: string
  label: string
  icon: string
}

export interface WorkbenchMenuCategory {
  title: string
  items: WorkbenchMenuItem[]
}

export type WorkbenchStatusVariant =
  | 'success'
  | 'warning'
  | 'danger'
  | 'pending'
  | 'info'

export interface WorkbenchUserProfile {
  name: string
  subtitle: string
  avatarText: string
}
