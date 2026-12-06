import { defineStore } from 'pinia'

export type ToastType = 'success' | 'error' | 'info'

export interface ToastItem {
  id: number
  message: string
  type: ToastType
}

let seq = 0

export const useToastStore = defineStore('toast', {
  state: () => ({
    items: [] as ToastItem[]
  }),
  actions: {
    push(message: string, type: ToastType = 'success') {
      const id = ++seq
      this.items.push({ id, message, type })
      window.setTimeout(() => this.dismiss(id), type === 'error' ? 4600 : 2800)
      return id
    },
    dismiss(id: number) {
      this.items = this.items.filter((item) => item.id !== id)
    }
  }
})

export function toast(message: string, type: ToastType = 'success') {
  return useToastStore().push(message, type)
}
